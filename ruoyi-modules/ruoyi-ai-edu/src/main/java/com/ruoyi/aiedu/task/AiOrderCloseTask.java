package com.ruoyi.aiedu.task;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.service.IAiOrderService;

/**
 * 订单超时关单：把创建超过时限仍未支付的订单置为「已关闭」。
 *
 * <p>此前 {@code CREATED/UNPAID} 订单会永久残留，用户在订单中心一直看到
 * 「待支付」，渠道侧却早已过期。使用 Redis 分布式锁保证多实例下只有一个实例执行。</p>
 *
 * @author ruoyi
 */
@Component
public class AiOrderCloseTask {

    private static final Logger log = LoggerFactory.getLogger(AiOrderCloseTask.class);
    private static final String LOCK_KEY = "aiedu:order:close:lock";
    private static final Duration LOCK_TTL = Duration.ofMinutes(5);

    private final IAiOrderService orderService;
    private final AiPayProperties payProperties;
    private final StringRedisTemplate redis;

    @Value("${aiedu.order.close-enabled:true}")
    private boolean enabled = true;

    public AiOrderCloseTask(IAiOrderService orderService, AiPayProperties payProperties,
                            StringRedisTemplate redis) {
        this.orderService = orderService;
        this.payProperties = payProperties;
        this.redis = redis;
    }

    @Scheduled(cron = "${aiedu.order.close-cron:0 */5 * * * ?}")
    public void closeExpired() {
        if (!enabled) {
            return;
        }
        Boolean locked;
        try {
            locked = redis.opsForValue().setIfAbsent(LOCK_KEY, "1", LOCK_TTL);
        } catch (Exception e) {
            // Redis 不可用时跳过本轮，下一轮会再次尝试
            log.warn("订单超时关单跳过：获取分布式锁失败 {}", e.getMessage());
            return;
        }
        if (!Boolean.TRUE.equals(locked)) {
            log.debug("订单超时关单跳过：其他实例正在执行");
            return;
        }
        try {
            orderService.closeExpiredOrders(payProperties.getOrderTimeoutMinutes());
        } catch (Exception e) {
            log.error("订单超时关单失败: {}", e.getMessage(), e);
        } finally {
            try {
                redis.delete(LOCK_KEY);
            } catch (Exception e) {
                log.warn("释放订单关单锁失败: {}", e.getMessage());
            }
        }
    }
}
