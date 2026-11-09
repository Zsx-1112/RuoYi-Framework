package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.dto.AiOrderCreateDTO;
import com.ruoyi.aiedu.domain.vo.AiOrderVO;

/**
 * AI 会员订单服务。
 *
 * @author ruoyi
 */
public interface IAiOrderService {
    AiOrderVO create(Long userId, String username, AiOrderCreateDTO dto);

    AiOrderVO detail(Long userId, String orderNo);

    List<AiOrderVO> myList(Long userId);

    AiOrderVO mockPay(Long userId, String username, String orderNo);
}
