package com.ruoyi.aiedu.pay.wechat;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 微信支付 v3 直连客户端。
 *
 * <p>负责：APIv3 请求签名（WECHATPAY2-SHA256-RSA2048）、平台证书获取与缓存、
 * 回调验签、统一下单/查单/关单/退款等接口调用。</p>
 *
 * <p>HTTP 传输通过 {@link Transport} 注入，便于在单元测试中离线验证报文与签名。</p>
 *
 * @author ruoyi
 */
public class WechatPayClient {

    private static final Logger log = LoggerFactory.getLogger(WechatPayClient.class);

    private static final String SCHEMA = "WECHATPAY2-SHA256-RSA2048";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    private static final long CERT_CACHE_MILLIS = Duration.ofHours(12).toMillis();
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AiPayProperties.Channel config;
    private final ObjectMapper objectMapper;
    private final Transport transport;
    private final String baseUrl;

    private final PrivateKey merchantKey;
    /** 公钥模式：商户直接在商户平台下载的微信支付公钥 */
    private final PublicKey explicitPlatformKey;
    /** 证书模式且显式配置了平台证书：serial(大写十六进制) -> 证书 */
    private final Map<String, X509Certificate> explicitCerts;

    private final Map<String, PublicKey> certKeyCache = new ConcurrentHashMap<>();
    private volatile long certLoadedAt;

    /**
     * HTTP 传输抽象。
     */
    @FunctionalInterface
    public interface Transport {
        /**
         * 发送请求。
         *
         * @param method  方法
         * @param url     完整地址
         * @param headers 请求头
         * @param body    请求体（GET 为 null）
         * @return 响应
         * @throws IOException 网络异常
         * @throws InterruptedException 线程中断
         */
        Response send(String method, String url, Map<String, String> headers, String body)
                throws IOException, InterruptedException;
    }

    /**
     * 传输层响应。
     *
     * @param status HTTP 状态码
     * @param body   响应体
     */
    public record Response(int status, String body) {
    }

    /**
     * 生产用构造器（JDK HttpClient）。
     *
     * @param config       渠道配置
     * @param objectMapper JSON 工具
     */
    public WechatPayClient(AiPayProperties.Channel config, ObjectMapper objectMapper) {
        this(config, objectMapper, jdkTransport());
    }

    /**
     * 可注入传输层的构造器（测试用）。
     *
     * @param config       渠道配置
     * @param objectMapper JSON 工具
     * @param transport    传输层
     */
    public WechatPayClient(AiPayProperties.Channel config, ObjectMapper objectMapper, Transport transport) {
        this.config = config;
        this.objectMapper = objectMapper;
        this.transport = transport;
        this.baseUrl = StringUtils.hasText(config.getBaseUrl())
                ? config.getBaseUrl().replaceAll("/+$", "")
                : "https://api.mch.weixin.qq.com";
        this.merchantKey = loadMerchantKey(config);
        this.explicitPlatformKey = resolveExplicitPlatformKey(config);
        this.explicitCerts = loadExplicitCerts(config);
    }

    // ==================== 业务接口 ====================

    /**
     * 为 wx.requestPayment 生成 paySign。
     *
     * @param appId        小程序 AppID
     * @param timeStamp    秒级时间戳
     * @param nonceStr     随机串
     * @param packageValue prepay_id=xxx
     * @return Base64 签名
     */
    public String signPayParams(String appId, String timeStamp, String nonceStr, String packageValue) {
        return WechatPayCrypto.sign(
                appId + "\n" + timeStamp + "\n" + nonceStr + "\n" + packageValue + "\n", merchantKey);
    }

    /**
     * JSAPI 下单。
     *
     * @param body 请求体
     * @return prepay_id
     */
    public String jsapiPrepay(ObjectNode body) {
        return post("/v3/pay/transactions/jsapi", body).path("prepay_id").asText("");
    }

    /**
     * Native（扫码）下单。
     *
     * @param body 请求体
     * @return code_url
     */
    public String nativePrepay(ObjectNode body) {
        return post("/v3/pay/transactions/native", body).path("code_url").asText("");
    }

    /**
     * 按商户订单号查单。
     *
     * @param outTradeNo 商户订单号
     * @return 微信订单对象
     */
    public JsonNode queryByOutTradeNo(String outTradeNo) {
        String path = "/v3/pay/transactions/out-trade-no/" + encode(outTradeNo)
                + "?mchid=" + encode(config.getMerchantId());
        return get(path);
    }

    /**
     * 关闭未支付订单。
     *
     * @param outTradeNo 商户订单号
     */
    public void close(String outTradeNo) {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("mchid", config.getMerchantId());
        post("/v3/pay/transactions/out-trade-no/" + encode(outTradeNo) + "/close", body);
    }

