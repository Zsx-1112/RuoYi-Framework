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

    int updatePaySuccessWithChannel(@Param("orderId") Long orderId, @Param("payChannel") String payChannel,
                                    @Param("channelTradeNo") String channelTradeNo, @Param("paidTime") Date paidTime,
                                    @Param("effectiveStartTime") Date effectiveStartTime,
                                    @Param("effectiveEndTime") Date effectiveEndTime,
                                    @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    List<AiOrder> selectAllOrders(AiOrder order);

    int updateOrderRefund(@Param("orderId") Long orderId, @Param("updateBy") String updateBy,
                          @Param("updateTime") Date updateTime);

    /**
     * 关闭未支付订单（用户取消或超时关单）。
     *
     * @param orderId     订单ID
     * @param orderStatus 目标订单状态（CANCELLED / CLOSED）
     * @param updateBy    操作人
     * @param updateTime  操作时间
     * @return 影响行数，0 表示订单已支付或已被并发关闭
     */
    int closeUnpaidOrder(@Param("orderId") Long orderId, @Param("orderStatus") String orderStatus,
                         @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);

    /**
     * 查询创建时间早于截止时间、仍处于待支付状态的订单。
     *
     * @param deadline 创建时间上限
     * @param limit    单批最大条数
     * @return 待关闭订单列表
     */
    List<AiOrder> selectExpiredUnpaidOrders(@Param("deadline") Date deadline, @Param("limit") int limit);

    /**
     * 查询需要主动查单兜底的订单（待支付、有渠道、创建时间落在窗口内）。
     *
     * @param from  创建时间下界
     * @param to    创建时间上界
     * @param limit 最大条数
     * @return 待查单订单
     */
    List<AiOrder> selectSyncableOrders(@Param("from") Date from, @Param("to") Date to,
                                       @Param("limit") int limit);

    /**
     * 记录用户选择的支付渠道（仅未支付订单可改）。
     *
     * @param orderId    订单ID
     * @param payChannel 渠道编码
     * @param updateBy   操作人
     * @param updateTime 操作时间
     * @return 影响行数
     */
    int updatePayChannel(@Param("orderId") Long orderId, @Param("payChannel") String payChannel,
                         @Param("updateBy") String updateBy, @Param("updateTime") Date updateTime);
}
