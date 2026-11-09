package com.ruoyi.aiedu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;

/**
 * AI教育平台模块。
 *
 * @author ruoyi
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
@MapperScan("com.ruoyi.aiedu.mapper")
@EnableElasticsearchRepositories
public class RuoYiAiEduApplication {
    public static void main(String[] args) {
        SpringApplication.run(RuoYiAiEduApplication.class, args);
    }
}
