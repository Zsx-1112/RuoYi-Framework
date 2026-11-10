package com.ruoyi.aiedu.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 支付配置启动期校验测试。
 *
 * <p>生产环境配置缺失必须启动失败，否则会出现「上线后所有回调验签失败」
 * 或「IP 白名单为空拒绝全部回调」这类只能靠用户投诉才发现的问题。</p>
 */
class AiPayPropertiesTest {

    @Test
    void prodRejectsMockPay() {
        AiPayProperties props = build("prod", true);

        assertThatThrownBy(props::validate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Mock");
    }

    @Test
    void prodRequiresChannelSecret() {
        AiPayProperties props = build("prod", false);
        props.setCallbackIpWhitelist(List.of("127.0.0.1"));

        assertThatThrownBy(props::validate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("channel-secret");
    }

    @Test
    void prodRequiresCallbackIpWhitelist() {
        AiPayProperties props = build("prod", false);
        props.setChannelSecret(Map.of("wx", "secret"));

        assertThatThrownBy(props::validate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("callback-ip-whitelist");
    }

    @Test
    void prodStartsWithCompleteConfig() {
        AiPayProperties props = build("prod", false);
        props.setChannelSecret(Map.of("wx", "secret"));
        props.setCallbackIpWhitelist(List.of("127.0.0.1"));

        assertThatCode(props::validate).doesNotThrowAnyException();
    }

    @Test
    void devOnlyWarnsWhenConfigMissing() {
        AiPayProperties props = build("dev", false);

        assertThatCode(props::validate).doesNotThrowAnyException();
    }

    @Test
    void enabledChannelWithoutSecretFailsInProd() {
        AiPayProperties props = build("prod", false);
        props.setChannelSecret(Map.of("wx", "secret"));
        props.setCallbackIpWhitelist(List.of("127.0.0.1"));
        AiPayProperties.Channel alipay = new AiPayProperties.Channel();
        alipay.setCreateUrl("https://pay.example.com/alipay");
        props.setChannels(Map.of("alipay", alipay));

        assertThatThrownBy(props::validate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("alipay");
    }

    @Test
    void prodAcceptsWechatOnlyConfigWithoutHmacSecretOrIpWhitelist() {
        AiPayProperties props = build("prod", false);
        props.setChannels(Map.of("WECHAT", wechatChannel()));

        assertThatCode(props::validate).doesNotThrowAnyException();
    }

    @Test
    void prodWechatChannelWithoutApiV3KeyFails() {
        AiPayProperties props = build("prod", false);
        AiPayProperties.Channel wechat = wechatChannel();
        wechat.setApiV3Key("short");
        props.setChannels(Map.of("WECHAT", wechat));

        assertThatThrownBy(props::validate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("api-v3-key");
    }

    @Test
    void detectsProdProfileFromCommaSeparatedList() {
        AiPayProperties props = build("dev, PROD", false);

        assertThat(props.isProdProfile()).isTrue();
    }

    @Test
    void defaultsAreSafe() {
        AiPayProperties props = build("dev", false);

        assertThat(props.isMockEnabled()).isFalse();
        assertThat(props.getOrderTimeoutMinutes()).isEqualTo(30);
        assertThat(props.getTimestampTolerance()).isEqualTo(300);
    }

    private AiPayProperties.Channel wechatChannel() {
        AiPayProperties.Channel wechat = new AiPayProperties.Channel();
        wechat.setType("WECHAT");
        wechat.setAppId("wxappid");
        wechat.setMerchantId("1900000000");
        wechat.setSerialNo("SERIAL");
        wechat.setPrivateKey("-----BEGIN PRIVATE KEY-----");
        wechat.setApiV3Key("0123456789abcdef0123456789abcdef");
        wechat.setNotifyUrl("https://edu.example.com/ai-edu/pay/callback/wechat");
        return wechat;
    }

    private AiPayProperties build(String profiles, boolean mockEnabled) {
        AiPayProperties props = new AiPayProperties();
        ReflectionTestUtils.setField(props, "activeProfile", profiles);
        props.setMockEnabled(mockEnabled);
        return props;
    }
}
