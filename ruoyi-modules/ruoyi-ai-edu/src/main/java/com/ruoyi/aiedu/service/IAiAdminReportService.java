package com.ruoyi.aiedu.service;

import java.time.LocalDate;
import java.util.List;

import com.ruoyi.aiedu.domain.AiExportFile;
import com.ruoyi.aiedu.domain.AiReconDiff;
import com.ruoyi.aiedu.domain.vo.AiLessonLedgerVO;
import com.ruoyi.aiedu.domain.vo.AiReportSummaryVO;

/**
 * 运营报表与订单对账。
 *
 * @author ruoyi
 */
public interface IAiAdminReportService {

    /**
     * 区间营收汇总：合计、每日明细、渠道拆分。
     *
     * @param startDate 开始日期（含），为空取近 30 天
     * @param endDate   结束日期（含），为空取今天
     * @return 报表汇总
     */
    AiReportSummaryVO summary(LocalDate startDate, LocalDate endDate);

    /**
     * 班级课时台账。
     *
     * @return 各班累计/已消耗/剩余课时
     */
    List<AiLessonLedgerVO> lessonLedger();

    /**
     * 查询某日对账差异。
     *
     * @param bizDate 对账日期
     * @param status  差异状态（OPEN/IGNORED），为空查全部
     * @return 差异列表
     */
    List<AiReconDiff> listDiffs(LocalDate bizDate, String status);

    /**
     * 对指定日期执行逐笔对账。
     *
     * <p>重复执行会先清空该日旧差异，结果幂等。只发现问题，不自动改单。</p>
     *
     * @param bizDate  对账日期，为空取昨天
     * @param operator 操作人
     * @return 本次发现的差异条数
     */
    int runReconcile(LocalDate bizDate, String operator);

    /**
     * 忽略一条对账差异。
     *
     * @param diffId   差异ID
     * @param operator 操作人
     * @return 影响行数
     */
    int ignoreDiff(Long diffId, String operator);

    /**
     * 导出区间内已支付订单（含已退款订单及其退款金额）。
     *
     * @param startDate 开始日期（含）
     * @param endDate   结束日期（含）
     * @param channel   支付渠道，为空不限
     * @return xlsx 文件
     */
    AiExportFile exportOrders(LocalDate startDate, LocalDate endDate, String channel);

    /**
     * 导出某日对账差异。
     *
     * @param bizDate 对账日期
     * @return xlsx 文件
     */
    AiExportFile exportDiffs(LocalDate bizDate);
}
