package com.ruoyi.aiedu.task;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ruoyi.aiedu.service.IAiAssignmentService;

/**
 * 作业自动截止：把已过 deadline 的进行中作业置为「已截止」。
 *
 * <p>使用 Redis 分布式锁保证多实例部署时只有一个实例执行。</p>
 *
 * @author ruoyi
 */
@Component
public class AiAssignmentCloseTask {

    private static final Logger log = LoggerFactory.getLogger(AiAssignmentCloseTask.class);
    private static final String LOCK_KEY = "aiedu:assignment:close:lock";

    private final IAiAssignmentService assignmentService;
    private final StringRedisTemplate redis;

    @Value("${aiedu.assignment.close-enabled:true}")
    private boolean enabled = true;

    public AiAssignmentCloseTask(IAiAssignmentService assignmentService, StringRedisTemplate redis) {
        this.assignmentService = assignmentService;
        this.redis = redis;
    }

    @Scheduled(cron = "${aiedu.assignment.close-cron:0 */10 * * * ?}")
    public void closeExpired() {
        if (!enabled) {
            return;
        }
        Boolean locked;
        try {
            locked = redis.opsForValue().setIfAbsent(LOCK_KEY, "1", Duration.ofMinutes(10));
        } catch (Exception e) {
            // Redis 不可用时跳过本轮，下一轮会再次尝试
            log.warn("作业自动截止跳过：获取分布式锁失败 {}", e.getMessage());
            return;
        }
        if (!Boolean.TRUE.equals(locked)) {
            log.debug("作业自动截止跳过：其他实例正在执行");
            return;
        }
        try {
            assignmentService.closeExpiredAssignments();
        } catch (Exception e) {
            log.error("作业自动截止失败: {}", e.getMessage(), e);
        } finally {
            try {
                redis.delete(LOCK_KEY);
            } catch (Exception e) {
                log.warn("释放作业截止锁失败: {}", e.getMessage());
            }
        }
    }
}
