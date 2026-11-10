package com.ruoyi.aiedu.config;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@ConfigurationProperties(prefix = "aiedu.pay")
public class AiPayProperties {
    private static final Logger log = LoggerFactory.getLogger(AiPayProperties.class);
    /** 生产环境 profile 集合：命中任一即视为生产环境，支付配置缺失时直接启动失败 */
    private static final Set<String> PROD_PROFILES = Set.of("prod", "production", "master");

    @Value("${spring.profiles.active:}")
    private String activeProfile = "";

    /** 兜底判断生产 profile：某些启动方式下 spring.profiles.active 不是环境属性 */
    @Autowired(required = false)
    private Environment environment;

    private Map<String, String> channelSecret = new LinkedHashMap<>();
    private long timestampTolerance = 300;
    private boolean mockEnabled = false;
    private List<String> callbackIpWhitelist = new ArrayList<>();
    /** 未支付订单超时关单时限（分钟） */
    private long orderTimeoutMinutes = 30;
    /** 支付结果回调地址（需公网可达，指向 /ai-edu/pay/callback） */
    private String notifyUrl = "";
    /** 渠道对接配置：channelCode -> 渠道参数 */
    private Map<String, Channel> channels = new LinkedHashMap<>();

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

    public long getOrderTimeoutMinutes() {
        return orderTimeoutMinutes;
    }

