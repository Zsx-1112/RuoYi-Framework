package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.ruoyi.aiedu.domain.AiAttendance;
import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.vo.AiAttendanceVO;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;
import com.ruoyi.aiedu.mapper.AiAttendanceMapper;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.service.IAiConsumptionService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 考勤签到前的课时状态与时间窗校验单元测试。
 *
 * <p>回归问题：checkin 原先不校验 session.status 也不校验时间窗，导致对已取消的课时
 * 签到并扣掉课时（无补偿路径）、对未来的课时提前签到、对早已结束的课时补签。
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiAttendanceCheckinWindowTest {

    private static final Long SESSION = 300L;
    private static final Long CLASS_ID = 200L;
    private static final Long STUDENT = 100L;
    private static final Long TEACHER = 400L;

    @Mock
    private AiAttendanceMapper attendanceMapper;
    @Mock
    private AiClassSessionMapper sessionMapper;
    @Mock
    private AiClassMapper classMapper;
    @Mock
    private AiClassMemberMapper classMemberMapper;
    @Mock
    private IAiConsumptionService consumptionService;

    @InjectMocks
    private AiAttendanceServiceImpl service;

    @BeforeEach
    void setUp() {
        AiClass clazz = new AiClass();
        clazz.setClassId(CLASS_ID);
        clazz.setTeacherUserId(TEACHER);
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz);

        AiClassMember member = new AiClassMember();
        member.setClassId(CLASS_ID);
        member.setStudentUserId(STUDENT);
        member.setStatus(1);
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT)).thenReturn(member);

        AiAttendanceVO saved = new AiAttendanceVO();
        saved.setAttendanceId(1L);
        saved.setSessionId(SESSION);
        saved.setClassId(CLASS_ID);
        saved.setStudentUserId(STUDENT);
        when(attendanceMapper.selectAttendanceById(1L)).thenReturn(saved);
    }

    @Test
    @DisplayName("已取消的课时不能签到")
    void cancelledSessionCannotCheckIn() {
        stubSession(null, "CANCELLED");

        assertThatThrownBy(() -> service.checkin(SESSION, STUDENT, "QR", STUDENT))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已取消");

        verify(attendanceMapper, org.mockito.Mockito.never()).insertAttendance(any());
    }

    @Test
    @DisplayName("未开始的课时不能提前签到")
    void futureSessionCannotCheckIn() {
        stubSession("23:59:59", "SCHEDULED");

        assertThatThrownBy(() -> service.checkin(SESSION, STUDENT, "QR", STUDENT))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("尚未开始");

        verify(attendanceMapper, org.mockito.Mockito.never()).insertAttendance(any());
    }

    @Test
    @DisplayName("已结束的课时不能补签")
    void pastSessionCannotCheckIn() {
        // 起止时间均在当天凌晨，早已结束
        stubSession("00:00:01", "00:00:02", "SCHEDULED");

        assertThatThrownBy(() -> service.checkin(SESSION, STUDENT, "QR", STUDENT))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已结束");

        verify(attendanceMapper, org.mockito.Mockito.never()).insertAttendance(any());
    }

    @Test
    @DisplayName("时间窗内的正常课时可签到")
    void sessionInsideWindowCanCheckIn() {
        stubSession("00:00:00", "23:59:59", "ONGOING");
        // 模拟自增主键回填
        org.mockito.Mockito.doAnswer(invocation -> {
            ((AiAttendance) invocation.getArgument(0)).setAttendanceId(1L);
            return 1;
        }).when(attendanceMapper).insertAttendance(any());

        AiAttendanceVO vo = service.checkin(SESSION, STUDENT, "QR", STUDENT);

        assertThat(vo).isNotNull();
        verify(attendanceMapper).insertAttendance(any());
    }

    private void stubSession(String startTime, String status) {
        stubSession(startTime, null, status);
    }

    private void stubSession(String startTime, String endTime, String status) {
        AiClassSessionVO session = new AiClassSessionVO();
        session.setSessionId(SESSION);
        session.setClassId(CLASS_ID);
        session.setTeacherUserId(TEACHER);
        session.setSessionDate(Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        session.setStartTime(startTime);
        session.setEndTime(endTime);
        session.setStatus(status);
        when(sessionMapper.selectSessionById(SESSION)).thenReturn(session);
        when(attendanceMapper.selectBySessionAndStudent(SESSION, STUDENT)).thenReturn(null);
    }
}
