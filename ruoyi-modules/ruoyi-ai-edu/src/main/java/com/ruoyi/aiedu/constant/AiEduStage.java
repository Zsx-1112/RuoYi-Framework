package com.ruoyi.aiedu.constant;

import java.util.Arrays;
import java.util.List;

import com.ruoyi.aiedu.util.AiEduUtils;

/**
 * 学段常量。
 *
 * <p>年级、学科、题型、作文体裁由前端按学段联动下拉（见前端 {@code src/utils/aiedu/grade.js} 的
 * {@code EDU_STAGES}），后端不做枚举校验，仅按年级反查学段，用于：
 * <ul>
 *     <li>切换 AI 提示词中的人设（幼儿园教师 / 中小学教师）；</li>
 *     <li>选择该学段的默认题型；</li>
 *     <li>切换低龄（学前）不适用的评分与模板规则。</li>
 * </ul>
 * 本类中的年级清单必须与前端保持一致，新增学段或年级时需同步修改。
 *
 * @author ruoyi
 */
public enum AiEduStage {

    /**
     * 学前（幼儿园小班/中班/大班/学前班）
     */
    PRE("学前", "你是一名幼儿园教师，擅长设计符合幼儿身心发展特点的游戏化教学活动。",
            Arrays.asList("小班", "中班", "大班", "学前班"),
            Arrays.asList("看图题", "连线题", "涂色题", "口述题")),

    /**
     * 小学
     */
    PRIMARY("小学", "你是一名小学教师，擅长结合教材与学情进行教学设计。",
            Arrays.asList("一年级", "二年级", "三年级", "四年级", "五年级", "六年级"),
            Arrays.asList("选择题", "判断题", "填空题", "简答题")),

    /**
     * 初中
     */
    JUNIOR("初中", "你是一名初中教师，擅长结合中考考点进行命题与教学设计。",
            Arrays.asList("初一", "初二", "初三"),
            Arrays.asList("选择题", "判断题", "填空题", "简答题")),

    /**
     * 高中
     */
    SENIOR("高中", "你是一名高中教师，擅长结合高考考点进行命题与教学设计。",
            Arrays.asList("高一", "高二", "高三"),
            Arrays.asList("选择题", "判断题", "填空题", "简答题"));

    /**
     * 学段名称
     */
    private final String label;

    /**
     * AI 提示词人设
     */
    private final String teacherRole;

    /**
     * 该学段包含的年级
     */
    private final List<String> grades;

    /**
     * 该学段的默认题型
     */
    private final List<String> defaultQuestionTypes;

    AiEduStage(String label, String teacherRole, List<String> grades, List<String> defaultQuestionTypes) {
        this.label = label;
        this.teacherRole = teacherRole;
        this.grades = grades;
        this.defaultQuestionTypes = defaultQuestionTypes;
    }

    public String getLabel() {
        return label;
    }

    public String getTeacherRole() {
        return teacherRole;
    }

    public List<String> getGrades() {
        return grades;
    }

    public List<String> getDefaultQuestionTypes() {
        return defaultQuestionTypes;
    }

    /**
     * 是否为学前（低龄）学段，低龄学段不使用学科式评价语言。
     */
    public boolean isPreschool() {
        return this == PRE;
    }

    /**
     * 按年级反查学段。
     *
     * <p>年级为空或未收录时兜底为小学，保持与历史数据（旧版本仅支持小学/初中）兼容。
     *
     * @param grade 年级
     * @return 学段
     */
    public static AiEduStage fromGrade(String grade) {
        String value = AiEduUtils.trim(grade);
        if (value.isEmpty()) {
            return PRIMARY;
        }
        for (AiEduStage stage : values()) {
            if (stage.grades.contains(value)) {
                return stage;
            }
        }
        return PRIMARY;
    }
}