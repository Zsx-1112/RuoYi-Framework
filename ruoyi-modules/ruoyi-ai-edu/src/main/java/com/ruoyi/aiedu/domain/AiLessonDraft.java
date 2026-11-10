package com.ruoyi.aiedu.domain;

import java.util.List;

import com.ruoyi.aiedu.domain.vo.AiLessonProcessVO;

/**
 * 模型返回的教案结构化草稿。
 *
 * <p>仅用于解析 AI 返回的 JSON，不直接对外输出；校验与归一化后才会写入
 * {@link com.ruoyi.aiedu.domain.vo.AiLessonGenerateVO}。</p>
 *
 * @author ruoyi
 */
public class AiLessonDraft {
    private List<String> objectives;
    private List<String> keyPoints;
    private List<AiLessonProcessVO> process;
    private List<String> homework;
    private String advice;

    public List<String> getObjectives() {
        return objectives;
    }

    public void setObjectives(List<String> objectives) {
        this.objectives = objectives;
    }

    public List<String> getKeyPoints() {
        return keyPoints;
    }

    public void setKeyPoints(List<String> keyPoints) {
        this.keyPoints = keyPoints;
    }

    public List<AiLessonProcessVO> getProcess() {
        return process;
    }

    public void setProcess(List<AiLessonProcessVO> process) {
        this.process = process;
    }

    public List<String> getHomework() {
        return homework;
    }

    public void setHomework(List<String> homework) {
        this.homework = homework;
    }

    public String getAdvice() {
        return advice;
    }

    public void setAdvice(String advice) {
        this.advice = advice;
    }
}
