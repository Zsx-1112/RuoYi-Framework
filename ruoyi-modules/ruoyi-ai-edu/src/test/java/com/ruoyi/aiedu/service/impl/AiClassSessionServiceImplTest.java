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

import com.ruoyi.aiedu.domain.vo.AiScheduleVO;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.mapper.AiScheduleMapper;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.exception.ServiceException;

@ExtendWith(MockitoExtension.class)
class AiClassSessionServiceImplTest {

    @Mock
    private AiClassSessionMapper sessionMapper;

    @Mock
    private AiScheduleMapper scheduleMapper;

    @InjectMocks
    private AiClassSessionServiceImpl service;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.remove();
    }

    @Test
    void selectSessionByIdRejectsSessionOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        when(sessionMapper.selectSessionById(100L)).thenReturn(session(100L, 7L, 99L, "SCHEDULED"));

        assertThatThrownBy(() -> service.selectSessionById(100L))
                .isInstanceOf(ServiceException.class);
    }

    @Test
    void startSessionRejectsSessionOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        when(sessionMapper.selectSessionById(100L)).thenReturn(session(100L, 7L, 99L, "SCHEDULED"));

        assertThatThrownBy(() -> service.startSession(100L, "topic"))
                .isInstanceOf(ServiceException.class);
        verify(sessionMapper, never()).updateSession(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void endSessionRejectsSessionOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        when(sessionMapper.selectSessionById(100L)).thenReturn(session(100L, 7L, 99L, "ONGOING"));

        assertThatThrownBy(() -> service.endSession(100L))
                .isInstanceOf(ServiceException.class);
        verify(sessionMapper, never()).updateSession(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void cancelSessionRejectsSessionOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        when(sessionMapper.selectSessionById(100L)).thenReturn(session(100L, 7L, 99L, "SCHEDULED"));

        assertThatThrownBy(() -> service.cancelSession(100L))
                .isInstanceOf(ServiceException.class);
        verify(sessionMapper, never()).updateSession(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void generateSessionsRejectsScheduleOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        AiScheduleVO schedule = new AiScheduleVO();
        schedule.setScheduleId(50L);
        schedule.setClassId(7L);
        schedule.setTeacherUserId(99L);
        when(scheduleMapper.selectScheduleById(50L)).thenReturn(schedule);

        assertThatThrownBy(() -> service.generateSessionsFromSchedule(50L))
                .isInstanceOf(ServiceException.class);
        verify(sessionMapper, never()).batchInsertSessions(org.mockito.ArgumentMatchers.anyList());
    }

    @Test
    void todaySessionsRejectsRequestForAnotherTeacher() {
        SecurityContextHolder.setUserId("42");

        assertThatThrownBy(() -> service.selectTodaySessions(99L))
                .isInstanceOf(ServiceException.class);
    }

    private AiClassSessionVO session(Long sessionId, Long classId, Long teacherUserId, String status) {
        AiClassSessionVO session = new AiClassSessionVO();
        session.setSessionId(sessionId);
        session.setClassId(classId);
        session.setTeacherUserId(teacherUserId);
        session.setStatus(status);
        return session;
    }
}