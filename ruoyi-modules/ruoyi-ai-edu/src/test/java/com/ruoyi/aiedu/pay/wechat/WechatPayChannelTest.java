package com.ruoyi.aiedu.pay.wechat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.security.KeyPair;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.dto.AiPayCallbackDTO;
import com.ruoyi.aiedu.domain.vo.AiPayOrderVO;
import com.ruoyi.aiedu.pay.AiChannelRefundResult;
import com.ruoyi.aiedu.pay.AiPayContext;
import com.ruoyi.aiedu.pay.AiPayQueryResult;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 微信支付 v3 渠道适配：下单签名、退款状态、回调验签解密。
 */
class WechatPayChannelTest {

    private static final String API_V3_KEY = "0123456789abcdef0123456789abcdef";

    private static final KeyPair MERCHANT_KEY_PAIR = generateKeyPair();
    private static final KeyPair PLATFORM_KEY_PAIR = generateKeyPair();

    private final ObjectMapper objectMapper = new ObjectMapper();
    private RecordingTransport transport;
    private WechatPayChannel channel;

    @BeforeEach
    void setUp() throws Exception {
        transport = new RecordingTransport();

        AiPayProperties.Channel config = new AiPayProperties.Channel();
        config.setType("WECHAT");
        config.setName("微信支付");
        config.setAppId("wxappid0001");
        config.setAppSecret("secret");
        config.setMerchantId("1900000000");
        config.setSerialNo("SERIAL0001");
        config.setPrivateKey(WechatPayCryptoTest.toPem("PRIVATE KEY", MERCHANT_KEY_PAIR.getPrivate().getEncoded()));
        config.setApiV3Key(API_V3_KEY);
        config.setPlatformPublicKey(
                WechatPayCryptoTest.toPem("PUBLIC KEY", PLATFORM_KEY_PAIR.getPublic().getEncoded()));
        config.setNotifyUrl("https://edu.example.com/ai-edu/pay/callback/wechat");

        channel = new WechatPayChannel("WECHAT", config, objectMapper,
                new WechatPayClient(config, objectMapper, transport));
    }

    @Test
    void jsapiOrderReturnsPayParamsSignedByMerchantKey() {
        transport.response = "{\"prepay_id\":\"wx20261110001\"}";
        AiOrder order = order("AIE1", "30.00");

        AiPayOrderVO vo = channel.createOrder(order,
                new AiPayContext("127.0.0.1", "JSAPI", "openid-001", new Date(System.currentTimeMillis() + 600_000)));

        assertThat(vo.getPayMode()).isEqualTo("PREPAY");
        assertThat(vo.getExtra()).containsEntry("package", "prepay_id=wx20261110001")
                .containsEntry("signType", "RSA")
                .containsEntry("appId", "wxappid0001");
        assertThat(transport.paths).containsExactly("/v3/pay/transactions/jsapi");
        assertThat(transport.bodies.get(0)).contains("\"openid\":\"openid-001\"")
                .contains("\"total\":3000")
                .contains("\"out_trade_no\":\"AIE1\"")
                .contains("\"notify_url\":\"https://edu.example.com/ai-edu/pay/callback/wechat\"");

        String signed = "wxappid0001" + "\n" + vo.getExtra().get("timeStamp") + "\n"
                + vo.getExtra().get("nonceStr") + "\n" + vo.getExtra().get("package") + "\n";
        assertThat(WechatPayCrypto.verify(signed, vo.getExtra().get("paySign"), MERCHANT_KEY_PAIR.getPublic()))
                .isTrue();
        assertThat(transport.headers.get(0).get("Authorization"))
                .startsWith("WECHATPAY2-SHA256-RSA2048 mchid=\"1900000000\"")
                .contains("serial_no=\"SERIAL0001\"");
    }

    @Test
    void jsapiOrderRequiresOpenId() {
        assertThatThrownBy(() -> channel.createOrder(order("AIE1", "30.00"),
                new AiPayContext("127.0.0.1", "JSAPI", null, new Date())))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("openid");
    }

