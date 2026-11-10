package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.domain.dto.AiClassCreateDTO;
import com.ruoyi.aiedu.domain.dto.AiClassJoinDTO;
import com.ruoyi.aiedu.mapper.AiAssignmentMapper;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.mapper.AiScheduleMapper;
import com.ruoyi.aiedu.service.IAiInviteCodeService;
import com.ruoyi.aiedu.service.IAiTeacherNotifyService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.redis.service.RedisService;

/**
 * 班级接口的权限收敛：学生不能建班、家长不能入班。
 */
@ExtendWith(MockitoExtension.class)
class AiClassServiceImplAuthorizationTest {

    private static final Long STUDENT_ID = 100L;
    private static final Long PARENT_ID = 900L;
    private static final Long ADMIN_ID = 1L;

    @Mock
    private AiClassMapper aiClassMapper;
    @Mock
    private AiClassMemberMapper aiClassMemberMapper;
    @Mock
    private AiAssignmentMapper aiAssignmentMapper;
    @Mock
    private AiScheduleMapper aiScheduleMapper;
    @Mock
    private AiClassSessionMapper aiClassSessionMapper;
    @Mock
    private IAiInviteCodeService inviteCodeService;
    @Mock
    private RedisService redisService;
    @Mock
    private IAiTeacherNotifyService notifyService;
    @Mock
    private AiParentStudentMapper aiParentStudentMapper;

    @InjectMocks
    private AiClassServiceImpl service;

    @Test
    void createClassRejectsActiveStudent() {
        when(aiClassMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of(member()));

        assertThatThrownBy(() -> service.createClass(STUDENT_ID, "student", createDto()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("学生账号不能创建班级");
        verify(aiClassMapper, never()).insertAiClass(any());
    }

    @Test
    void createClassAllowsUserWithoutMembership() {
        when(aiClassMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of());
        when(aiClassMapper.selectByInviteCode(anyString())).thenReturn(null);

        assertThat(service.createClass(STUDENT_ID, "teacher", createDto())).isNotNull();
        verify(aiClassMapper).insertAiClass(any());
    }

    @Test
    void createClassAllowsAdminEvenIfJoinedClass() {
        when(aiClassMapper.selectByInviteCode(anyString())).thenReturn(null);

        assertThat(service.createClass(ADMIN_ID, "admin", createDto())).isNotNull();
        verify(aiClassMemberMapper, never()).selectActiveByStudentUserId(ADMIN_ID);
    }

    @Test
    void joinClassRejectsParentAccount() {
        when(aiParentStudentMapper.selectByParent(PARENT_ID)).thenReturn(List.of(new AiParentStudent()));

        assertThatThrownBy(() -> service.joinClass(PARENT_ID, "parent", joinDto()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("家长账号不能加入班级");
        verify(aiClassMapper, never()).selectByInviteCode(anyString());
    }

    private AiClassCreateDTO createDto() {
        AiClassCreateDTO dto = new AiClassCreateDTO();
        dto.setClassName("三年级英语");
        return dto;
    }

    private AiClassJoinDTO joinDto() {
        AiClassJoinDTO dto = new AiClassJoinDTO();
        dto.setInviteCode("ABCD2345");
        return dto;
    }

    private AiClassMember member() {
        AiClassMember member = new AiClassMember();
        member.setClassId(10L);
        member.setStudentUserId(STUDENT_ID);
        member.setStatus(1);
        return member;
    }
}
