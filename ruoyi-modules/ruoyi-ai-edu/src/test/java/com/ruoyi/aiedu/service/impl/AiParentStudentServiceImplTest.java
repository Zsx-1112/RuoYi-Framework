package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.exception.ServiceException;

@ExtendWith(MockitoExtension.class)
class AiParentStudentServiceImplTest {

    @Mock
    private AiParentStudentMapper parentStudentMapper;

    @Mock
    private AiClassMapper classMapper;

    @Mock
    private AiClassMemberMapper classMemberMapper;

    @InjectMocks
    private AiParentStudentServiceImpl service;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.remove();
    }

    @Test
    void selectByParentRejectsAnotherParent() {
        SecurityContextHolder.setUserId("42");

        assertThatThrownBy(() -> service.selectByParent(99L))
                .isInstanceOf(ServiceException.class);
        verify(parentStudentMapper, never()).selectByParent(99L);
    }

    @Test
    void selectByStudentRejectsOutsider() {
        SecurityContextHolder.setUserId("42");
        when(parentStudentMapper.selectByParentAndStudent(42L, 99L)).thenReturn(null);
        when(classMemberMapper.selectActiveByStudentUserId(99L)).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> service.selectByStudent(99L))
                .isInstanceOf(ServiceException.class);
        verify(parentStudentMapper, never()).selectByStudent(99L);
    }

    @Test
    void selectByClassRejectsClassOwnedByAnotherTeacher() {
        SecurityContextHolder.setUserId("42");
        AiClass clazz = new AiClass();
        clazz.setClassId(7L);
        clazz.setTeacherUserId(99L);
        when(classMapper.selectByClassId(7L)).thenReturn(clazz);

        assertThatThrownBy(() -> service.selectByClassId(7L))
                .isInstanceOf(ServiceException.class);
        verify(parentStudentMapper, never()).selectByClassId(7L);
    }

    @Test
    void unbindRejectsRelationOwnedByAnotherParent() {
        SecurityContextHolder.setUserId("42");
        AiParentStudent relation = new AiParentStudent();
        relation.setId(5L);
        relation.setParentUserId(99L);
        AiParentStudentMapper mapper = org.mockito.Mockito.mock(AiParentStudentMapper.class, invocation -> {
            if ("selectById".equals(invocation.getMethod().getName())) {
                return relation;
            }
            return 0;
        });
        AiParentStudentServiceImpl localService = new AiParentStudentServiceImpl(mapper, classMapper, classMemberMapper);

        assertThatThrownBy(() -> localService.unbindRelation(5L))
                .isInstanceOf(ServiceException.class);
    }

    @Test
    void bindRelationRejectsBindingAnotherParent() {
        SecurityContextHolder.setUserId("42");
        AiParentStudent relation = new AiParentStudent();
        relation.setParentUserId(99L);
        relation.setStudentUserId(100L);

        assertThatThrownBy(() -> service.bindRelation(relation))
                .isInstanceOf(ServiceException.class);
        verify(parentStudentMapper, never()).insertParentStudent(any());
    }
}