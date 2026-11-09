package com.ruoyi.aiedu.config;

import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * AI 教育模块专用线程池：用于 AI 预批等异步任务，与 Tomcat 工作线程隔离，
 * 避免大模型调用阻塞 Web 请求。
 *
 * <p>参数说明：
 * <ul>
 *   <li>核心 4 / 最大 8：AI 任务耗时 5-30 秒，需足够并发</li>
 *   <li>队列 200：容纳突发提交，但不宜过大以防内存压力</li>
 *   <li>AbortPolicy：队列满时直接拒绝，由调用方按"尽力而为"处理</li>
 * </ul>
 *
 * <p>注意：这里不能用 CallerRunsPolicy。队列满时由调用线程执行意味着 120s 的
 * AI 调用会退回 Tomcat 线程同步跑完，线程池隔离带来的好处被完全抵消，
 * 反而更容易把工作线程打满。调用方（如 AiPreReviewServiceImpl）自行捕获
 * RejectedExecutionException 放弃本次异步任务即可。
 *
 * @author ruoyi
 */
@Configuration
public class AiAsyncExecutorConfig {

    private static final Logger log = LoggerFactory.getLogger(AiAsyncExecutorConfig.class);

    @Bean("aiEduAsyncExecutor")
    public Executor aiEduAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(200);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("ai-edu-async-");
        executor.setRejectedExecutionHandler(new LoggingAbortPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    /**
     * 拒绝策略：拒绝并记录，不再回退到调用线程执行。
     */
    private static final class LoggingAbortPolicy implements RejectedExecutionHandler {

        @Override
        public void rejectedExecution(Runnable task, ThreadPoolExecutor executorParam) {
            log.warn("AI异步任务队列已满，放弃本次任务 (activeCount={}, queueSize={})",
                    executorParam.getActiveCount(), executorParam.getQueue().size());
            throw new RejectedExecutionException("AI异步任务队列已满");
        }
    }
}
