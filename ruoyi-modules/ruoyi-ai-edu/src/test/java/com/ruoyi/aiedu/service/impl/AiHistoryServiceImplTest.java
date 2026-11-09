package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiLessonRecord;
import com.ruoyi.aiedu.domain.dto.AiHistoryQueryDTO;
import com.ruoyi.aiedu.domain.dto.AiHistoryRowDTO;
import com.ruoyi.aiedu.domain.vo.AiHistoryItemVO;
import com.ruoyi.aiedu.domain.vo.AiHistoryPageVO;
import com.ruoyi.aiedu.mapper.AiEssayRecordMapper;
import com.ruoyi.aiedu.mapper.AiHistoryMapper;
import com.ruoyi.aiedu.mapper.AiLessonRecordMapper;
import com.ruoyi.aiedu.mapper.AiQuestionRecordMapper;

/**
 * AiHistoryServiceImpl 混合分页（单SQL union all）测试
 */
@ExtendWith(MockitoExtension.class)
class AiHistoryServiceImplTest {

    private static final Date NOW = new Date(1780000000000L);

    @Mock
    private AiLessonRecordMapper aiLessonRecordMapper;

    @Mock
    private AiQuestionRecordMapper aiQuestionRecordMapper;

    @Mock
    private AiEssayRecordMapper aiEssayRecordMapper;

    @Mock
    private AiHistoryMapper aiHistoryMapper;

    @InjectMocks
    private AiHistoryServiceImpl service;

    @Test
    void testMixedPageUsesSingleSqlAndRendersEachBizType() {
        AiHistoryRowDTO lesson = row("lesson", 11L, "三年级", "数学", "分数的意义", "启发互动", 40);
        AiHistoryRowDTO question = row("question", 5L, "三年级", "语文", "阅读理解", null, 10);
        AiHistoryRowDTO essay = row("essay", 3L, "五年级", null, "记叙文", "张小明", 91);

        when(aiHistoryMapper.selectMixedPage(1L, 10, 10)).thenReturn(List.of(essay, question, lesson));
        when(aiHistoryMapper.countMixed(1L)).thenReturn(56L);

        AiHistoryPageVO page = service.queryHistory(query(2, 10, null), 1L);

        verify(aiHistoryMapper).selectMixedPage(eq(1L), eq(10), eq(10));
        verify(aiHistoryMapper).countMixed(1L);
        verify(aiLessonRecordMapper, never()).selectHistoryPageByUserId(anyLong(), anyInt(), anyInt());
        verify(aiQuestionRecordMapper, never()).selectHistoryPageByUserId(anyLong(), anyInt(), anyInt());
        verify(aiEssayRecordMapper, never()).selectHistoryPageByUserId(anyLong(), anyInt(), anyInt());
        assertThat(page.getTotal()).isEqualTo(56L);
        assertThat(page.getRows()).hasSize(3);

        AiHistoryItemVO lessonItem = page.getRows().get(2);
        assertThat(lessonItem.getBizType()).isEqualTo("lesson");
        assertThat(lessonItem.getTitle()).isEqualTo("三年级数学《分数的意义》教案");
        assertThat(lessonItem.getSubtitle()).isEqualTo("AI备课");
        assertThat(lessonItem.getSummary()).isEqualTo("40分钟 · 启发互动");
        assertThat(lessonItem.getMetricText()).isEqualTo("40分钟课时");
        assertThat(lessonItem.getPath()).isEqualTo("/ai-edu/lesson?recordId=11&from=history");
        assertThat(lessonItem.getCreateTime()).isEqualTo(NOW);

        AiHistoryItemVO questionItem = page.getRows().get(1);
        assertThat(questionItem.getBizType()).isEqualTo("question");
        assertThat(questionItem.getTitle()).isEqualTo("三年级语文《阅读理解》");
        assertThat(questionItem.getSubtitle()).isEqualTo("AI出题");
        assertThat(questionItem.getSummary()).isEqualTo("共10题");
        assertThat(questionItem.getMetricText()).isEqualTo("10题");
        assertThat(questionItem.getPath()).isEqualTo("/ai-edu/question/result?recordId=5&from=history");

        AiHistoryItemVO essayItem = page.getRows().get(0);
        assertThat(essayItem.getBizType()).isEqualTo("essay");
        assertThat(essayItem.getTitle()).isEqualTo("五年级记叙文批改");
        assertThat(essayItem.getSubtitle()).isEqualTo("张小明");
        assertThat(essayItem.getSummary()).isEqualTo("综合评分 91 分");
        assertThat(essayItem.getMetricText()).isEqualTo("91分");
        assertThat(essayItem.getPath()).isEqualTo("/ai-edu/essay/result?recordId=3&from=history");
    }

