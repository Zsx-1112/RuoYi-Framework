package com.ruoyi.aiedu.task;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ruoyi.aiedu.service.IAiPayService;

/**
 * 支付主动查单任务。
 *
 * <p>渠道回调可能因网络、网关重启、白名单配置等原因丢失。该任务定期对
 * 「已下单但本地仍待支付」的订单向渠道查单，确认已付款的直接补成已支付，
 * 走与回调完全相同的幂等逻辑（{@code handleVerified}），不会重复发放权益。</p>
 *
 * @author ruoyi
 */
@Component
public class AiPaySyncTask {

    private static final Logger log = LoggerFactory.getLogger(AiPaySyncTask.class);
    private static final String LOCK_KEY = "aiedu:pay:sync:lock";

    private final IAiPayService payService;
    private final StringRedisTemplate redis;

    @Value("${aiedu.pay.sync-enabled:true}")
    private boolean enabled = true;

    public AiPaySyncTask(IAiPayService payService, StringRedisTemplate redis) {
        this.payService = payService;
        this.redis = redis;
    }

    @Scheduled(fixedDelayString = "${aiedu.pay.sync-interval-ms:120000}",
            initialDelayString = "${aiedu.pay.sync-initial-delay-ms:60000}")
    public void syncPendingPayments() {
        if (!enabled) {
            return;
        }
        Boolean locked;
        try {
            locked = redis.opsForValue().setIfAbsent(LOCK_KEY, "1", Duration.ofMinutes(2));
        } catch (Exception e) {
            log.warn("主动查单跳过：获取分布式锁失败 {}", e.getMessage());
            return;
        }
        if (!Boolean.TRUE.equals(locked)) {
            return;
        }
        try {
            int fixed = payService.syncPendingPayments();
            if (fixed > 0) {
                log.warn("主动查单补单完成 count={}", fixed);
            }
        } catch (Exception e) {
            log.error("主动查单失败: {}", e.getMessage(), e);
        } finally {
            try {
                redis.delete(LOCK_KEY);
            } catch (Exception e) {
                log.warn("释放查单锁失败: {}", e.getMessage());
            }
        }
    }
}
