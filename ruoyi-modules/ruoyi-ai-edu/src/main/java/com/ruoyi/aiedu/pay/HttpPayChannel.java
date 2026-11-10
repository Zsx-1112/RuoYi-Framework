package com.ruoyi.aiedu.pay;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.vo.AiPayOrderVO;
import com.ruoyi.aiedu.util.AiPaySignUtils;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 通用 HTTP 支付渠道适配器。
 *
 * <p>对接约定（渠道方按此实现即可复用，无需改动本项目代码）：</p>
 * <pre>
 * 请求头：Content-Type: application/json
 * 请求体：{channelCode, orderNo, amount, merchantId, timestamp, sign, ...}
 *         sign = HMAC-SHA256(按字典序拼接的参数 + "key=" + 渠道密钥)
 * 响应体：{"code":"0","message":"ok","payUrl":"...","payMode":"REDIRECT",
 *          "tradeNo":"...","extra":{...}}   // 失败时 code != "0"
 * </pre>
 *
 * @author ruoyi
 */
public class HttpPayChannel implements IAiPayChannel {

    private static final Logger log = LoggerFactory.getLogger(HttpPayChannel.class);
    private static final String SUCCESS_CODE = "0";
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    private final String channelCode;
    private final AiPayProperties.Channel config;
    private final AiPayProperties payProperties;
    private final ObjectMapper objectMapper;

    public HttpPayChannel(String channelCode, AiPayProperties.Channel config,
                          AiPayProperties payProperties, ObjectMapper objectMapper) {
        this.channelCode = channelCode;
        this.config = config;
        this.payProperties = payProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getChannelCode() {
        return channelCode;
    }

    @Override
    public String getChannelName() {
        return StringUtils.hasText(config.getName()) ? config.getName() : channelCode;
    }

    @Override
    public boolean isEnabled() {
        return config.isEnabled()
                && StringUtils.hasText(config.getCreateUrl())
                && StringUtils.hasText(payProperties.secretOf(channelCode));
    }

    @Override
    public String getPayMode() {
        return StringUtils.hasText(config.getPayMode()) ? config.getPayMode() : "REDIRECT";
    }

    @Override
    public AiPayOrderVO createOrder(AiOrder order, String clientIp, java.util.Date expireTime) {
        Map<String, String> signed = signParams(order.getOrderNo(),
                order.getAmount() == null ? "0.00" : order.getAmount().toPlainString());
        Map<String, Object> body = new LinkedHashMap<>(signed);
        body.put("subject", order.getPlanName());
        body.put("clientIp", clientIp == null ? "" : clientIp);
        body.put("notifyUrl", payProperties.getNotifyUrl() == null ? "" : payProperties.getNotifyUrl());
        body.put("expireTime", expireTime == null ? "" : String.valueOf(expireTime.getTime()));

        JsonNode data = post(config.getCreateUrl(), body, "下单");

        AiPayOrderVO vo = new AiPayOrderVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setPlanName(order.getPlanName());
        vo.setAmount(order.getAmount());
        vo.setChannelCode(channelCode);
        vo.setChannelName(getChannelName());
        vo.setPayMode(text(data, "payMode", getPayMode()));
        vo.setPayUrl(text(data, "payUrl", ""));
        vo.setExpireTime(expireTime);
        JsonNode extra = data.path("extra");
        if (extra.isObject()) {
            Map<String, String> extraMap = new LinkedHashMap<>();
            Iterator<Map.Entry<String, JsonNode>> fields = extra.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                extraMap.put(entry.getKey(), entry.getValue().asText(""));
            }
            vo.setExtra(extraMap);
        }
        return vo;
    }

    @Override
    public void closeOrder(AiOrder order) {
        if (!StringUtils.hasText(config.getCloseUrl())) {
            return;
        }
        Map<String, Object> body = new LinkedHashMap<>(signParams(order.getOrderNo(),
                order.getAmount() == null ? "0.00" : order.getAmount().toPlainString()));
        post(config.getCloseUrl(), body, "关单");
    }

    @Override
    public String refund(AiOrder order, String refundNo, BigDecimal refundAmount, String reason) {
        if (!StringUtils.hasText(config.getRefundUrl())) {
            throw new ServiceException("支付渠道 " + getChannelName() + " 未配置退款地址，无法自动退款");
        }
        Map<String, Object> body = new LinkedHashMap<>(signParams(order.getOrderNo(),
                refundAmount == null ? "0.00" : refundAmount.toPlainString()));
        body.put("refundNo", refundNo);
        body.put("tradeNo", order.getChannelTradeNo() == null ? "" : order.getChannelTradeNo());
        body.put("reason", reason == null ? "" : reason);

        JsonNode data = post(config.getRefundUrl(), body, "退款");
        String channelRefundNo = text(data, "refundNo", "");
        return StringUtils.hasText(channelRefundNo) ? channelRefundNo : refundNo;
    }

    /**
     * 构建参与签名的公共参数（含 sign）。
     */
    private Map<String, String> signParams(String orderNo, String amount) {
        String secret = payProperties.secretOf(channelCode);
        if (!StringUtils.hasText(secret)) {
            throw new ServiceException("支付渠道密钥未配置: " + channelCode);
        }
        Map<String, String> params = new LinkedHashMap<>();
        params.put("channelCode", channelCode);
        params.put("orderNo", orderNo);
        params.put("amount", amount);
        params.put("merchantId", config.getMerchantId() == null ? "" : config.getMerchantId());
        params.put("timestamp", String.valueOf(Instant.now().getEpochSecond()));
        String sign = AiPaySignUtils.sign(params, secret);
        Map<String, String> result = new LinkedHashMap<>(params);
        result.put("sign", sign);
        return result;
    }

    /**
     * 发送 JSON 请求并校验渠道返回码。
     */
    private JsonNode post(String url, Map<String, Object> body, String action) {
        String payload;
        try {
            payload = objectMapper.writeValueAsString(body);
        } catch (Exception ex) {
            throw new ServiceException("支付渠道" + action + "参数序列化失败");
        }
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response;
        try {
            response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new ServiceException("支付渠道" + action + "请求失败: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ServiceException("支付渠道" + action + "请求被中断");
        }
        if (response.statusCode() != 200) {
            throw new ServiceException("支付渠道" + action + "响应异常: HTTP " + response.statusCode());
        }
        JsonNode node;
        try {
            node = objectMapper.readTree(response.body());
        } catch (Exception ex) {
            throw new ServiceException("支付渠道" + action + "返回内容无法解析");
        }
        if (node == null || !node.isObject()) {
            throw new ServiceException("支付渠道" + action + "返回内容为空");
        }
        String code = node.path("code").asText("");
        if (!SUCCESS_CODE.equals(code) && !"200".equals(code)) {
            String message = node.path("message").asText("渠道返回失败");
            log.warn("支付渠道{}失败 channel={} code={} message={}", action, channelCode, code, message);
            throw new ServiceException("支付渠道" + action + "失败: " + message);
        }
        return node;
    }

    private String text(JsonNode node, String field, String defaultValue) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return defaultValue;
        }
        String text = value.asText("");
        return StringUtils.hasText(text) ? text : defaultValue;
    }
}