    /**
     * 申请退款。
     *
     * @param body 请求体
     * @return 微信退款单对象
     */
    public JsonNode refund(ObjectNode body) {
        return post("/v3/refund/domestic/refunds", body);
    }

    /**
     * 校验回调签名并返回回调报文（尚未解密 resource）。
     *
     * @param timestamp 头 Wechatpay-Timestamp
     * @param nonce     头 Wechatpay-Nonce
     * @param signature 头 Wechatpay-Signature
     * @param serial    头 Wechatpay-Serial
     * @param body      原始请求体
     * @param tolerance 允许的时间偏差（秒）
     * @return 回调 JSON
     */
    public JsonNode verifyCallback(String timestamp, String nonce, String signature, String serial,
                                   String body, long tolerance) {
        if (!StringUtils.hasText(timestamp) || !StringUtils.hasText(nonce)
                || !StringUtils.hasText(signature) || !StringUtils.hasText(serial)) {
            throw new ServiceException("微信支付回调缺少签名头");
        }
        long ts;
        try {
            ts = Long.parseLong(timestamp);
        } catch (NumberFormatException ex) {
            throw new ServiceException("微信支付回调时间戳格式错误");
        }
        long skew = Math.abs(System.currentTimeMillis() / 1000 - ts);
        if (skew > tolerance) {
            throw new ServiceException("微信支付回调已过期（时间偏差 " + skew + " 秒）");
        }
        PublicKey key = resolvePlatformKey(serial);
        String message = timestamp + "\n" + nonce + "\n" + body + "\n";
        if (!WechatPayCrypto.verify(message, signature, key)) {
            throw new ServiceException("微信支付回调签名校验失败");
        }
        try {
            JsonNode node = objectMapper.readTree(body);
            if (node == null || !node.isObject()) {
                throw new ServiceException("微信支付回调报文为空");
            }
            return node;
        } catch (IOException ex) {
            throw new ServiceException("微信支付回调报文解析失败");
        }
    }

    /**
     * 解密回调报文中的 resource 字段。
     *
     * @param callback 回调 JSON
     * @return 解密后的业务报文
     */
    public JsonNode decryptResource(JsonNode callback) {
        JsonNode resource = callback.path("resource");
        String ciphertext = resource.path("ciphertext").asText("");
        String nonce = resource.path("nonce").asText("");
        String associatedData = resource.path("associated_data").asText("");
        if (!StringUtils.hasText(ciphertext) || !StringUtils.hasText(nonce)) {
            throw new ServiceException("微信支付回调缺少加密报文");
        }
        String plain = WechatPayCrypto.decryptAesGcm(ciphertext, nonce, associatedData, config.getApiV3Key());
        try {
            return objectMapper.readTree(plain);
        } catch (IOException ex) {
            throw new ServiceException("微信支付回调报文解密后无法解析");
        }
    }

    // ==================== 请求签名与发送 ====================

    private JsonNode post(String path, JsonNode body) {
        String payload;
        try {
            payload = body == null ? "" : objectMapper.writeValueAsString(body);
        } catch (IOException ex) {
            throw new ServiceException("微信支付请求序列化失败");
        }
        return execute("POST", path, payload);
    }

    private JsonNode get(String path) {
        return execute("GET", path, "");
    }

