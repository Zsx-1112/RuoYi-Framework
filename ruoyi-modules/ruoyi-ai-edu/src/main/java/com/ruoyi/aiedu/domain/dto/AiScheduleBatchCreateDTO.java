package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class AiScheduleBatchCreateDTO {
    @NotEmpty
    private List<AiScheduleCreateDTO> schedules;

    public List<AiScheduleCreateDTO> getSchedules() {
        return schedules;
    }

    public void setSchedules(List<AiScheduleCreateDTO> schedules) {
        this.schedules = schedules;
    }
}