    @Test
    void nativeOrderReturnsQrCodeUrl() {
        transport.response = "{\"code_url\":\"weixin://wxpay/bizpayurl?pr=abc\"}";
        AiOrder order = order("AIE2", "100.00");

        AiPayOrderVO vo = channel.createOrder(order, AiPayContext.of("127.0.0.1", new Date()));

        assertThat(vo.getPayMode()).isEqualTo("QRCODE");
        assertThat(vo.getPayUrl()).isEqualTo("weixin://wxpay/bizpayurl?pr=abc");
        assertThat(vo.getExtra().get("qrCodeBase64")).startsWith("iVBORw0KGgo");
        assertThat(transport.paths).containsExactly("/v3/pay/transactions/native");
        assertThat(transport.bodies.get(0)).contains("\"total\":10000");
    }

    @Test
    void refundReportsProcessingWhenWechatAcceptsAsynchronously() {
        transport.response = "{\"refund_id\":\"5030000001\",\"status\":\"PROCESSING\"}";

        AiChannelRefundResult result = channel.refundOrder(order("AIE3", "30.00"), "AIR001",
                new BigDecimal("30.00"), "用户申请");

        assertThat(result.settled()).isFalse();
        assertThat(result.channelRefundNo()).isEqualTo("5030000001");
        assertThat(transport.paths).containsExactly("/v3/refund/domestic/refunds");
        assertThat(transport.bodies.get(0)).contains("\"out_refund_no\":\"AIR001\"")
                .contains("\"refund\":3000")
                .contains("\"total\":3000");
    }

