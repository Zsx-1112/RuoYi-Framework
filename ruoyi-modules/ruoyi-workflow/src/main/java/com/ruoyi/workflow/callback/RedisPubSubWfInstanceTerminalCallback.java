package com.ruoyi.workflow.callback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.workflow.utils.WfJsonUtils;

@Component
@ConditionalOnBean(RedisService.class)
@ConditionalOnProperty(prefix = "wf.terminal-callback", name = "redis-enabled", havingValue = "true")
public class RedisPubSubWfInstanceTerminalCallback implements WfInstanceTerminalCallback {

    private static final Logger log = LoggerFactory.getLogger(RedisPubSubWfInstanceTerminalCallback.class);

    private final RedisService redisService;
    private final WfInstanceTerminalProperties properties;

    public RedisPubSubWfInstanceTerminalCallback(RedisService redisService,
                                                 WfInstanceTerminalProperties properties) {
        this.redisService = redisService;
        this.properties = properties;
    }

    @Override
    public void onTerminal(WfInstanceTerminalSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        try {
            String payload = WfJsonUtils.toJson(snapshot.toDto());
            redisService.redisTemplate.convertAndSend(properties.getRedisChannel(), payload);
        } catch (Exception ex) {
            // 序列化或 Redis 发布失败都只记录，不影响已提交的事务；注意 Pub/Sub 无持久化，
            // 消费方掉线期间的消息会丢失，不可丢场景应改用 Redis Stream/本地消息表（见 docs）
            log.error("Failed to publish workflow terminal callback: instanceId={}, channel={}",
                    snapshot.getInstanceId(), properties.getRedisChannel(), ex);
        }
    }
}