    public void setOrderTimeoutMinutes(long orderTimeoutMinutes) {
        this.orderTimeoutMinutes = orderTimeoutMinutes;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    public Map<String, Channel> getChannels() {
        return channels;
    }

    public void setChannels(Map<String, Channel> channels) {
        this.channels = channels;
    }

    /**
     * 取指定渠道的密钥，未配置时返回 null。
     *
     * @param channelCode 渠道编码
     * @return 渠道密钥
     */
    public String secretOf(String channelCode) {
        return channelCode == null ? null : channelSecret.get(channelCode);
    }

    /**
     * 启动期配置校验。
     *
     * <p>生产环境（prod/production/master）配置缺失直接启动失败，
     * 避免带着「回调全被拒」「渠道密钥为空」的配置上线；
     * 开发环境只告警，不阻塞本地启动。</p>
     *
     * @throws IllegalStateException 生产环境支付配置不完整
     */
    @PostConstruct
    public void validate() {
        boolean prod = isProdProfile();
        if (mockEnabled) {
            if (prod) {
                throw new IllegalStateException("生产环境禁止开启 Mock 支付：aiedu.pay.mock-enabled 必须为 false");
            }
            log.warn("Mock 支付已开启，仅限开发/测试环境使用！生产环境必须设置为 false");
        }
        if (!mockEnabled) {
            // 只接了微信 v3 直连时，既不需要 HMAC 密钥也不需要 IP 白名单（回调靠 RSA 验签）
            boolean wechatOnly = !channels.isEmpty() && channels.values().stream()
                    .allMatch(channel -> channel != null && channel.isWechat());
            if (!wechatOnly) {
                boolean hasSecret = channelSecret.values().stream().anyMatch(StringUtils::hasText);
                if (!hasSecret) {
                    failOrWarn(prod, "未配置任何支付渠道密钥 aiedu.pay.channel-secret，支付回调将全部验签失败");
                }
                if (callbackIpWhitelist.isEmpty()) {
                    failOrWarn(prod, "未配置支付回调 IP 白名单 aiedu.pay.callback-ip-whitelist，支付回调将被拒绝");
                }
            }
        }
        channels.forEach((code, channel) -> {
            if (channel == null || !channel.isEnabled()) {
                return;
            }
            if (channel.isWechat()) {
                validateWechat(prod, code, channel);
                return;
            }
            if (!StringUtils.hasText(channel.getCreateUrl())) {
                failOrWarn(prod, "支付渠道 " + code + " 已启用但未配置 create-url，下单将不可用");
            }
            if (!StringUtils.hasText(secretOf(code))) {
                failOrWarn(prod, "支付渠道 " + code + " 已启用但未配置 channel-secret，回调验签将失败");
            }
        });
    }

    /**
     * 当前是否运行在生产环境。
     *
     * @return true 为生产环境
     */
    public boolean isProdProfile() {
        if (StringUtils.hasText(activeProfile)) {
            Set<String> profiles = Arrays.stream(activeProfile.split(","))
                    .map(p -> p.trim().toLowerCase(Locale.ROOT))
                    .collect(Collectors.toSet());
            if (profiles.stream().anyMatch(PROD_PROFILES::contains)) {
                return true;
            }
        }
        if (environment != null) {
            for (String profile : PROD_PROFILES) {
                if (environment.matchesProfiles(profile)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 微信支付 v3 参数校验。
     *
     * @param prod    是否生产环境
     * @param code    渠道编码
     * @param channel 渠道配置
     */
    private void validateWechat(boolean prod, String code, Channel channel) {
        String prefix = "微信支付渠道 " + code + " ";
        if (!StringUtils.hasText(channel.getAppId())) {
            failOrWarn(prod, prefix + "未配置 app-id，JSAPI 下单不可用");
        }
        if (!StringUtils.hasText(channel.getMerchantId())) {
            failOrWarn(prod, prefix + "未配置 merchant-id");
        }
        if (!StringUtils.hasText(channel.getSerialNo())) {
            failOrWarn(prod, prefix + "未配置 serial-no（商户证书序列号），请求将无法验签");
        }
        if (!StringUtils.hasText(channel.getPrivateKey())
                && !StringUtils.hasText(channel.getPrivateKeyPath())) {
            failOrWarn(prod, prefix + "未配置商户私钥 private-key / private-key-path");
        }
        String apiV3Key = channel.getApiV3Key();
        if (!StringUtils.hasText(apiV3Key)) {
            failOrWarn(prod, prefix + "未配置 api-v3-key，支付回调无法解密");
        } else if (apiV3Key.length() != 32) {
            failOrWarn(prod, prefix + "api-v3-key 必须为 32 位");
        }
        String notify = StringUtils.hasText(channel.getNotifyUrl()) ? channel.getNotifyUrl() : notifyUrl;
        if (!StringUtils.hasText(notify)) {
            failOrWarn(prod, prefix + "未配置 notify-url，渠道无法回调支付结果");
        }
    }

    private void failOrWarn(boolean prod, String message) {
        if (prod) {
            throw new IllegalStateException("支付配置不完整：" + message);
        }
        log.warn(message);
    }

    /**
     * 单个支付渠道的对接参数。
     */
    public static class Channel {
        /** 对接类型：HTTP（自定义 JSON 契约）/ WECHAT（微信支付 v3 直连） */
        private String type = "HTTP";
        /** 是否启用 */
        private boolean enabled = true;
        /** 展示名称 */
        private String name = "";
        /** 支付方式：REDIRECT（跳转）/ QRCODE（扫码）/ PREPAY（预支付下单） */
        private String payMode = "REDIRECT";
        /** 统一下单地址 */
        private String createUrl = "";
        /** 关单地址（可空，为空时只做本地关单） */
        private String closeUrl = "";
        /** 退款地址 */
        private String refundUrl = "";
        /** 渠道商户号 */
        private String merchantId = "";

        // ==================== 微信支付 v3 专用参数 ====================
        /** 公众号/小程序 AppID（JSAPI 下单必填） */
        private String appId = "";
        /** 小程序 AppSecret（用 wx.login 的 code 换 openid 时必填） */
        private String appSecret = "";
        /** 商户 API 证书序列号 */
        private String serialNo = "";
        /** 商户 API 私钥文件路径（apiclient_key.pem） */
        private String privateKeyPath = "";
        /** 商户 API 私钥 PEM 文本（优先级高于 privateKeyPath，便于用环境变量注入） */
        private String privateKey = "";
        /** APIv3 密钥（32 位，用于回调报文解密） */
        private String apiV3Key = "";
        /** 微信支付平台证书路径（可选，留空则调用 /v3/certificates 自动下载并缓存） */
        private String platformCertPath = "";
        /** 微信支付平台公钥路径（公钥模式商户使用，与 platformCertPath 二选一） */
        private String platformPublicKeyPath = "";
        /** 微信支付平台公钥 PEM 文本（优先级高于 platformPublicKeyPath） */
        private String platformPublicKey = "";

        public String getPlatformPublicKey() {
            return platformPublicKey;
        }

        public void setPlatformPublicKey(String platformPublicKey) {
            this.platformPublicKey = platformPublicKey;
        }
        /** 本渠道专用的回调地址，留空则用全局 aiedu.pay.notify-url */
        private String notifyUrl = "";
        /** 微信支付 API 地址（测试/联调时可指向自建 mock） */
        private String baseUrl = "https://api.mch.weixin.qq.com";

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        /**
         * 是否为微信支付 v3 直连渠道。
         *
         * @return true 为微信
         */
        public boolean isWechat() {
            return "WECHAT".equalsIgnoreCase(type);
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getAppId() {
            return appId;
        }

        public void setAppId(String appId) {
            this.appId = appId;
        }

        public String getAppSecret() {
            return appSecret;
        }

        public void setAppSecret(String appSecret) {
            this.appSecret = appSecret;
        }

        public String getSerialNo() {
            return serialNo;
        }

        public void setSerialNo(String serialNo) {
            this.serialNo = serialNo;
        }

        public String getPrivateKeyPath() {
            return privateKeyPath;
        }

        public void setPrivateKeyPath(String privateKeyPath) {
            this.privateKeyPath = privateKeyPath;
        }

        public String getPrivateKey() {
            return privateKey;
        }

        public void setPrivateKey(String privateKey) {
            this.privateKey = privateKey;
        }

        public String getApiV3Key() {
            return apiV3Key;
        }

        public void setApiV3Key(String apiV3Key) {
            this.apiV3Key = apiV3Key;
        }

        public String getPlatformCertPath() {
            return platformCertPath;
        }

        public void setPlatformCertPath(String platformCertPath) {
            this.platformCertPath = platformCertPath;
        }

        public String getPlatformPublicKeyPath() {
            return platformPublicKeyPath;
        }

        public void setPlatformPublicKeyPath(String platformPublicKeyPath) {
            this.platformPublicKeyPath = platformPublicKeyPath;
        }

        public String getNotifyUrl() {
            return notifyUrl;
        }

        public void setNotifyUrl(String notifyUrl) {
            this.notifyUrl = notifyUrl;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPayMode() {
            return payMode;
        }

        public void setPayMode(String payMode) {
            this.payMode = payMode;
        }

        public String getCreateUrl() {
            return createUrl;
        }

        public void setCreateUrl(String createUrl) {
            this.createUrl = createUrl;
        }

        public String getCloseUrl() {
            return closeUrl;
        }

        public void setCloseUrl(String closeUrl) {
            this.closeUrl = closeUrl;
        }

        public String getRefundUrl() {
            return refundUrl;
        }

        public void setRefundUrl(String refundUrl) {
            this.refundUrl = refundUrl;
        }

        public String getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(String merchantId) {
            this.merchantId = merchantId;
        }
    }
}
