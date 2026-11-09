package com.ruoyi.aiedu.domain.vo;

import java.util.List;

public class AiTimetableVO {
    private Integer weekday;
    private String weekdayName;
    private List<AiScheduleVO> schedules;

    public Integer getWeekday() {
        return weekday;
    }

    public void setWeekday(Integer weekday) {
        this.weekday = weekday;
    }

    public String getWeekdayName() {
        return weekdayName;
    }

    public void setWeekdayName(String weekdayName) {
        this.weekdayName = weekdayName;
    }

    public List<AiScheduleVO> getSchedules() {
        return schedules;
    }

    public void setSchedules(List<AiScheduleVO> schedules) {
        this.schedules = schedules;
    }
}
