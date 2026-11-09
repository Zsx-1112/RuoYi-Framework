package com.ruoyi.aiedu.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "aiedu.pay")
public class AiPayProperties {
    private static final Logger log = LoggerFactory.getLogger(AiPayProperties.class);

    private Map<String, String> channelSecret = new HashMap<>();
    private long timestampTolerance = 300;
    private boolean mockEnabled = false;
    private List<String> callbackIpWhitelist = new ArrayList<>();

    public Map<String, String> getChannelSecret() {
        return channelSecret;
    }

    public void setChannelSecret(Map<String, String> v) {
        this.channelSecret = v;
    }

    public long getTimestampTolerance() {
        return timestampTolerance;
    }

    public void setTimestampTolerance(long v) {
        this.timestampTolerance = v;
    }

    public boolean isMockEnabled() {
        return mockEnabled;
    }

    public void setMockEnabled(boolean mockEnabled) {
        this.mockEnabled = mockEnabled;
    }

    public List<String> getCallbackIpWhitelist() {
        return callbackIpWhitelist;
    }

    public void setCallbackIpWhitelist(List<String> callbackIpWhitelist) {
        this.callbackIpWhitelist = callbackIpWhitelist;
    }

    @PostConstruct
    public void validate() {
        if (mockEnabled) {
            log.warn("Mock 支付已开启，仅限开发/测试环境使用！生产环境必须设置为 false");
        }
    }
}
