package com.ruoyi.workflow;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;

/**
 * Workflow application.
 *
 * @author ruoyi
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
@MapperScan("com.ruoyi.workflow.mapper")
public class RuoYiWorkflowApplication {
    private static final Logger log = LoggerFactory.getLogger(RuoYiWorkflowApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(RuoYiWorkflowApplication.class, args);
        log.info("RuoYi workflow started.");
    }
}
