package com.ruoyi.aiedu.pay;

import java.util.Date;

/**
 * 下单上下文：把「在哪儿、以什么方式、谁在付」传给渠道适配器。
 *
 * <p>不同渠道需要的上下文不同（微信 JSAPI 必须带 payer 的 openid，
 * 扫码支付则不需要），因此统一用上下文对象传递，避免接口签名随渠道不断膨胀。</p>
 *
 * @param clientIp   下单客户端 IP
 * @param payMode    期望的支付方式：JSAPI / NATIVE / REDIRECT，空则由渠道决定
 * @param openId     微信 JSAPI 支付时付款人的 openid
 * @param expireTime 订单过期时间
 * @author ruoyi
 */
public record AiPayContext(String clientIp, String payMode, String openId, Date expireTime) {

    /**
     * 只带客户端 IP 与过期时间的上下文（扫码/跳转类渠道使用）。
     *
     * @param clientIp   客户端 IP
     * @param expireTime 过期时间
     * @return 下单上下文
     */
    public static AiPayContext of(String clientIp, Date expireTime) {
        return new AiPayContext(clientIp, null, null, expireTime);
    }
}
