package com.ruoyi.workflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 流程定义缓存配置。
 *
 * @author ruoyi
 * @since 2026-09-30
 */
@Component
@ConfigurationProperties(prefix = "wf.definition-cache")
public class WfDefinitionCacheProperties {

    /**
     * 是否启用流程定义解析缓存（Redis 不可用时自动降级查库）。
     */
    private boolean enabled = true;

    /**
     * 缓存过期时间（秒），作为主动失效之外的兜底。
     */
    private long ttlSeconds = 3600L;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getTtlSeconds() {
        return ttlSeconds;
    }

    public void setTtlSeconds(long ttlSeconds) {
        this.ttlSeconds = ttlSeconds;
    }
}
