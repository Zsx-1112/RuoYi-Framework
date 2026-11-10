package com.ruoyi.aiedu.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.vo.AiFeedbackVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.service.IAiFeedbackService;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 反馈接口的权限收敛：家长之间不能互相查看反馈。
 */
@ExtendWith(MockitoExtension.class)
class AiFeedbackControllerAuthorizationTest {

    private static final Long CLASS_ID = 10L;
    private static final Long TEACHER_ID = 200L;
    private static final Long PARENT_A = 900L;
    private static final Long PARENT_B = 901L;
    private static final Long ADMIN_ID = 1L;

    @Mock
    private IAiFeedbackService feedbackService;
    @Mock
    private AiClassMapper classMapper;
    @Mock
    private AiClassMemberMapper classMemberMapper;
    @Mock
    private AiParentStudentMapper parentStudentMapper;

    @InjectMocks
    private AiFeedbackController controller;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.remove();
    }

    @Test
    void byClassRejectsParentWhoIsNotClassTeacher() {
        SecurityContextHolder.setUserId(String.valueOf(PARENT_A));
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz());

        assertThatThrownBy(() -> controller.byClass(CLASS_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权查看该班级的反馈");
    }

    @Test
    void byClassAllowsClassTeacher() {
        SecurityContextHolder.setUserId(String.valueOf(TEACHER_ID));
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz());
        when(feedbackService.selectByClassId(CLASS_ID)).thenReturn(List.of(feedback(PARENT_B)));

        assertThat(controller.byClass(CLASS_ID)).isNotNull();
    }

    @Test
    void getInfoAllowsOwnParent() {
        SecurityContextHolder.setUserId(String.valueOf(PARENT_A));
        when(feedbackService.selectFeedbackById(5L)).thenReturn(feedback(PARENT_A));

        assertThat(controller.getInfo(5L)).isNotNull();
    }

    @Test
    void getInfoAllowsAdmin() {
        SecurityContextHolder.setUserId(String.valueOf(ADMIN_ID));
        when(feedbackService.selectFeedbackById(5L)).thenReturn(feedback(PARENT_B));

        assertThat(controller.getInfo(5L)).isNotNull();
    }

    @Test
    void getInfoRejectsAnotherParentOfSameClass() {
        SecurityContextHolder.setUserId(String.valueOf(PARENT_A));
        when(feedbackService.selectFeedbackById(5L)).thenReturn(feedback(PARENT_B));
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz());

        assertThatThrownBy(() -> controller.getInfo(5L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权访问该反馈");
    }

    private AiClass clazz() {
        AiClass clazz = new AiClass();
        clazz.setClassId(CLASS_ID);
        clazz.setTeacherUserId(TEACHER_ID);
        return clazz;
    }

    private AiFeedbackVO feedback(Long parentUserId) {
        AiFeedbackVO vo = new AiFeedbackVO();
        vo.setFeedbackId(5L);
        vo.setClassId(CLASS_ID);
        vo.setParentUserId(parentUserId);
        return vo;
    }
}
