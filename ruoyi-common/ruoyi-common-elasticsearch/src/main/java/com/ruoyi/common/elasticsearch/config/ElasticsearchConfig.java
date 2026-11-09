package com.ruoyi.common.elasticsearch.config;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.List;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchClientAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;

/**
 * Elasticsearch配置 - 支持HTTPS自签名证书
 *
 * @author ruoyi
 */
@Configuration
@ConditionalOnProperty(prefix = "ruoyi.elasticsearch", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(ElasticsearchProperties.class)
@AutoConfigureBefore(ElasticsearchClientAutoConfiguration.class)
public class ElasticsearchConfig extends ElasticsearchConfiguration {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchConfig.class);

    private final ElasticsearchProperties properties;

    public ElasticsearchConfig(ElasticsearchProperties properties) {
        this.properties = properties;
    }

    @Override
    public ClientConfiguration clientConfiguration() {
        String[] uris = properties.getUris();
        if (uris == null || uris.length == 0) {
            uris = new String[]{"https://localhost:9200"};
        }

        // 处理URI - 确保包含协议前缀
        List<String> hosts = Arrays.stream(uris)
                .map(this::normalizeUri)
                .toList();

        log.info("连接Elasticsearch: {}", hosts);

        ClientConfiguration.MaybeSecureClientConfigurationBuilder builder =
                ClientConfiguration.builder().connectedTo(hosts.toString());

        // 配置认证
        if (properties.getUsername() != null && !properties.getUsername().isEmpty()) {
            builder.withBasicAuth(properties.getUsername(), properties.getPassword());
            log.info("使用基本认证连接Elasticsearch");
        }

        return builder.build();
    }

    @Bean
    public RestClient restClient() {
        String[] uris = properties.getUris();
        if (uris == null || uris.length == 0) {
            uris = new String[]{"https://localhost:9200"};
        }

        // 解析主机列表
        HttpHost[] httpHosts = Arrays.stream(uris)
                .map(this::parseHttpHost)
                .toArray(HttpHost[]::new);

        RestClientBuilder builder = RestClient.builder(httpHosts);

        // 配置认证
        if (properties.getUsername() != null && !properties.getUsername().isEmpty()) {
            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(AuthScope.ANY,
                    new UsernamePasswordCredentials(properties.getUsername(), properties.getPassword()));
            builder.setHttpClientConfigCallback(httpClientBuilder -> {
                httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);

                // 仅当显式开启时才信任所有证书；生产环境必须保持 false，否则 TLS 证书与主机名校验全部失效
                if (properties.isTrustAllCerts()) {
                    try {
                        SSLContext sslContext = SSLContext.getInstance("TLS");
                        sslContext.init(null, trustAllCertificates(), new SecureRandom());
                        httpClientBuilder.setSSLContext(sslContext);
                        httpClientBuilder.setSSLHostnameVerifier((hostname, session) -> true);
                        log.warn("已信任所有TLS证书并关闭主机名校验，仅限自签名证书的开发环境使用！");
                    } catch (NoSuchAlgorithmException | KeyManagementException ex) {
                        log.error("SSL配置失败: {}", ex.getMessage(), ex);
                    }
                }

                return httpClientBuilder;
            });
        }

        return builder.build();
    }

    private static TrustManager[] trustAllCertificates() {
        X509TrustManager trustAll = new X509TrustManager() {
            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }

            @Override
            public void checkClientTrusted(X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(X509Certificate[] certs, String authType) {
            }
        };
        return new TrustManager[]{trustAll};
    }

    /**
     * 解析HTTP主机
     */
    private HttpHost parseHttpHost(String uri) {
        String normalized = normalizeUri(uri);
        try {
            return HttpHost.create(normalized);
        } catch (Exception e) {
            log.warn("解析URI失败: {}, 使用默认值", uri);
            return new HttpHost("localhost", 9200, "https");
        }
    }

    /**
     * 标准化URI
     */
    private String normalizeUri(String uri) {
        if (uri == null || uri.isEmpty()) {
            return "https://localhost:9200";
        }
        // 如果没有协议前缀，添加https
        if (!uri.startsWith("http://") && !uri.startsWith("https://")) {
            return "https://" + uri;
        }
        return uri;
    }
}