    @Test
    void testMixedPageFallsBackToZeroWhenTotalIsNull() {
        when(aiHistoryMapper.selectMixedPage(1L, 0, 10)).thenReturn(List.of());
        when(aiHistoryMapper.countMixed(1L)).thenReturn(null);

        AiHistoryPageVO page = service.queryHistory(query(1, 10, null), 1L);

        assertThat(page.getTotal()).isZero();
        assertThat(page.getRows()).isEmpty();
    }

    @Test
    void testSingleBizTypeStillUsesItsOwnMapper() {
        AiLessonRecord record = new AiLessonRecord();
        record.setRecordId(7L);
        record.setGrade("三年级");
        record.setSubject("数学");
        record.setLessonTitle("分数的意义");
        record.setDuration(40);
        record.setStyle("启发互动");
        record.setCreateTime(NOW);

        when(aiLessonRecordMapper.selectHistoryPageByUserId(1L, 0, 10)).thenReturn(List.of(record));
        when(aiLessonRecordMapper.countHistoryByUserId(1L)).thenReturn(1L);

        AiHistoryPageVO page = service.queryHistory(query(1, 10, "lesson"), 1L);

        verify(aiHistoryMapper, never()).selectMixedPage(eq(1L), anyInt(), anyInt());
        verify(aiHistoryMapper, never()).countMixed(1L);
        assertThat(page.getTotal()).isEqualTo(1L);
        assertThat(page.getRows()).hasSize(1);
        assertThat(page.getRows().get(0).getTitle()).isEqualTo("三年级数学《分数的意义》教案");
    }

    @Test
    void testQueryRecentListUsesSingleUnionQuery() {
        AiHistoryRowDTO lesson = row("lesson", 2L, "三年级", "数学", "分数的意义", "启发互动", 40);
        when(aiHistoryMapper.selectRecentMixed(1L, 3)).thenReturn(List.of(lesson));

        List<AiHistoryItemVO> list = service.queryRecentList(1L, 3);

        verify(aiHistoryMapper).selectRecentMixed(1L, 3);
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getBizType()).isEqualTo("lesson");
        assertThat(list.get(0).getTitle()).isEqualTo("三年级数学《分数的意义》教案");
    }

    @Test
    void testQueryRecentListUsesDefaultLimitWhenAbsent() {
        when(aiHistoryMapper.selectRecentMixed(1L, 8)).thenReturn(List.of());

        assertThat(service.queryRecentList(1L, null)).isEmpty();

        verify(aiHistoryMapper).selectRecentMixed(1L, 8);
    }

    private AiHistoryQueryDTO query(int pageNum, int pageSize, String bizType) {
        AiHistoryQueryDTO dto = new AiHistoryQueryDTO();
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        dto.setBizType(bizType);
        return dto;
    }

    private AiHistoryRowDTO row(String bizType, Long recordId, String grade, String subject,
                                String mainTitle, String subText, Integer metricValue) {
        AiHistoryRowDTO dto = new AiHistoryRowDTO();
        dto.setBizType(bizType);
        dto.setRecordId(recordId);
        dto.setGrade(grade);
        dto.setSubject(subject);
        dto.setMainTitle(mainTitle);
        dto.setSubText(subText);
        dto.setMetricValue(metricValue);
        dto.setCreateTime(NOW);
        return dto;
    }
}
