package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiSchedule;
import com.ruoyi.aiedu.domain.vo.AiScheduleVO;
import com.ruoyi.aiedu.es.repository.AiScheduleEsRepository;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiScheduleMapper;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.exception.ServiceException;

@ExtendWith(MockitoExtension.class)
class AiScheduleServiceImplTest {

    @Mock
    private AiScheduleMapper scheduleMapper;

    @Mock
    private AiScheduleEsRepository scheduleEsRepository;

    @Mock
    private ElasticsearchOperations elasticsearchOperations;

    @Mock
    private AiClassMapper classMapper;

    @InjectMocks
    private AiScheduleServiceImpl service;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.remove();
    }

    @Test
    void selectScheduleByIdRejectsScheduleOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        AiScheduleVO schedule = schedule(100L, 7L, 99L);
        when(scheduleMapper.selectScheduleById(100L)).thenReturn(schedule);

        assertThatThrownBy(() -> service.selectScheduleById(100L))
                .isInstanceOf(ServiceException.class);
    }

    @Test
    void updateScheduleRejectsScheduleOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        AiScheduleVO existing = schedule(100L, 7L, 99L);
        when(scheduleMapper.selectScheduleById(100L)).thenReturn(existing);
        AiSchedule update = new AiSchedule();
        update.setScheduleId(100L);
        update.setClassId(7L);

        assertThatThrownBy(() -> service.updateSchedule(update))
                .isInstanceOf(ServiceException.class);
        verify(scheduleMapper, never()).updateSchedule(update);
    }

    @Test
    void deleteScheduleRejectsScheduleOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        when(scheduleMapper.selectScheduleById(100L)).thenReturn(schedule(100L, 7L, 99L));

        assertThatThrownBy(() -> service.deleteScheduleById(100L))
                .isInstanceOf(ServiceException.class);
        verify(scheduleMapper, never()).deleteScheduleById(100L);
    }

    @Test
    void insertScheduleRejectsClassOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        AiClass clazz = new AiClass();
        clazz.setClassId(7L);
        clazz.setTeacherUserId(99L);
        when(classMapper.selectByClassId(7L)).thenReturn(clazz);
        AiSchedule schedule = new AiSchedule();
        schedule.setClassId(7L);
        schedule.setTeacherUserId(99L);

        assertThatThrownBy(() -> service.insertSchedule(schedule))
                .isInstanceOf(ServiceException.class);
        verify(scheduleMapper, never()).insertSchedule(schedule);
    }

    @Test
    void timetableByTeacherRejectsRequestForAnotherTeacher() {
        SecurityContextHolder.setUserId("42");

        assertThatThrownBy(() -> service.selectTimetableByTeacher(99L))
                .isInstanceOf(ServiceException.class);
    }

    private AiScheduleVO schedule(Long scheduleId, Long classId, Long teacherUserId) {
        AiScheduleVO schedule = new AiScheduleVO();
        schedule.setScheduleId(scheduleId);
        schedule.setClassId(classId);
        schedule.setTeacherUserId(teacherUserId);
        return schedule;
    }
}