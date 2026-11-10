package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import com.ruoyi.aiedu.domain.AiExportFile;
import com.ruoyi.aiedu.domain.vo.AiEssayDetailVO;
import com.ruoyi.aiedu.domain.vo.AiEssayProblemVO;
import com.ruoyi.aiedu.domain.vo.AiEssayResultVO;
import com.ruoyi.aiedu.domain.vo.AiLessonGenerateVO;
import com.ruoyi.aiedu.domain.vo.AiLessonProcessVO;
import com.ruoyi.aiedu.domain.vo.AiQuestionGenerateVO;
import com.ruoyi.aiedu.domain.vo.AiQuestionItemVO;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiEssayService;
import com.ruoyi.aiedu.service.IAiLessonService;
import com.ruoyi.aiedu.service.IAiQuestionService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 服务端导出单元测试。
 *
 * <p>重点验证三件事：导出内容包含关键分节；降级结果在导出中带提示；
 * 题目/作文导出必须通过权益校验，不能只靠前端拦。</p>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiExportServiceImplTest {

    private static final Long USER_ID = 100L;
    private static final Long RECORD_ID = 200L;

    @Mock
    private IAiLessonService lessonService;
    @Mock
    private IAiQuestionService questionService;
    @Mock
    private IAiEssayService essayService;
    @Mock
    private IAiEntitlementService aiEntitlementService;

    private AiExportServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AiExportServiceImpl();
        ReflectionTestUtils.setField(service, "lessonService", lessonService);
        ReflectionTestUtils.setField(service, "questionService", questionService);
        ReflectionTestUtils.setField(service, "essayService", essayService);
        ReflectionTestUtils.setField(service, "aiEntitlementService", aiEntitlementService);
    }

    @Test
    @DisplayName("教案导出包含四个分节，降级结果带提示")
    void lessonExportContainsSectionsAndDegradedNote() {
        AiLessonGenerateVO lesson = new AiLessonGenerateVO();
        lesson.setTitle("数学《分数的意义》");
        lesson.setGrade("三年级");
        lesson.setSubject("数学");
        lesson.setDuration(40);
        lesson.setStyle("启发互动");
        lesson.setLessonTitle("分数的意义");
        lesson.setDegraded(true);
        lesson.setDegradedReason("AI服务当前不可用，本次内容由内置模板生成");
        lesson.setObjectives(Arrays.asList("目标一", "目标二"));
        lesson.setKeyPoints(Collections.singletonList("重点"));
        AiLessonProcessVO step = new AiLessonProcessVO();
        step.setStage("导入");
        step.setMinutes(5);
        step.setDetail("引入");
        lesson.setProcess(Collections.singletonList(step));
        lesson.setHomework(Collections.singletonList("作业一"));
        when(lessonService.detail(USER_ID, RECORD_ID)).thenReturn(lesson);

        AiExportFile file = service.exportLesson(USER_ID, RECORD_ID, "txt");

        String content = new String(file.getContent(), StandardCharsets.UTF_8);
        assertThat(file.getFileName()).isEqualTo("分数的意义.txt");
        assertThat(file.getContentType()).startsWith("text/plain");
        assertThat(content).contains("一、教学目标", "二、重点难点", "三、课堂流程", "四、课后任务");
        assertThat(content).contains("【提示】AI服务当前不可用");
    }

    @Test
    @DisplayName("doc 格式输出带 UTF-8 声明的 HTML，并转义正文")
    void docFormatProducesHtml() {
        AiLessonGenerateVO lesson = new AiLessonGenerateVO();
        lesson.setTitle("数学《分数的意义》");
        lesson.setLessonTitle("分数的意义");
        lesson.setObjectives(Collections.singletonList("<script>alert(1)</script>"));
        when(lessonService.detail(USER_ID, RECORD_ID)).thenReturn(lesson);

        AiExportFile file = service.exportLesson(USER_ID, RECORD_ID, "doc");

        String content = new String(file.getContent(), StandardCharsets.UTF_8);
        assertThat(file.getFileName()).isEqualTo("分数的意义.doc");
        assertThat(file.getContentType()).startsWith("application/msword");
        assertThat(content).contains("<meta charset=\"utf-8\">");
        assertThat(content).doesNotContain("<script>alert(1)</script>");
        assertThat(content).contains("&lt;script&gt;");
    }

    @Test
    @DisplayName("题目导出必须通过权益校验")
    void questionExportRequiresRight() {
        when(questionService.detail(USER_ID, RECORD_ID)).thenReturn(question());
        doThrow(new ServiceException("当前套餐暂不支持该导出能力，请升级后重试"))
                .when(aiEntitlementService).checkExportRight(USER_ID, "EXPORT_QUESTION");

        assertThatThrownBy(() -> service.exportQuestion(USER_ID, RECORD_ID, "teacher", "txt"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("暂不支持该导出能力");
    }

    @Test
    @DisplayName("学生版题单不含答案与解析")
    void studentTemplateHidesAnswer() {
        when(questionService.detail(USER_ID, RECORD_ID)).thenReturn(question());

        String content = new String(
                service.exportQuestion(USER_ID, RECORD_ID, "student", "txt").getContent(), StandardCharsets.UTF_8);

        assertThat(content).contains("下列哪项是分数");
        assertThat(content).doesNotContain("答案：", "解析：");
        verify(aiEntitlementService).checkExportRight(eq(USER_ID), eq("EXPORT_QUESTION"));
    }

    @Test
    @DisplayName("家长版作文报告只给出成长建议，不含分项得分明细")
    void parentEssayReportHidesDetail() {
        AiEssayResultVO essay = new AiEssayResultVO();
        essay.setName("小明");
        essay.setGrade("三年级");
        essay.setTotal(76);
        AiEssayDetailVO detail = new AiEssayDetailVO();
        detail.setContent(32);
        detail.setLanguage(28);
        detail.setStructure(16);
        essay.setDetail(detail);
        AiEssayProblemVO problem = new AiEssayProblemVO();
        problem.setPos("第二段");
        problem.setType("用词重复");
        problem.setIssue("“开心”出现三次");
        problem.setFix("可替换为“兴奋”");
        essay.setProblems(Collections.singletonList(problem));
        essay.setHighlights("动作描写有画面感");
        essay.setSuggestion("减少重复用词");
        when(essayService.detail(USER_ID, RECORD_ID)).thenReturn(essay);

        String content = new String(
                service.exportEssay(USER_ID, RECORD_ID, "parent", "txt").getContent(), StandardCharsets.UTF_8);

        assertThat(content).contains("成长建议", "老师建议", "可替换为“兴奋”");
        assertThat(content).doesNotContain("内容与主题：");
        verify(aiEntitlementService).checkExportRight(eq(USER_ID), eq("EXPORT_ESSAY"));
    }

    private AiQuestionGenerateVO question() {
        AiQuestionItemVO item = new AiQuestionItemVO();
        item.setType("选择题");
        item.setContent("下列哪项是分数？");
        item.setOptions(Arrays.asList("A. 一半", "B. 一个", "C. 两个", "D. 三个"));
        item.setAnswer("A");
        item.setAnalysis("一半表示整体的一部分。");
        AiQuestionGenerateVO vo = new AiQuestionGenerateVO();
        vo.setGrade("三年级");
        vo.setSubject("数学");
        vo.setTitle("分数练习");
        vo.setQuestions(Collections.singletonList(item));
        return vo;
    }
}
