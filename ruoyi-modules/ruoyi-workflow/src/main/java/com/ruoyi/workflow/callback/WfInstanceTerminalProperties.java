package com.ruoyi.workflow.callback;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "wf.terminal-callback")
public class WfInstanceTerminalProperties {

    /**
     * Master switch for terminal callbacks.
     */
    private boolean enabled = true;

    /**
     * Publish payload to Redis pub/sub channel (requires Redis).
     */
    private boolean redisEnabled = false;

    /**
     * Redis channel name for cross-service subscribers.
     */
    private String redisChannel = "wf:instance:terminal";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isRedisEnabled() {
        return redisEnabled;
    }

    public void setRedisEnabled(boolean redisEnabled) {
        this.redisEnabled = redisEnabled;
    }

    public String getRedisChannel() {
        return redisChannel;
    }

    public void setRedisChannel(String redisChannel) {
        this.redisChannel = redisChannel;
    }
}
