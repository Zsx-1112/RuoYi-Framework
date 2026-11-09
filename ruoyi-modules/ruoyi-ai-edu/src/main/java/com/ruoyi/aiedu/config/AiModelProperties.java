package com.ruoyi.aiedu.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI大模型配置。
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "aiedu.ai")
public class AiModelProperties {
    private static final Logger log = LoggerFactory.getLogger(AiModelProperties.class);

    /**
     * 是否启用在线大模型调用
     */
    private boolean enabled = false;

    /**
     * OpenAI兼容接口地址
     */
    private String baseUrl = "https://api.openai.com/v1/chat/completions";

    /**
     * API Key（通过Nacos配置注入）
     */
    private String apiKey = "";

    /**
     * 模型名称
     */
    private String model = "gpt-4o-mini";

    private String apiMode = "chat";

    @PostConstruct
    public void validate() {
        if (enabled && !org.springframework.util.StringUtils.hasText(apiKey)) {
            log.warn("AI模型已启用但apiKey未配置（通过Nacos aiedu.ai.apiKey 注入），模型调用将返回降级文案");
        }
    }

    /**
     * 连接超时（毫秒）
     */
    private int connectTimeout = 10000;

    /**
     * 读取超时（毫秒）
     */
    private int readTimeout = 120000;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getApiMode() {
        return apiMode;
    }

    public void setApiMode(String apiMode) {
        this.apiMode = apiMode;
    }

    public int getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(int connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public int getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(int readTimeout) {
        this.readTimeout = readTimeout;
    }
}
