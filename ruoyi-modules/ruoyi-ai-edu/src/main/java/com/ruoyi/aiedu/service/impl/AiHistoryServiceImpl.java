package com.ruoyi.aiedu.service.impl;

import static com.ruoyi.aiedu.constant.AiBizType.ESSAY;
import static com.ruoyi.aiedu.constant.AiBizType.LESSON;
import static com.ruoyi.aiedu.constant.AiBizType.QUESTION;

import com.ruoyi.aiedu.domain.AiEssayRecord;
import com.ruoyi.aiedu.domain.AiLessonRecord;
import com.ruoyi.aiedu.domain.AiQuestionRecord;
import com.ruoyi.aiedu.domain.dto.AiHistoryQueryDTO;
import com.ruoyi.aiedu.domain.dto.AiHistoryRowDTO;
import com.ruoyi.aiedu.domain.vo.AiHistoryItemVO;
import com.ruoyi.aiedu.domain.vo.AiHistoryPageVO;
import com.ruoyi.aiedu.mapper.AiEssayRecordMapper;
import com.ruoyi.aiedu.mapper.AiHistoryMapper;
import com.ruoyi.aiedu.mapper.AiLessonRecordMapper;
import com.ruoyi.aiedu.mapper.AiQuestionRecordMapper;
import com.ruoyi.aiedu.service.IAiHistoryService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * AI历史记录聚合服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiHistoryServiceImpl implements IAiHistoryService {

    private static final int DEFAULT_LIMIT = 8;

    @Resource
    private AiLessonRecordMapper aiLessonRecordMapper;

    @Resource
    private AiQuestionRecordMapper aiQuestionRecordMapper;

    @Resource
    private AiEssayRecordMapper aiEssayRecordMapper;

    @Resource
    private AiHistoryMapper aiHistoryMapper;

    /**
     * 分页查询历史记录（支持按 bizType 过滤：lesson/question/essay，不传则混合）。
     *
     * @param queryDTO 查询条件（分页参数 + 业务类型）
     * @param userId   用户ID
     * @return 分页结果
     */
    @Override
    public AiHistoryPageVO queryHistory(AiHistoryQueryDTO queryDTO, Long userId) {
        int pageNum = Math.max(1, queryDTO == null || queryDTO.getPageNum() == null ? 1 : queryDTO.getPageNum());
        int pageSize = Math.max(1, queryDTO == null || queryDTO.getPageSize() == null ? 10 : queryDTO.getPageSize());
        String bizType = queryDTO == null ? null : queryDTO.getBizType();

        if (LESSON.equalsIgnoreCase(bizType)) {
            return buildLessonPage(userId, pageNum, pageSize);
        }
        if (QUESTION.equalsIgnoreCase(bizType)) {
            return buildQuestionPage(userId, pageNum, pageSize);
        }
        if (ESSAY.equalsIgnoreCase(bizType)) {
            return buildEssayPage(userId, pageNum, pageSize);
        }
        return buildMixedPage(userId, pageNum, pageSize);
    }

    /**
     * 查询用户最近的历史记录列表（按时间降序混合排序）。
     * 单条 union all SQL 完成混合取最新N条。
     *
     * @param userId 用户ID
     * @param limit  返回条数上限
     * @return 历史记录视图对象列表
     */
    @Override
    public List<AiHistoryItemVO> queryRecentList(Long userId, Integer limit) {
        int finalLimit = Math.max(1, limit == null ? DEFAULT_LIMIT : limit);
        List<AiHistoryItemVO> merged = new ArrayList<>();
        for (AiHistoryRowDTO row : aiHistoryMapper.selectRecentMixed(userId, finalLimit)) {
            AiHistoryItemVO item = toMixedItem(row);
            if (item != null) {
                merged.add(item);
            }
        }
        if (merged.size() > finalLimit) {
            return new ArrayList<>(merged.subList(0, finalLimit));
        }
        return merged;
    }

    /**
     * 构建备课类型的分页历史记录。
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    private AiHistoryPageVO buildLessonPage(Long userId, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<AiLessonRecord> records = aiLessonRecordMapper.selectHistoryPageByUserId(userId, offset, pageSize);
        List<AiHistoryItemVO> rows = records.stream().map(this::toLessonItem).toList();
        AiHistoryPageVO page = basePage(pageNum, pageSize);
        page.setTotal(aiLessonRecordMapper.countHistoryByUserId(userId));
        page.setRows(rows);
        return page;
    }

    /**
     * 构建出题类型的分页历史记录。
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    private AiHistoryPageVO buildQuestionPage(Long userId, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<AiQuestionRecord> records = aiQuestionRecordMapper.selectHistoryPageByUserId(userId, offset, pageSize);
        List<AiHistoryItemVO> rows = records.stream().map(this::toQuestionItem).toList();
        AiHistoryPageVO page = basePage(pageNum, pageSize);
        page.setTotal(aiQuestionRecordMapper.countHistoryByUserId(userId));
        page.setRows(rows);
        return page;
    }

    /**
     * 构建作文批改类型的分页历史记录。
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    private AiHistoryPageVO buildEssayPage(Long userId, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<AiEssayRecord> records = aiEssayRecordMapper.selectHistoryPageByUserId(userId, offset, pageSize);
        List<AiHistoryItemVO> rows = records.stream().map(this::toEssayItem).toList();
        AiHistoryPageVO page = basePage(pageNum, pageSize);
        page.setTotal(aiEssayRecordMapper.countHistoryByUserId(userId));
        page.setRows(rows);
        return page;
    }

    /**
     * 构建混合类型（所有类型混排）的分页历史记录。
     * 单条 union all SQL 完成排序与分页，total 由单条计数 SQL 提供。
     */
    private AiHistoryPageVO buildMixedPage(Long userId, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<AiHistoryItemVO> rows = aiHistoryMapper.selectMixedPage(userId, offset, pageSize)
                .stream().map(this::toMixedItem).toList();
        AiHistoryPageVO page = basePage(pageNum, pageSize);
        Long total = aiHistoryMapper.countMixed(userId);
        page.setTotal(total == null ? 0L : total);
        page.setRows(new ArrayList<>(rows));
        return page;
    }

    /**
     * union all 投影行转历史记录视图对象（复用各类型既有渲染逻辑）。
     */
    private AiHistoryItemVO toMixedItem(AiHistoryRowDTO row) {
        if (row == null) {
            return null;
        }
        if (QUESTION.equals(row.getBizType())) {
            AiQuestionRecord record = new AiQuestionRecord();
            record.setRecordId(row.getRecordId());
            record.setGrade(row.getGrade());
            record.setSubject(row.getSubject());
            record.setTitle(row.getMainTitle());
            record.setQuestionCount(row.getMetricValue());
            record.setCreateTime(row.getCreateTime());
            return toQuestionItem(record);
        }
        if (ESSAY.equals(row.getBizType())) {
            AiEssayRecord record = new AiEssayRecord();
            record.setRecordId(row.getRecordId());
            record.setGrade(row.getGrade());
            record.setEssayType(row.getMainTitle());
            record.setStudentName(row.getSubText());
            record.setTotalScore(row.getMetricValue());
            record.setCreateTime(row.getCreateTime());
            return toEssayItem(record);
        }
        AiLessonRecord record = new AiLessonRecord();
        record.setRecordId(row.getRecordId());
        record.setGrade(row.getGrade());
        record.setSubject(row.getSubject());
        record.setLessonTitle(row.getMainTitle());
        record.setDuration(row.getMetricValue());
        record.setStyle(row.getSubText());
        record.setCreateTime(row.getCreateTime());
        return toLessonItem(record);
    }

    /**
     * 构建基础分页对象。
     */
    private AiHistoryPageVO basePage(int pageNum, int pageSize) {
        AiHistoryPageVO page = new AiHistoryPageVO();
        page.setPageNum(pageNum);
        page.setPageSize(pageSize);
        return page;
    }

    /**
     * 备课记录转历史记录视图对象。
     */
    private AiHistoryItemVO toLessonItem(AiLessonRecord record) {
        AiHistoryItemVO item = new AiHistoryItemVO();
        item.setBizType(LESSON);
        item.setRecordId(record.getRecordId());
        item.setTitle(String.format("%s%s《%s》教案", safeText(record.getGrade(), "-"), safeText(record.getSubject(), ""), safeText(record.getLessonTitle(), "未命名课题")));
        item.setSubtitle("AI备课");
        item.setSummary(String.format("%s分钟 · %s", record.getDuration() == null ? 0 : record.getDuration(), safeText(record.getStyle(), "常规风格")));
        item.setMetricText((record.getDuration() == null ? 0 : record.getDuration()) + "分钟课时");
        item.setIcon("◈");
        item.setColor("#0f766e");
        item.setPath("/ai-edu/lesson?recordId=" + record.getRecordId() + "&from=history");
        item.setCreateTime(record.getCreateTime());
        item.setTimeText(formatRecentTime(record.getCreateTime()));
        return item;
    }

    /**
     * 出题记录转历史记录视图对象。
     */
    private AiHistoryItemVO toQuestionItem(AiQuestionRecord record) {
        AiHistoryItemVO item = new AiHistoryItemVO();
        item.setBizType(QUESTION);
        item.setRecordId(record.getRecordId());
        item.setTitle(String.format("%s%s《%s》", safeText(record.getGrade(), "-"), safeText(record.getSubject(), ""), safeText(record.getTitle(), "阅读材料")));
        item.setSubtitle("AI出题");
        item.setSummary(String.format("共%s题", record.getQuestionCount() == null ? 0 : record.getQuestionCount()));
        item.setMetricText((record.getQuestionCount() == null ? 0 : record.getQuestionCount()) + "题");
        item.setIcon("✦");
        item.setColor("#2563eb");
        item.setPath("/ai-edu/question/result?recordId=" + record.getRecordId() + "&from=history");
        item.setCreateTime(record.getCreateTime());
        item.setTimeText(formatRecentTime(record.getCreateTime()));
        return item;
    }

    /**
     * 作文批改记录转历史记录视图对象。
     */
    private AiHistoryItemVO toEssayItem(AiEssayRecord record) {
        AiHistoryItemVO item = new AiHistoryItemVO();
        item.setBizType(ESSAY);
        item.setRecordId(record.getRecordId());
        item.setTitle(String.format("%s%s批改", safeText(record.getGrade(), "-"), safeText(record.getEssayType(), "作文")));
        item.setSubtitle(safeText(record.getStudentName(), "AI作文批改"));
        item.setSummary(String.format("综合评分 %s 分", record.getTotalScore() == null ? 0 : record.getTotalScore()));
        item.setMetricText((record.getTotalScore() == null ? 0 : record.getTotalScore()) + "分");
        item.setIcon("✎");
        item.setColor("#ea580c");
        item.setPath("/ai-edu/essay/result?recordId=" + record.getRecordId() + "&from=history");
        item.setCreateTime(record.getCreateTime());
        item.setTimeText(formatRecentTime(record.getCreateTime()));
        return item;
    }

    /**
     * 格式化相对时间显示。
     */
    private String formatRecentTime(Date date) {
        if (date == null) {
            return "-";
        }
        long diff = System.currentTimeMillis() - date.getTime();
        long hourMillis = 60L * 60L * 1000L;
        if (diff < hourMillis) {
            return "刚刚";
        }
        long dayMillis = 24L * hourMillis;
        if (diff < dayMillis) {
            return "今天";
        }
        return String.format("%1$tm-%1$td", date);
    }

    /**
     * 安全获取非空文本。
     */
    private String safeText(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
