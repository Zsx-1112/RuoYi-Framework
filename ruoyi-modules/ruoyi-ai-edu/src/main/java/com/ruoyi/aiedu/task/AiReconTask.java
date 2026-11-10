package com.ruoyi.aiedu.task;

import java.time.Duration;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ruoyi.aiedu.service.IAiAdminReportService;

/**
 * 每日订单对账任务。
 *
 * <p>凌晨对昨日订单/支付/退款流水做逐笔核对，差异落 {@code ai_edu_recon_diff}，
 * 不自动改单。Redis 分布式锁保证多实例只有一个实例执行。</p>
 *
 * @author ruoyi
 */
@Component
public class AiReconTask {

    private static final Logger log = LoggerFactory.getLogger(AiReconTask.class);
    private static final String LOCK_KEY = "aiedu:recon:daily:lock";

    private final IAiAdminReportService reportService;
    private final StringRedisTemplate redis;

    @Value("${aiedu.recon.enabled:true}")
    private boolean enabled = true;

    public AiReconTask(IAiAdminReportService reportService, StringRedisTemplate redis) {
        this.reportService = reportService;
        this.redis = redis;
    }

    @Scheduled(cron = "${aiedu.recon.cron:0 30 3 * * ?}")
    public void reconcileYesterday() {
        if (!enabled) {
            return;
        }
        Boolean locked;
        try {
            locked = redis.opsForValue().setIfAbsent(LOCK_KEY, "1", Duration.ofMinutes(30));
        } catch (Exception e) {
            log.warn("订单对账跳过：获取分布式锁失败 {}", e.getMessage());
            return;
        }
        if (!Boolean.TRUE.equals(locked)) {
            log.info("订单对账跳过：其他实例正在执行");
            return;
        }
        LocalDate day = LocalDate.now().minusDays(1);
        try {
            int diffs = reportService.runReconcile(day, "system");
            log.info("订单对账完成 date={} diffs={}", day, diffs);
        } catch (Exception e) {
            log.error("订单对账失败 date={}: {}", day, e.getMessage(), e);
        } finally {
            try {
                redis.delete(LOCK_KEY);
            } catch (Exception e) {
                log.warn("释放对账锁失败: {}", e.getMessage());
            }
        }
    }
}
