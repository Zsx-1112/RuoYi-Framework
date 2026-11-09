package com.ruoyi.aiedu.mapper;

import java.util.List;
import java.util.Date;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiOrder;

/**
 * AI 会员订单 Mapper。
 *
 * @author ruoyi
 */
public interface AiOrderMapper {
    AiOrder selectLatestActivePaidOrderByUserId(@Param("userId") Long userId, @Param("now") Date now);

    int insertAiOrder(AiOrder order);

    AiOrder selectByOrderNoAndUserId(@Param("orderNo") String orderNo, @Param("userId") Long userId);

    AiOrder selectByOrderNo(@Param("orderNo") String orderNo);

    List<AiOrder> selectByUserId(@Param("userId") Long userId);

    int updatePaySuccess(@Param("orderId") Long orderId, @Param("paidTime") Date paidTime,
                         @Param("effectiveStartTime") Date effectiveStartTime, @Param("effectiveEndTime") Date effectiveEndTime,
                         @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    int updatePaySuccessWithChannel(@Param("orderId") Long orderId, @Param("payChannel") String payChannel,
                                    @Param("channelTradeNo") String channelTradeNo, @Param("paidTime") Date paidTime,
                                    @Param("effectiveStartTime") Date effectiveStartTime,
                                    @Param("effectiveEndTime") Date effectiveEndTime,
                                    @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    List<AiOrder> selectAllOrders(AiOrder order);

    int updateOrderRefund(@Param("orderId") Long orderId, @Param("updateBy") String updateBy,
                          @Param("updateTime") Date updateTime);
}
