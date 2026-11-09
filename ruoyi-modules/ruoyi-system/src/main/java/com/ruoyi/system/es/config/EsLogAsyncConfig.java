package com.ruoyi.system.es.config;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 操作日志写入 Elasticsearch 的专用线程池。
 *
 * <p>日志写入不能占用 Web 请求线程；队列满时直接丢弃，
 * 保证 ES 抖动时只影响日志检索，不影响业务接口可用性。</p>
 *
 * @author ruoyi
 */
@Configuration
public class EsLogAsyncConfig {

    @Bean("esLogExecutor")
    public Executor esLogExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(512);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("es-log-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.initialize();
        return executor;
    }
}
