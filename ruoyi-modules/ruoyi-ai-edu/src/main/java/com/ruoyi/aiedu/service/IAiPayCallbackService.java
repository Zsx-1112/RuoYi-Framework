package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.dto.AiPayCallbackDTO;

/**
 * 支付回调处理服务。
 */
public interface IAiPayCallbackService {
    /**
     * 处理支付回调，包含验签、幂等、权益驱动。
     *
     * @return true 处理成功（包含重复回调）
     */
    boolean handle(AiPayCallbackDTO dto);

    /**
     * 处理已完成渠道验签的回调（微信 v3 走 RSA 验签，不适用 HMAC 规则）。
     *
     * <p>调用方必须先完成渠道级验签，本方法只做幂等与业务状态推进。</p>
     *
     * @param dto 回调参数
     * @return true 处理成功（包含重复回调）
     */
    boolean handleVerified(AiPayCallbackDTO dto);
}