    private JsonNode execute(String method, String path, String body) {
        long timestamp = System.currentTimeMillis() / 1000;
        String nonce = randomNonce();
        String message = method + "\n" + path + "\n" + timestamp + "\n" + nonce + "\n" + body + "\n";
        String signature = WechatPayCrypto.sign(message, merchantKey);
        String authorization = SCHEMA
                + " mchid=\"" + config.getMerchantId() + "\""
                + ",nonce_str=\"" + nonce + "\""
                + ",signature=\"" + signature + "\""
                + ",timestamp=\"" + timestamp + "\""
                + ",serial_no=\"" + config.getSerialNo() + "\"";

        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Authorization", authorization);
        headers.put("Accept", "application/json");
        headers.put("Content-Type", "application/json");
        headers.put("User-Agent", "ruoyi-ai-edu/1.0");

        Response response;
        try {
            response = transport.send(method, baseUrl + path, headers, "POST".equals(method) ? body : null);
        } catch (IOException ex) {
            throw new ServiceException("微信支付请求失败: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ServiceException("微信支付请求被中断");
        }
        JsonNode node = parse(response.body());
        if (response.status() < 200 || response.status() >= 300) {
            String code = node == null ? "" : node.path("code").asText("");
            String messageText = node == null ? response.body() : node.path("message").asText("");
            log.warn("微信支付接口失败 method={} path={} status={} code={} message={}",
                    method, path, response.status(), code, messageText);
            throw new ServiceException("微信支付接口返回失败: "
                    + (StringUtils.hasText(messageText) ? messageText : "HTTP " + response.status()));
        }
        if (node == null) {
            throw new ServiceException("微信支付返回内容为空");
        }
        return node;
    }

    private JsonNode parse(String body) {
        if (!StringUtils.hasText(body)) {
            return null;
        }
        try {
            return objectMapper.readTree(body);
        } catch (IOException ex) {
            return null;
        }
    }

    // ==================== 平台证书 ====================

    /**
     * 按 Wechatpay-Serial 找到对应的平台公钥。
     */
    private PublicKey resolvePlatformKey(String serial) {
        if (explicitPlatformKey != null) {
            return explicitPlatformKey;
        }
        X509Certificate explicit = explicitCerts.get(serial.toUpperCase(Locale.ROOT));
        if (explicit != null) {
            return explicit.getPublicKey();
        }
        PublicKey cached = certKeyCache.get(serial);
        if (cached != null && System.currentTimeMillis() - certLoadedAt < CERT_CACHE_MILLIS) {
            return cached;
        }
        refreshCertificates();
        PublicKey key = certKeyCache.get(serial);
        if (key == null) {
            throw new ServiceException("未找到微信支付平台证书，serial=" + serial
                    + "；请检查 platform-cert-path 配置或网络连通性");
        }
        return key;
    }

    /**
     * 下载并解密平台证书（/v3/certificates 返回的证书是加密的，需用 APIv3 密钥解密）。
     */
    private synchronized void refreshCertificates() {
        if (System.currentTimeMillis() - certLoadedAt < 60_000L) {
            return;
        }
        JsonNode data = get("/v3/certificates").path("data");
        if (!data.isArray() || data.isEmpty()) {
            throw new ServiceException("微信支付平台证书列表为空");
        }
        Map<String, PublicKey> fresh = new HashMap<>();
        for (JsonNode item : data) {
            String serial = item.path("serial_no").asText("");
            JsonNode encrypted = item.path("encrypt_certificate");
            String plain = WechatPayCrypto.decryptAesGcm(
                    encrypted.path("ciphertext").asText(""),
                    encrypted.path("nonce").asText(""),
                    encrypted.path("associated_data").asText(""),
                    config.getApiV3Key());
            try {
                X509Certificate cert = WechatPayCrypto.parseCertificate(plain);
                fresh.put(serial.toUpperCase(Locale.ROOT), cert.getPublicKey());
            } catch (Exception ex) {
                log.warn("解析微信支付平台证书失败 serial={} err={}", serial, ex.getMessage());
            }
        }
        certKeyCache.putAll(fresh);
        certLoadedAt = System.currentTimeMillis();
        log.info("微信支付平台证书已刷新 count={}", fresh.size());
    }

    private static Map<String, X509Certificate> loadExplicitCerts(AiPayProperties.Channel config) {
        Map<String, X509Certificate> certs = new HashMap<>();
        if (!StringUtils.hasText(config.getPlatformCertPath())) {
            return certs;
        }
        X509Certificate cert = WechatPayCrypto.parseCertificate(
                WechatPayCrypto.readPem(config.getPlatformCertPath()));
        certs.put(cert.getSerialNumber().toString(16).toUpperCase(Locale.ROOT), cert);
        return certs;
    }

    private static PublicKey resolveExplicitPlatformKey(AiPayProperties.Channel config) {
        if (StringUtils.hasText(config.getPlatformPublicKey())) {
            return WechatPayCrypto.parsePublicKey(config.getPlatformPublicKey());
        }
        if (StringUtils.hasText(config.getPlatformPublicKeyPath())) {
            return WechatPayCrypto.parsePublicKey(WechatPayCrypto.readPem(config.getPlatformPublicKeyPath()));
        }
        return null;
    }

    private static PrivateKey loadMerchantKey(AiPayProperties.Channel config) {
        String pem = StringUtils.hasText(config.getPrivateKey())
                ? config.getPrivateKey()
                : WechatPayCrypto.readPem(config.getPrivateKeyPath());
        return WechatPayCrypto.parsePrivateKey(pem);
    }

    private static String randomNonce() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes).toUpperCase(Locale.ROOT);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    private static Transport jdkTransport() {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        return (method, url, headers, body) -> {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(REQUEST_TIMEOUT);
            headers.forEach(builder::header);
            builder.method(method, body == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
            java.net.http.HttpResponse<String> response = client.send(builder.build(),
                    java.net.http.HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return new Response(response.statusCode(), response.body());
        };
    }
}
