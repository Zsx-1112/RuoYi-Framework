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

    /**
     * 用户取消未支付订单。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param orderNo  订单号
     * @return 取消后的订单视图对象
     */
    AiOrderVO cancel(Long userId, String username, String orderNo);

    /**
     * 关闭超时未支付订单（定时任务调用）。
     *
     * @param timeoutMinutes 超时分钟数
     * @return 本次关闭的订单数
     */
    int closeExpiredOrders(long timeoutMinutes);
}
