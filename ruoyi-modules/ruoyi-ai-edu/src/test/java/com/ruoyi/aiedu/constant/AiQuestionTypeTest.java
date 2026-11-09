package com.ruoyi.aiedu.constant;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * 题型常量单元测试。
 *
 * <p>重点验证开放型题型（看图题、连线题、涂色题、口述题）不会被判定为必须有参考答案，
 * 避免 AI 未给出参考答案时整批生成失败。
 */
class AiQuestionTypeTest {

    @Test
    void textAnswerTypesMustProvideAnswer() {
        assertThat(AiQuestionType.isAnswerRequired(AiQuestionType.FILL_BLANK)).isTrue();
        assertThat(AiQuestionType.isAnswerRequired(AiQuestionType.SHORT_ANSWER)).isTrue();
        assertThat(AiQuestionType.isAnswerRequired(" 填空题 ")).isTrue();
    }

    @Test
    void openEndedTypesAllowEmptyAnswer() {
        assertThat(AiQuestionType.isAnswerRequired("看图题")).isFalse();
        assertThat(AiQuestionType.isAnswerRequired("连线题")).isFalse();
        assertThat(AiQuestionType.isAnswerRequired("涂色题")).isFalse();
        assertThat(AiQuestionType.isAnswerRequired(AiQuestionType.ORAL)).isFalse();
    }

    @Test
    void nullOrBlankTypeIsNotRequired() {
        assertThat(AiQuestionType.isAnswerRequired(null)).isFalse();
        assertThat(AiQuestionType.isAnswerRequired("")).isFalse();
    }
}