    @Test
    void refundThrowsWhenWechatRejects() {
        transport.response = "{\"refund_id\":\"5030000002\",\"status\":\"CLOSED\"}";

        assertThatThrownBy(() -> channel.refundOrder(order("AIE4", "30.00"), "AIR002",
                new BigDecimal("30.00"), "用户申请"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("CLOSED");
    }

    @Test
    void queryMapsTradeStateAndAmount() {
        transport.response = "{\"trade_state\":\"SUCCESS\",\"transaction_id\":\"4200001\","
                + "\"amount\":{\"total\":3000}}";

        AiPayQueryResult result = channel.query(order("AIE5", "30.00"));

        assertThat(result.isPaid()).isTrue();
        assertThat(result.tradeNo()).isEqualTo("4200001");
        assertThat(result.paidAmount()).isEqualByComparingTo("30.00");
        assertThat(transport.paths.get(0))
                .isEqualTo("/v3/pay/transactions/out-trade-no/AIE5?mchid=1900000000");
    }

    @Test
    void parsesEncryptedPaymentCallbackAfterSignatureVerification() throws Exception {
        String resource = "{\"mchid\":\"1900000000\",\"out_trade_no\":\"AIE6\","
                + "\"transaction_id\":\"4200009\",\"trade_state\":\"SUCCESS\","
                + "\"amount\":{\"total\":3000}}";

        AiPayCallbackDTO dto = parseCallback("TRANSACTION.SUCCESS", resource);

        assertThat(dto.getOrderNo()).isEqualTo("AIE6");
        assertThat(dto.getChannelCode()).isEqualTo("WECHAT");
        assertThat(dto.getPayStatus()).isEqualTo("SUCCESS");
        assertThat(dto.getTradeNo()).isEqualTo("4200009");
        assertThat(dto.getPayAmount()).isEqualByComparingTo("30.00");
    }

    @Test
    void parsesEncryptedRefundCallback() throws Exception {
        String resource = "{\"mchid\":\"1900000000\",\"out_trade_no\":\"AIE7\","
                + "\"transaction_id\":\"4200010\",\"refund_id\":\"5030009\","
                + "\"refund_status\":\"SUCCESS\",\"amount\":{\"total\":3000,\"refund\":3000}}";

        AiPayCallbackDTO dto = parseCallback("REFUND.SUCCESS", resource);

        assertThat(dto.getPayStatus()).isEqualTo("REFUND");
        assertThat(dto.getTradeNo()).isEqualTo("5030009");
        assertThat(dto.getPayAmount()).isEqualByComparingTo("30.00");
    }

    @Test
    void mapsRefundAbnormalToRefundFailed() throws Exception {
        String resource = "{\"mchid\":\"1900000000\",\"out_trade_no\":\"AIE8\","
                + "\"refund_id\":\"5030010\",\"refund_status\":\"ABNORMAL\","
                + "\"amount\":{\"total\":3000,\"refund\":3000}}";

        AiPayCallbackDTO dto = parseCallback("REFUND.ABNORMAL", resource);

        assertThat(dto).isNotNull();
        assertThat(dto.getPayStatus()).isEqualTo("REFUND_FAILED");
        assertThat(dto.getTradeNo()).isEqualTo("5030010");
        assertThat(dto.getPayAmount()).isEqualByComparingTo("30.00");
    }

    @Test
    void rejectsCallbackWithTamperedBody() throws Exception {
        String resource = "{\"mchid\":\"1900000000\",\"out_trade_no\":\"AIE9\","
                + "\"transaction_id\":\"4200011\",\"amount\":{\"total\":3000}}";
        Callback callback = buildCallback("TRANSACTION.SUCCESS", resource);
        String tampered = callback.body.replace("\"id\":\"EV-1\"", "\"id\":\"EV-2\"");

        assertThatThrownBy(() -> channel.parseCallback(callback.headers, tampered, 300))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("签名");
    }

    @Test
    void rejectsCallbackWithStaleTimestamp() throws Exception {
        String resource = "{\"mchid\":\"1900000000\",\"out_trade_no\":\"AIE10\","
                + "\"transaction_id\":\"4200012\",\"amount\":{\"total\":3000}}";
        Callback callback = buildCallback("TRANSACTION.SUCCESS", resource);
        String oldTs = String.valueOf(System.currentTimeMillis() / 1000 - 3600);
        String oldSignature = WechatPayCrypto.sign(
                oldTs + "\n" + callback.nonce + "\n" + callback.body + "\n", PLATFORM_KEY_PAIR.getPrivate());
        callback.headers.put("Wechatpay-Timestamp", oldTs);
        callback.headers.put("Wechatpay-Signature", oldSignature);

        assertThatThrownBy(() -> channel.parseCallback(callback.headers, callback.body, 300))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("过期");
    }

    // ==================== helpers ====================

    private AiPayCallbackDTO parseCallback(String eventType, String resourcePlain) throws Exception {
        Callback callback = buildCallback(eventType, resourcePlain);
        return channel.parseCallback(callback.headers, callback.body, 300);
    }

    private Callback buildCallback(String eventType, String resourcePlain) throws Exception {
        String nonce = "abcdefghijkl";
        String ciphertext = WechatPayCryptoTest.encryptGcm(resourcePlain, API_V3_KEY, nonce, "transaction");
        Map<String, Object> resource = new LinkedHashMap<>();
        resource.put("algorithm", "AEAD_AES_256_GCM");
        resource.put("ciphertext", ciphertext);
        resource.put("nonce", nonce);
        resource.put("associated_data", "transaction");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", "EV-1");
        payload.put("event_type", eventType);
        payload.put("resource_type", "encrypt-resource");
        payload.put("resource", resource);
        String body = objectMapper.writeValueAsString(payload);

        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String signature = WechatPayCrypto.sign(timestamp + "\n" + nonce + "\n" + body + "\n",
                PLATFORM_KEY_PAIR.getPrivate());
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Wechatpay-Timestamp", timestamp);
        headers.put("Wechatpay-Nonce", nonce);
        headers.put("Wechatpay-Signature", signature);
        headers.put("Wechatpay-Serial", "PLATFORM0001");
        return new Callback(headers, body, nonce);
    }

    private static KeyPair generateKeyPair() {
        try {
            return WechatPayCryptoTest.rsaKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private AiOrder order(String orderNo, String amount) {
        AiOrder order = new AiOrder();
        order.setOrderNo(orderNo);
        order.setPlanName("专业会员");
        order.setAmount(new BigDecimal(amount));
        return order;
    }

    private record Callback(Map<String, String> headers, String body, String nonce) {
    }

    private static final class RecordingTransport implements WechatPayClient.Transport {
        private final List<String> paths = new ArrayList<>();
        private final List<String> bodies = new ArrayList<>();
        private final List<Map<String, String>> headers = new ArrayList<>();
        private String response = "{}";

        @Override
        public WechatPayClient.Response send(String method, String url, Map<String, String> headerMap,
                                             String body) {
            paths.add(url.substring(url.indexOf("/v3")));
            bodies.add(body == null ? "" : body);
            headers.add(headerMap);
            return new WechatPayClient.Response(200, response);
        }
    }
}
