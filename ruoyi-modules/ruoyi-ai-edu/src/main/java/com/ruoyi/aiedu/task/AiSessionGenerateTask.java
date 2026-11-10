package com.ruoyi.aiedu.task;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ruoyi.aiedu.service.IAiClassSessionService;

/**
 * 每日滚动生成课时。
 *
 * <p>使用 Redis 分布式锁保证多实例部署时只有一个实例执行。</p>
 *
 * @author ruoyi
 */
@Component
public class AiSessionGenerateTask {

    private static final Logger log = LoggerFactory.getLogger(AiSessionGenerateTask.class);
    private static final String LOCK_KEY = "aiedu:schedule:generate:lock";

    private final IAiClassSessionService sessionService;
    private final StringRedisTemplate redis;

    @Value("${aiedu.schedule.generate-enabled:true}")
    private boolean enabled = true;

    public AiSessionGenerateTask(IAiClassSessionService sessionService, StringRedisTemplate redis) {
        this.sessionService = sessionService;
        this.redis = redis;
    }

    @Scheduled(cron = "${aiedu.schedule.generate-cron:0 0 1 * * ?}")
    public void generateDaily() {
        if (!enabled) {
            return;
        }
        Boolean locked;
        try {
            locked = redis.opsForValue().setIfAbsent(LOCK_KEY, "1", Duration.ofMinutes(30));
        } catch (Exception e) {
            // Redis 不可用时宁可跳过，也不在多实例上重复生成
            log.warn("滚动生成课时跳过：获取分布式锁失败 {}", e.getMessage());
            return;
        }
        if (!Boolean.TRUE.equals(locked)) {
            log.info("滚动生成课时跳过：其他实例正在执行");
            return;
        }
        try {
            int count = sessionService.generateRollingSessions();
            log.info("滚动生成课时完成，新增 {} 节", count);
        } catch (Exception e) {
            log.error("滚动生成课时失败: {}", e.getMessage(), e);
        } finally {
            try {
                redis.delete(LOCK_KEY);
            } catch (Exception e) {
                log.warn("释放滚动生成锁失败: {}", e.getMessage());
            }
        }
    }
}
