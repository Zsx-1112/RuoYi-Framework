package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiWarningRecordMapper;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 预警状态机：已读、已处理、误报关闭与归属校验。
 */
@ExtendWith(MockitoExtension.class)
class AiWarningRecordServiceImplTest {

    private static final Long RECORD_ID = 5L;
    private static final Long TEACHER_ID = 99L;
    private static final Long CLASS_ID = 7L;

    @Mock
    private AiWarningRecordMapper recordMapper;

    @Mock
    private AiClassMapper classMapper;

    @InjectMocks
    private AiWarningRecordServiceImpl service;

    @Test
    void handleRejectsRecordOwnedByAnotherTeacher() {
        when(recordMapper.selectWarningDetail(RECORD_ID)).thenReturn(detail("UNREAD", TEACHER_ID));

        assertThatThrownBy(() -> service.handleRecord(123L, RECORD_ID, "note"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权访问");
        verify(recordMapper, never()).updateStatus(anyLong(), anyString(), anyString(), any(), anyString());
    }

    @Test
    void handleRejectsAlreadyHandledRecord() {
        when(recordMapper.selectWarningDetail(RECORD_ID)).thenReturn(detail("HANDLED", TEACHER_ID));

        assertThatThrownBy(() -> service.handleRecord(TEACHER_ID, RECORD_ID, "note"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已处理");
        verify(recordMapper, never()).updateStatus(anyLong(), anyString(), anyString(), any(), anyString());
    }

    @Test
    void handleRejectsIgnoredRecord() {
        when(recordMapper.selectWarningDetail(RECORD_ID)).thenReturn(detail("IGNORED", TEACHER_ID));

        assertThatThrownBy(() -> service.handleRecord(TEACHER_ID, RECORD_ID, "note"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("误报");
    }

    @Test
    void handleMarksRecordHandled() {
        when(recordMapper.selectWarningDetail(RECORD_ID)).thenReturn(detail("READ", TEACHER_ID));
        when(recordMapper.updateStatus(eq(RECORD_ID), eq("HANDLED"), eq("99"), any(), eq("已沟通"))).thenReturn(1);

        service.handleRecord(TEACHER_ID, RECORD_ID, "已沟通");

        verify(recordMapper).updateStatus(eq(RECORD_ID), eq("HANDLED"), eq("99"), any(), eq("已沟通"));
    }

    @Test
    void ignoreMarksRecordIgnored() {
        when(recordMapper.selectWarningDetail(RECORD_ID)).thenReturn(detail("UNREAD", TEACHER_ID));
        when(recordMapper.updateStatus(eq(RECORD_ID), eq("IGNORED"), eq("99"), any(), eq("数据误判"))).thenReturn(1);

        service.ignoreRecord(TEACHER_ID, RECORD_ID, "数据误判");

        verify(recordMapper).updateStatus(eq(RECORD_ID), eq("IGNORED"), eq("99"), any(), eq("数据误判"));
    }

    @Test
    void markReadOnlyTouchesUnreadRecords() {
        when(recordMapper.selectWarningDetail(RECORD_ID)).thenReturn(detail("READ", TEACHER_ID));

        service.markRead(TEACHER_ID, RECORD_ID);

        verify(recordMapper, never()).markRead(anyLong());
    }

    @Test
    void markReadUpdatesUnreadRecord() {
        when(recordMapper.selectWarningDetail(RECORD_ID)).thenReturn(detail("UNREAD", TEACHER_ID));

        service.markRead(TEACHER_ID, RECORD_ID);

        verify(recordMapper).markRead(RECORD_ID);
    }

    @Test
    void markAllReadRejectsForeignClass() {
        AiClass cls = new AiClass();
        cls.setClassId(CLASS_ID);
        cls.setTeacherUserId(TEACHER_ID);
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(cls);

        assertThatThrownBy(() -> service.markAllRead(123L, CLASS_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权操作");
        verify(recordMapper, never()).markAllReadByTeacher(anyLong(), any());
    }

    @Test
    void markAllReadDelegatesWithClassFilter() {
        AiClass cls = new AiClass();
        cls.setClassId(CLASS_ID);
        cls.setTeacherUserId(TEACHER_ID);
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(cls);
        when(recordMapper.markAllReadByTeacher(TEACHER_ID, CLASS_ID)).thenReturn(3);

        assertThat(service.markAllRead(TEACHER_ID, CLASS_ID)).isEqualTo(3);
    }

    private Map<String, Object> detail(String status, Long teacherUserId) {
        Map<String, Object> row = new HashMap<>();
        row.put("recordId", RECORD_ID);
        row.put("classId", CLASS_ID);
        row.put("teacherUserId", teacherUserId);
        row.put("status", status);
        return row;
    }
}
