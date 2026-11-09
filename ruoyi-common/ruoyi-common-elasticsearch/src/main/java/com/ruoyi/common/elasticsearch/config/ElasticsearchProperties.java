package com.ruoyi.common.elasticsearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Elasticsearch配置属性
 *
 * @author ruoyi
 */
@ConfigurationProperties(prefix = "spring.elasticsearch")
public class ElasticsearchProperties {

    /**
     * Elasticsearch连接地址
     */
    private String[] uris = new String[]{"localhost:9200"};

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 是否信任所有TLS证书并关闭主机名校验。
     * <p>仅供自签名证书的开发环境使用；生产环境必须保持 false，
     * 否则连接Elasticsearch的TLS校验会被完全绕过。</p>
     */
    private boolean trustAllCerts = false;

    public String[] getUris() {
        return uris;
    }

    public void setUris(String[] uris) {
        this.uris = uris;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isTrustAllCerts() {
        return trustAllCerts;
    }

    public void setTrustAllCerts(boolean trustAllCerts) {
        this.trustAllCerts = trustAllCerts;
    }
}
