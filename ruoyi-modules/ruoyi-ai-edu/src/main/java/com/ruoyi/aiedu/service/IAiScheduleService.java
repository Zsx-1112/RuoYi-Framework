package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiSchedule;
import com.ruoyi.aiedu.domain.vo.AiScheduleVO;
import com.ruoyi.aiedu.domain.vo.AiTimetableVO;

import java.util.List;

public interface IAiScheduleService {
    AiScheduleVO selectScheduleById(Long scheduleId);

    List<AiScheduleVO> selectScheduleList(AiSchedule schedule);

    List<AiTimetableVO> selectTimetableByClass(Long classId);

    List<AiTimetableVO> selectTimetableByTeacher(Long teacherUserId);

    int insertSchedule(AiSchedule schedule);

    int batchInsertSchedules(List<AiSchedule> schedules);

    int updateSchedule(AiSchedule schedule);

    int deleteScheduleById(Long scheduleId);
}
