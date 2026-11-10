package com.ruoyi.aiedu.pay.wechat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.dto.AiPayCallbackDTO;
import com.ruoyi.aiedu.domain.vo.AiPayOrderVO;
import com.ruoyi.aiedu.pay.AiChannelRefundResult;
import com.ruoyi.aiedu.pay.AiPayContext;
import com.ruoyi.aiedu.pay.AiPayQueryResult;
import com.ruoyi.aiedu.pay.IAiPayChannel;
import com.ruoyi.aiedu.util.AiQrCodeUtils;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 微信支付 v3 直连渠道。
 *
 * <p>支持小程序 JSAPI 支付与 PC 扫码（Native）支付；回调通过 RSA 验签 + AES-256-GCM 解密，
 * 不依赖 IP 白名单。退款为异步：微信返回 PROCESSING 时本地订单保持已支付，等退款回调落终态。</p>
 *
 * @author ruoyi
 */
public class WechatPayChannel implements IAiPayChannel {

    /** 渠道编码 */
    public static final String CHANNEL_CODE = "WECHAT";
    /** 支付方式：小程序 JSAPI */
    public static final String MODE_JSAPI = "JSAPI";
    /** 支付方式：PC 扫码 */
    public static final String MODE_NATIVE = "NATIVE";

    private static final Logger log = LoggerFactory.getLogger(WechatPayChannel.class);
    private static final DateTimeFormatter EXPIRE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX").withZone(ZoneId.systemDefault());
    private static final int DESCRIPTION_MAX = 127;

    private final String channelCode;
    private final AiPayProperties.Channel config;
    private final ObjectMapper objectMapper;
    private final WechatPayClient injectedClient;
    private final String notifyUrl;
    /** 懒加载：渠道未启用或密钥文件有问题时不影响服务启动，错误留到真正下单时暴露 */
    private volatile WechatPayClient lazyClient;

    /**
     * 构造微信支付渠道。
     *
     * @param channelCode  渠道编码
     * @param config       渠道配置
     * @param objectMapper JSON 工具
     * @param client       微信支付客户端；传 null 时按配置懒加载（避免启动期读取密钥文件）
     */
    public WechatPayChannel(String channelCode, AiPayProperties.Channel config, ObjectMapper objectMapper,
                            WechatPayClient client) {
        this.channelCode = channelCode;
        this.config = config;
        this.objectMapper = objectMapper;
        this.injectedClient = client;
        this.notifyUrl = config.getNotifyUrl();
    }

    @Override
    public String getChannelCode() {
        return channelCode;
    }

    @Override
    public String getChannelName() {
        return StringUtils.hasText(config.getName()) ? config.getName() : "微信支付";
    }

    @Override
    public boolean isEnabled() {
        return config.isEnabled()
                && StringUtils.hasText(config.getAppId())
                && StringUtils.hasText(config.getMerchantId())
                && StringUtils.hasText(config.getSerialNo())
                && StringUtils.hasText(config.getApiV3Key())
                && (StringUtils.hasText(config.getPrivateKey())
                    || StringUtils.hasText(config.getPrivateKeyPath()));
    }

    @Override
    public String getPayMode() {
        return "PREPAY";
    }

    @Override
    public AiPayOrderVO createOrder(AiOrder order, String clientIp, Date expireTime) {
        return createOrder(order, AiPayContext.of(clientIp, expireTime));
    }

    @Override
    public AiPayOrderVO createOrder(AiOrder order, AiPayContext context) {
        String mode = StringUtils.hasText(context.payMode())
                ? context.payMode().toUpperCase(Locale.ROOT)
                : (StringUtils.hasText(context.openId()) ? MODE_JSAPI : MODE_NATIVE);
        if (MODE_JSAPI.equals(mode)) {
            return createJsapiOrder(order, context);
        }
        if (MODE_NATIVE.equals(mode)) {
            return createNativeOrder(order, context);
        }
        throw new ServiceException("微信支付不支持该支付方式: " + mode);
    }

