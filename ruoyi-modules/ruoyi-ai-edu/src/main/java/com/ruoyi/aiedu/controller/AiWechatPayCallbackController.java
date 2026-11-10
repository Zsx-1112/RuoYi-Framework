package com.ruoyi.aiedu.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.dto.AiPayCallbackDTO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.pay.AiPayChannelRegistry;
import com.ruoyi.aiedu.pay.wechat.WechatPayChannel;
import com.ruoyi.aiedu.service.IAiPayCallbackService;

/**
 * 微信支付 v3 结果回调。
 *
 * <p>与自定义 HTTP 渠道的回调不同：微信回调不做 IP 白名单，安全性完全依赖
 * RSA 签名校验 + APIv3 密钥解密；验签失败或处理异常必须返回非 2xx，
 * 微信才会按退避策略重试。</p>
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/pay/callback/wechat")
public class AiWechatPayCallbackController {

    private static final Logger log = LoggerFactory.getLogger(AiWechatPayCallbackController.class);
    private static final Map<String, String> ACK = Map.of("code", "SUCCESS", "message", "成功");

    private final AiPayChannelRegistry channelRegistry;
    private final IAiPayCallbackService payCallbackService;
    private final AiPayProperties payProperties;
    private final AiRateLimiter aiRateLimiter;

    public AiWechatPayCallbackController(AiPayChannelRegistry channelRegistry,
                                         IAiPayCallbackService payCallbackService,
                                         AiPayProperties payProperties,
                                         AiRateLimiter aiRateLimiter) {
        this.channelRegistry = channelRegistry;
        this.payCallbackService = payCallbackService;
        this.payProperties = payProperties;
        this.aiRateLimiter = aiRateLimiter;
    }

    /**
     * 微信支付/退款结果通知。
     *
     * @param body    原始请求体（验签必须用原始字节，不能先反序列化）
     * @param headers 请求头
     * @return 微信要求的应答体
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> callback(@RequestBody String body,
                                                       @RequestHeader HttpHeaders headers) {
        try {
            WechatPayChannel channel = channelRegistry.wechatChannel();
            if (channel == null) {
                log.error("微信支付回调到达，但未启用任何微信支付渠道");
                return fail("微信支付渠道未启用");
            }
            aiRateLimiter.enter("ai:pay:callback:wechat");
            AiPayCallbackDTO dto = channel.parseCallback(headers.toSingleValueMap(), body,
                    payProperties.getTimestampTolerance());
            if (dto == null) {
                // 无需处理的事件（如 TRANSACTION.CLOSED）也要应答成功，避免微信反复重试
                return ResponseEntity.ok(ACK);
            }
            payCallbackService.handleVerified(dto);
            log.info("微信支付回调处理成功 orderNo={} payStatus={} tradeNo={}",
                    dto.getOrderNo(), dto.getPayStatus(), dto.getTradeNo());
            return ResponseEntity.ok(ACK);
        } catch (Exception ex) {
            log.error("微信支付回调处理失败: {}", ex.getMessage(), ex);
            return fail(ex.getMessage());
        }
    }

    private ResponseEntity<Map<String, String>> fail(String message) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("code", "FAIL");
        body.put("message", message == null ? "处理失败" : message);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
