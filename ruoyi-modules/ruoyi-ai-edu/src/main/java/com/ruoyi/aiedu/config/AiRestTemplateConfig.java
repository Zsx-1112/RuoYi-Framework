package com.ruoyi.aiedu.config;

import java.time.Duration;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * AI调用HTTP客户端配置。
 *
 * @author ruoyi
 */
@Configuration
public class AiRestTemplateConfig {
    @Bean
    public RestTemplate aiRestTemplate(RestTemplateBuilder builder, AiModelProperties properties) {
        return builder
                .connectTimeout(Duration.ofMillis(properties.getConnectTimeout()))
                .readTimeout(Duration.ofMillis(properties.getReadTimeout()))
                .build();
    }
}
