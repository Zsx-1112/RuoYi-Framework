package com.ruoyi.aiedu.constant;

import java.util.Arrays;
import java.util.List;

import com.ruoyi.aiedu.util.AiEduUtils;

/**
 * 题型常量。
 *
 * <p>前端按学段联动下发题型（小学/初中/高中为选择、判断、填空、简答；幼儿华为看图、连线、涂色、口述），
 * 后端按题型区分归一化规则：
 * <ul>
 *     <li>选择题、判断题有固定结构，必须强校验 options 与 answer；</li>
 *     <li>填空题、简答题、口述题必须有文字参考答案；</li>
 *     <li>其余题型（看图题、连线题、涂色题等）允许没有标准答案，统一走人工批改。</li>
 * </ul>
 *
 * @author ruoyi
 */
public final class AiQuestionType {

    /**
     * 选择题
     */
    public static final String CHOICE = "选择题";

    /**
     * 判断题
     */
    public static final String JUDGE = "判断题";

    /**
     * 填空题
     */
    public static final String FILL_BLANK = "填空题";

    /**
     * 简答题
     */
    public static final String SHORT_ANSWER = "简答题";

    /**
     * 口述题（幼儿）
     */
    public static final String ORAL = "口述题";

    /**
     * 必须给出参考答案的题型；其余题型允许没有标准答案，统一走人工批改
     */
    private static final List<String> ANSWER_REQUIRED_TYPES = Arrays.asList(FILL_BLANK, SHORT_ANSWER);

    private AiQuestionType() {
    }

    /**
     * 题型是否强制要求参考答案。
     *
     * @param type 题型
     * @return true 表示 answer 不能为空
     */
    public static boolean isAnswerRequired(String type) {
        return ANSWER_REQUIRED_TYPES.contains(AiEduUtils.trim(type));
    }
}