    private AiPayOrderVO createJsapiOrder(AiOrder order, AiPayContext context) {
        if (!StringUtils.hasText(context.openId())) {
            throw new ServiceException("小程序支付需要 openid，请在小程序内发起支付");
        }
        ObjectNode body = baseBody(order, context.expireTime());
        ObjectNode payer = body.putObject("payer");
        payer.put("openid", context.openId());

        String prepayId = client().jsapiPrepay(body);
        if (!StringUtils.hasText(prepayId)) {
            throw new ServiceException("微信支付下单失败：未返回 prepay_id");
        }
        String timeStamp = String.valueOf(Instant.now().getEpochSecond());
        String nonceStr = nonce();
        String packageValue = "prepay_id=" + prepayId;
        String paySign = client().signPayParams(config.getAppId(), timeStamp, nonceStr, packageValue);

        AiPayOrderVO vo = baseVo(order, context.expireTime());
        vo.setPayMode("PREPAY");
        Map<String, String> extra = new LinkedHashMap<>();
        extra.put("appId", config.getAppId());
        extra.put("timeStamp", timeStamp);
        extra.put("nonceStr", nonceStr);
        extra.put("package", packageValue);
        extra.put("signType", "RSA");
        extra.put("paySign", paySign);
        vo.setExtra(extra);
        return vo;
    }

    private AiPayOrderVO createNativeOrder(AiOrder order, AiPayContext context) {
        String codeUrl = client().nativePrepay(baseBody(order, context.expireTime()));
        if (!StringUtils.hasText(codeUrl)) {
            throw new ServiceException("微信支付下单失败：未返回 code_url");
        }
        AiPayOrderVO vo = baseVo(order, context.expireTime());
        vo.setPayMode("QRCODE");
        vo.setPayUrl(codeUrl);
        // PC 端不引二维码库：后端直接出图，前端拿 base64 展示
        vo.getExtra().put("qrCodeBase64", AiQrCodeUtils.toPngBase64(codeUrl, 240));
        return vo;
    }

    private ObjectNode baseBody(AiOrder order, Date expireTime) {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("appid", config.getAppId());
        body.put("mchid", config.getMerchantId());
        body.put("description", describe(order));
        body.put("out_trade_no", order.getOrderNo());
        body.put("notify_url", notifyUrl);
        if (expireTime != null) {
            body.put("time_expire", EXPIRE_FORMAT.format(expireTime.toInstant()));
        }
        ObjectNode amount = body.putObject("amount");
        amount.put("total", toFen(order.getAmount()));
        amount.put("currency", "CNY");
        return body;
    }

    private AiPayOrderVO baseVo(AiOrder order, Date expireTime) {
        AiPayOrderVO vo = new AiPayOrderVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setPlanName(order.getPlanName());
        vo.setAmount(order.getAmount());
        vo.setChannelCode(channelCode);
        vo.setChannelName(getChannelName());
        vo.setExpireTime(expireTime);
        return vo;
    }

    private String describe(AiOrder order) {
        String name = StringUtils.hasText(order.getPlanName()) ? order.getPlanName() : "课程订单";
        return name.length() > DESCRIPTION_MAX ? name.substring(0, DESCRIPTION_MAX) : name;
    }

    @Override
    public AiPayQueryResult query(AiOrder order) {
        JsonNode data = client().queryByOutTradeNo(order.getOrderNo());
        String state = data.path("trade_state").asText("");
        String tradeNo = data.path("transaction_id").asText("");
        JsonNode total = data.path("amount").path("total");
        BigDecimal paid = total.isNumber() ? fromFen(total.asLong()) : null;
        return new AiPayQueryResult(state, tradeNo, paid);
    }

    @Override
    public void closeOrder(AiOrder order) {
        try {
            client().close(order.getOrderNo());
        } catch (ServiceException ex) {
            // 订单不存在/已支付/已关闭都无需处理，其余错误交给调用方记录
            log.info("微信关单未成功（可忽略） orderNo={} err={}", order.getOrderNo(), ex.getMessage());
        }
    }

    @Override
    public String refund(AiOrder order, String refundNo, BigDecimal refundAmount, String reason) {
        return refundOrder(order, refundNo, refundAmount, reason).channelRefundNo();
    }

    @Override
    public AiChannelRefundResult refundOrder(AiOrder order, String refundNo, BigDecimal refundAmount, String reason) {
        BigDecimal amount = refundAmount == null ? BigDecimal.ZERO : refundAmount;
        ObjectNode body = objectMapper.createObjectNode();
        body.put("out_trade_no", order.getOrderNo());
        body.put("out_refund_no", refundNo);
        body.put("reason", StringUtils.hasText(reason) ? reason : "订单退款");
        body.put("notify_url", notifyUrl);
        ObjectNode amountNode = body.putObject("amount");
        amountNode.put("refund", toFen(amount));
        amountNode.put("total", toFen(order.getAmount()));
        amountNode.put("currency", "CNY");

        JsonNode data = client().refund(body);
        String refundId = data.path("refund_id").asText("");
        String channelRefundNo = StringUtils.hasText(refundId) ? refundId : refundNo;
        String status = data.path("status").asText("");
        if ("SUCCESS".equalsIgnoreCase(status)) {
            return AiChannelRefundResult.settled(channelRefundNo);
        }
        if ("PROCESSING".equalsIgnoreCase(status) || status.isEmpty()) {
            log.info("微信退款已受理，等待回调 refundNo={} refundId={} status={}", refundNo, channelRefundNo, status);
            return AiChannelRefundResult.processing(channelRefundNo);
        }
        throw new ServiceException("微信退款失败: " + status + " " + data.path("user_received_account").asText(""));
    }

