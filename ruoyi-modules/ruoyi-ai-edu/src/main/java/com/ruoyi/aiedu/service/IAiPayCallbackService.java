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
}
