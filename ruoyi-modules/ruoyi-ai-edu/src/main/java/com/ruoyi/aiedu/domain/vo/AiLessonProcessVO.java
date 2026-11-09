package com.ruoyi.aiedu.domain.vo;

/**
 * 课堂流程项。
 *
 * @author ruoyi
 */
public class AiLessonProcessVO {
    private String stage;
    private Integer minutes;
    private String detail;

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public Integer getMinutes() {
        return minutes;
    }

    public void setMinutes(Integer minutes) {
        this.minutes = minutes;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }
}
