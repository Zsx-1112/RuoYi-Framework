package com.ruoyi.aiedu.mapper;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.AiReconDiff;
import com.ruoyi.aiedu.domain.AiRefundRecord;
import com.ruoyi.aiedu.domain.vo.AiChannelReportVO;
import com.ruoyi.aiedu.domain.vo.AiDailyReportVO;
import com.ruoyi.aiedu.domain.vo.AiLessonLedgerVO;

/**
 * 运营报表与对账查询。
 *
 * @author ruoyi
 */
public interface AiReportMapper {

    /** 按日统计订单创建量 */
    List<AiDailyReportVO> selectDailyCreated(@Param("start") Date start, @Param("end") Date end);

    /** 按日统计支付成功量（含后续退款的订单） */
    List<AiDailyReportVO> selectDailyPaid(@Param("start") Date start, @Param("end") Date end);

    /** 按日统计退款成功量 */
    List<AiDailyReportVO> selectDailyRefund(@Param("start") Date start, @Param("end") Date end);

    /** 按渠道统计支付成功量 */
    List<AiChannelReportVO> selectChannelPaid(@Param("start") Date start, @Param("end") Date end);

    /** 按渠道统计退款成功量 */
    List<AiChannelReportVO> selectChannelRefund(@Param("start") Date start, @Param("end") Date end);

    /** 班级课时台账 */
    List<AiLessonLedgerVO> selectLessonLedger();

    /** 区间内支付成功（含已退款）的订单，用于逐笔对账 */
    List<AiOrder> selectPaidOrders(@Param("start") Date start, @Param("end") Date end);

    /** 区间内成功的支付流水 */
    List<AiPaymentRecord> selectSuccessPayments(@Param("start") Date start, @Param("end") Date end);

    /** 区间内成功的退款流水 */
    List<AiRefundRecord> selectSuccessRefunds(@Param("start") Date start, @Param("end") Date end);

    /** 按订单号批量查询订单，用于判断跨日退款/支付的归属 */
    List<AiOrder> selectOrdersByOrderNos(@Param("orderNos") List<String> orderNos);

    /** 按订单号批量查询成功退款流水，用于订单导出时带出退款金额 */
    List<AiRefundRecord> selectRefundsByOrderNos(@Param("orderNos") List<String> orderNos);

    /** 对账前清空该日期的旧差异，保证重复执行幂等 */
    int deleteReconDiffByDate(@Param("bizDate") LocalDate bizDate);

    int insertReconDiff(AiReconDiff diff);

    List<AiReconDiff> selectReconDiffs(@Param("bizDate") LocalDate bizDate, @Param("status") String status);

    int ignoreReconDiff(@Param("diffId") Long diffId, @Param("updateBy") String updateBy,
                        @Param("updateTime") Date updateTime);
}
