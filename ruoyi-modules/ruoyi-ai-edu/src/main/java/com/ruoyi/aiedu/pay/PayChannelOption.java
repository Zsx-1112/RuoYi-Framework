package com.ruoyi.aiedu.pay;

/**
 * 可用支付渠道选项（供前端渲染支付方式选择）。
 *
 * @param channelCode 渠道编码
 * @param channelName 渠道名称
 * @param payMode     支付方式：MOCK / REDIRECT / QRCODE / PREPAY
 * @author ruoyi
 */
public record PayChannelOption(String channelCode, String channelName, String payMode) {
}
