package com.ruoyi.aiedu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiPaymentRecord;

/**
 * AI 支付记录 Mapper。
 *
 * @author ruoyi
 */
public interface AiPaymentRecordMapper {
    int insertAiPaymentRecord(AiPaymentRecord record);

    List<AiPaymentRecord> selectByOrderId(@Param("orderId") Long orderId);
}
