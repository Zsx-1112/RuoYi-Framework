package com.ruoyi.aiedu.constant;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * 学段与题型常量单元测试。
 *
 * <p>年级清单需与前端 {@code src/utils/aiedu/grade.js} 的 {@code EDU_STAGES} 保持一致，
 * 本用例同时充当同步校验。
 */
class AiEduStageTest {

    @Test
    void fromGradeResolvesPreschoolGrades() {
        assertThat(AiEduStage.fromGrade("小班")).isEqualTo(AiEduStage.PRE);
        assertThat(AiEduStage.fromGrade("中班")).isEqualTo(AiEduStage.PRE);
        assertThat(AiEduStage.fromGrade("大班")).isEqualTo(AiEduStage.PRE);
        assertThat(AiEduStage.fromGrade("学前班")).isEqualTo(AiEduStage.PRE);
        assertThat(AiEduStage.fromGrade(" 小班 ")).isEqualTo(AiEduStage.PRE);
    }

    @Test
    void fromGradeResolvesK12Grades() {
        assertThat(AiEduStage.fromGrade("一年级")).isEqualTo(AiEduStage.PRIMARY);
        assertThat(AiEduStage.fromGrade("六年级")).isEqualTo(AiEduStage.PRIMARY);
        assertThat(AiEduStage.fromGrade("初三")).isEqualTo(AiEduStage.JUNIOR);
        assertThat(AiEduStage.fromGrade("高一")).isEqualTo(AiEduStage.SENIOR);
        assertThat(AiEduStage.fromGrade("高三")).isEqualTo(AiEduStage.SENIOR);
    }

    @Test
    void fromGradeFallsBackToPrimaryWhenGradeMissingOrUnknown() {
        assertThat(AiEduStage.fromGrade(null)).isEqualTo(AiEduStage.PRIMARY);
        assertThat(AiEduStage.fromGrade("")).isEqualTo(AiEduStage.PRIMARY);
        assertThat(AiEduStage.fromGrade("大四")).isEqualTo(AiEduStage.PRIMARY);
    }

    @Test
    void onlyPreschoolStageIsMarkedAsLowAge() {
        assertThat(AiEduStage.PRE.isPreschool()).isTrue();
        assertThat(AiEduStage.PRIMARY.isPreschool()).isFalse();
        assertThat(AiEduStage.JUNIOR.isPreschool()).isFalse();
        assertThat(AiEduStage.SENIOR.isPreschool()).isFalse();
    }

    @Test
    void gradeListCoversSixteenGradesAndDefaultTypesAreStageAware() {
        assertThat(AiEduStage.PRE.getGrades()).hasSize(4);
        assertThat(AiEduStage.PRIMARY.getGrades()).hasSize(6);
        assertThat(AiEduStage.JUNIOR.getGrades()).hasSize(3);
        assertThat(AiEduStage.SENIOR.getGrades()).hasSize(3);
        assertThat(AiEduStage.PRE.getDefaultQuestionTypes()).containsExactly("看图题", "连线题", "涂色题", "口述题");
        assertThat(AiEduStage.PRIMARY.getDefaultQuestionTypes()).containsExactly("选择题", "判断题", "填空题", "简答题");
    }

    @Test
    void teacherRoleDiffersBetweenPreschoolAndK12() {
        assertThat(AiEduStage.PRE.getTeacherRole()).contains("幼儿园");
        assertThat(AiEduStage.PRIMARY.getTeacherRole()).contains("小学");
        assertThat(AiEduStage.JUNIOR.getTeacherRole()).contains("初中");
        assertThat(AiEduStage.SENIOR.getTeacherRole()).contains("高中");
    }
}