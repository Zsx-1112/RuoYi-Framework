package com.ruoyi.aiedu.pay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 渠道路由测试：订单里记录的渠道可能已下线，路由必须回退到可用渠道而不是直接报错。
 */
class AiPayChannelRegistryTest {

    @Test
    void resolvesMockWhenMockPayEnabled() {
        AiPayProperties props = new AiPayProperties();
        props.setMockEnabled(true);
        AiPayChannelRegistry registry = new AiPayChannelRegistry(props, new ObjectMapper());

        assertThat(registry.resolveChannelCode(null, null)).isEqualTo("MOCK");
        assertThat(registry.resolveChannelCode("MOCK", null)).isEqualTo("MOCK");
    }

    @Test
    void fallsBackWhenRequestedChannelDisabled() {
        AiPayProperties props = new AiPayProperties();
        props.setMockEnabled(false);
        props.setChannelSecret(Map.of("wx", "secret"));
        props.setChannels(Map.of("wx", buildChannel("微信支付")));
        AiPayChannelRegistry registry = new AiPayChannelRegistry(props, new ObjectMapper());

        // 历史订单默认写着 MOCK，但生产关闭了模拟支付 → 自动回退到可用渠道
        assertThat(registry.resolveChannelCode("MOCK", null)).isEqualTo("wx");
        assertThat(registry.resolveChannelCode(null, "MOCK")).isEqualTo("wx");
    }

    @Test
    void throwsWhenNoChannelAvailable() {
        AiPayProperties props = new AiPayProperties();
        props.setMockEnabled(false);
        AiPayChannelRegistry registry = new AiPayChannelRegistry(props, new ObjectMapper());

        assertThatThrownBy(() -> registry.resolveChannelCode(null, null))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("没有可用的支付渠道");
    }

    @Test
    void httpChannelRequiresCreateUrlAndSecret() {
        AiPayProperties props = new AiPayProperties();
        props.setChannelSecret(Map.of("wx", "secret"));
        AiPayProperties.Channel channel = buildChannel("微信支付");
        channel.setCreateUrl("");
        props.setChannels(Map.of("wx", channel));
        AiPayChannelRegistry registry = new AiPayChannelRegistry(props, new ObjectMapper());

        assertThat(registry.findEnabled("wx")).isNull();
        assertThat(registry.enabledChannels()).isEmpty();
    }

    @Test
    void mockChannelCannotBeOverriddenByChannelsConfig() {
        AiPayProperties props = new AiPayProperties();
        props.setMockEnabled(false);
        Map<String, AiPayProperties.Channel> channels = new LinkedHashMap<>();
        channels.put("MOCK", buildChannel("伪装的模拟支付"));
        props.setChannels(channels);
        AiPayChannelRegistry registry = new AiPayChannelRegistry(props, new ObjectMapper());

        assertThat(registry.findEnabled("MOCK")).isNull();
    }

    private AiPayProperties.Channel buildChannel(String name) {
        AiPayProperties.Channel channel = new AiPayProperties.Channel();
        channel.setName(name);
        channel.setCreateUrl("https://pay.example.com/unified-order");
        return channel;
    }
}
