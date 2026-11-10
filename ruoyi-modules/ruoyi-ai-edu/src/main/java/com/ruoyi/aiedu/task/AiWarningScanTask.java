package com.ruoyi.aiedu.task;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ruoyi.aiedu.service.IAiWarningCheckerService;

/**
 * 学情预警定时扫描。
 *
 * <p>按启用的预警规则扫描全部班级，生成预警记录并推送教师 SSE。
 * 使用 Redis 分布式锁保证多实例部署时只有一个实例执行。</p>
 *
 * @author ruoyi
 */
@Component
public class AiWarningScanTask {

    private static final Logger log = LoggerFactory.getLogger(AiWarningScanTask.class);
    private static final String LOCK_KEY = "aiedu:warning:scan:lock";

    private final IAiWarningCheckerService warningCheckerService;
    private final StringRedisTemplate redis;

    @Value("${aiedu.warning.scan-enabled:true}")
    private boolean enabled = true;

    public AiWarningScanTask(IAiWarningCheckerService warningCheckerService, StringRedisTemplate redis) {
        this.warningCheckerService = warningCheckerService;
        this.redis = redis;
    }

    @Scheduled(cron = "${aiedu.warning.scan-cron:0 0 2 * * ?}")
    public void scanDaily() {
        if (!enabled) {
            return;
        }
        Boolean locked;
        try {
            locked = redis.opsForValue().setIfAbsent(LOCK_KEY, "1", Duration.ofMinutes(30));
        } catch (Exception e) {
            // Redis 不可用时跳过本轮，避免多实例重复生成预警
            log.warn("学情预警扫描跳过：获取分布式锁失败 {}", e.getMessage());
            return;
        }
        if (!Boolean.TRUE.equals(locked)) {
            log.info("学情预警扫描跳过：其他实例正在执行");
            return;
        }
        try {
            int count = warningCheckerService.scanAllClasses();
            log.info("学情预警扫描完成，新增 {} 条预警", count);
        } catch (Exception e) {
            log.error("学情预警扫描失败: {}", e.getMessage(), e);
        } finally {
            try {
                redis.delete(LOCK_KEY);
            } catch (Exception e) {
                log.warn("释放预警扫描锁失败: {}", e.getMessage());
            }
        }
    }
}
