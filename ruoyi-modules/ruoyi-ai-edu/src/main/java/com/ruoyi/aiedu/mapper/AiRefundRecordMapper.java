package com.ruoyi.aiedu.mapper;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiRefundRecord;

/**
 * 会员订单退款流水 Mapper。
 *
 * @author ruoyi
 */
public interface AiRefundRecordMapper {

    /**
     * 插入退款流水。
     *
     * @param record 退款流水
     * @return 影响行数
     */
    int insertRefundRecord(AiRefundRecord record);

    /**
     * 按订单号查询退款流水（一个订单最多一笔全额退款）。
     *
     * @param orderNo 订单号
     * @return 退款流水，不存在时为 null
     */
    AiRefundRecord selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 更新退款状态与渠道退款单号。
     *
     * @param refundId        退款ID
     * @param refundStatus    退款状态
     * @param channelRefundNo 渠道退款单号
     * @param updateBy        操作人
     * @param updateTime      操作时间
     * @return 影响行数
     */
    int updateRefundStatus(@Param("refundId") Long refundId, @Param("refundStatus") String refundStatus,
                           @Param("channelRefundNo") String channelRefundNo,
                           @Param("updateBy") String updateBy, @Param("updateTime") java.util.Date updateTime);
}