    // ==================== 回调 ====================

    /**
     * 验签、解密并转换为统一的回调 DTO。
     *
     * @param headers     HTTP 头（大小写不敏感读取由调用方保证）
     * @param body        原始请求体
     * @param tolerance   允许的时间偏差（秒）
     * @return 回调 DTO；无需处理的事件返回 null
     */
    public AiPayCallbackDTO parseCallback(Map<String, String> headers, String body, long tolerance) {
        String timestamp = header(headers, "Wechatpay-Timestamp");
        String nonce = header(headers, "Wechatpay-Nonce");
        String signature = header(headers, "Wechatpay-Signature");
        String serial = header(headers, "Wechatpay-Serial");

        JsonNode callback = client().verifyCallback(timestamp, nonce, signature, serial, body, tolerance);
        String eventType = callback.path("event_type").asText("");
        JsonNode resource = client().decryptResource(callback);

        String mchid = resource.path("mchid").asText("");
        if (StringUtils.hasText(mchid) && !mchid.equals(config.getMerchantId())) {
            throw new ServiceException("微信支付回调商户号不匹配: " + mchid);
        }

        AiPayCallbackDTO dto = new AiPayCallbackDTO();
        dto.setOrderNo(resource.path("out_trade_no").asText(""));
        dto.setChannelCode(channelCode);
        dto.setTimestamp(timestamp == null ? "0" : timestamp);
        dto.setSign("WECHAT-VERIFIED");

        if (eventType.startsWith("TRANSACTION.")) {
            if (!"TRANSACTION.SUCCESS".equals(eventType)) {
                log.info("忽略微信支付事件 eventType={} orderNo={}", eventType, dto.getOrderNo());
                return null;
            }
            dto.setPayStatus("SUCCESS");
            dto.setTradeNo(resource.path("transaction_id").asText(""));
            dto.setPayAmount(fromFen(resource.path("amount").path("total").asLong()));
            return dto;
        }
        if (eventType.startsWith("REFUND.")) {
            if ("REFUND.ABNORMAL".equals(eventType) || "REFUND.CLOSED".equals(eventType)) {
                // 钱没退出去：交给上层把退款流水置失败，订单继续保持已支付
                dto.setPayStatus("REFUND_FAILED");
                dto.setTradeNo(resource.path("refund_id").asText(""));
                dto.setPayAmount(fromFen(resource.path("amount").path("refund").asLong()));
                return dto;
            }
            if (!"REFUND.SUCCESS".equals(eventType)) {
                log.info("忽略微信退款事件 eventType={} orderNo={}", eventType, dto.getOrderNo());
                return null;
            }
            dto.setPayStatus("REFUND");
            dto.setTradeNo(resource.path("refund_id").asText(""));
            dto.setPayAmount(fromFen(resource.path("amount").path("refund").asLong()));
            return dto;
        }
        log.info("忽略未知微信回调事件 eventType={}", eventType);
        return null;
    }

    private static String header(Map<String, String> headers, String name) {
        if (headers == null) {
            return null;
        }
        String direct = headers.get(name);
        if (direct != null) {
            return direct;
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (name.equalsIgnoreCase(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    // ==================== 工具 ====================

    private WechatPayClient client() {
        if (injectedClient != null) {
            return injectedClient;
        }
        WechatPayClient local = lazyClient;
        if (local == null) {
            synchronized (this) {
                local = lazyClient;
                if (local == null) {
                    local = new WechatPayClient(config, objectMapper);
                    lazyClient = local;
                }
            }
        }
        return local;
    }

    /**
     * 支付结果回调地址（供通知/文档展示）。
     *
     * @return 回调地址
     */
    public String getNotifyUrl() {
        return notifyUrl;
    }

    private static int toFen(BigDecimal yuan) {
        BigDecimal value = yuan == null ? BigDecimal.ZERO : yuan;
        return value.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValue();
    }

    private static BigDecimal fromFen(long fen) {
        return BigDecimal.valueOf(fen).movePointLeft(2).setScale(2, RoundingMode.UNNECESSARY);
    }

    private static String nonce() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
