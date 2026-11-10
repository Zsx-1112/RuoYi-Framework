package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiLessonPackage;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiLessonPackageMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.service.IAiLessonAccountService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 课时包购买资格与入账/回冲测试。
 *
 * <p>三件事必须成立才能下单：课时包在售、学生在班、下单人有权代表该学生。
 * 支付入账与退款回冲都走课时账户，不允许绕过余额约束扣成负数。</p>
 */
@ExtendWith(MockitoExtension.class)
class AiLessonPackageServiceImplTest {

    @Mock
    private AiLessonPackageMapper packageMapper;

    @Mock
    private AiClassMapper classMapper;

    @Mock
    private AiClassMemberMapper classMemberMapper;

    @Mock
    private AiParentStudentMapper parentStudentMapper;

    @Mock
    private IAiLessonAccountService lessonAccountService;

    @InjectMocks
    private AiLessonPackageServiceImpl service;

    @Test
    void resolvePurchasableRejectsOfflinePackage() {
        AiLessonPackage pkg = buildPackage(AiLessonPackage.STATUS_OFF);
        when(packageMapper.selectByPackageId(3L)).thenReturn(pkg);

        assertThatThrownBy(() -> service.resolvePurchasable(3L, 5L, 1L, 1L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已下架");
    }

    @Test
    void resolvePurchasableRejectsStudentNotInClass() {
        when(packageMapper.selectByPackageId(3L)).thenReturn(buildPackage(AiLessonPackage.STATUS_ON));
        when(classMapper.selectByClassId(5L)).thenReturn(buildClass());
        when(classMemberMapper.selectByClassAndStudent(5L, 1L)).thenReturn(null);

        assertThatThrownBy(() -> service.resolvePurchasable(3L, 5L, 1L, 1L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("不在此班级中");
    }

    @Test
    void resolvePurchasableRejectsOtherStudentWithoutActiveBinding() {
        when(parentStudentMapper.selectByParentAndStudent(1L, 2L)).thenReturn(null);

        assertThatThrownBy(() -> service.resolvePurchasable(3L, 5L, 2L, 1L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("只能为自己或已绑定的孩子购买");

        verify(packageMapper, never()).selectByPackageId(any());
    }

    @Test
    void resolvePurchasableAllowsBoundChild() {
        when(parentStudentMapper.selectByParentAndStudent(1L, 2L)).thenReturn(new AiParentStudent());
        when(packageMapper.selectByPackageId(3L)).thenReturn(buildPackage(AiLessonPackage.STATUS_ON));
        when(classMapper.selectByClassId(5L)).thenReturn(buildClass());
        when(classMemberMapper.selectByClassAndStudent(5L, 2L)).thenReturn(buildMember());

        AiLessonPackage result = service.resolvePurchasable(3L, 5L, 2L, 1L);

        assertThat(result.getLessonCount()).isEqualTo(30);
    }

    @Test
    void grantForPaidOrderCreditsLessonsToClassAccount() {
        service.grantForPaidOrder(buildLessonOrder());

        verify(lessonAccountService).applyTradeAdjust(eq(5L), eq(2L), eq(30), eq("PURCHASE"),
                anyString(), eq("system"));
    }

    @Test
    void grantForPaidOrderRejectsOrderWithoutClassInfo() {
        AiOrder order = buildLessonOrder();
        order.setClassId(null);

        assertThatThrownBy(() -> service.grantForPaidOrder(order))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("缺少入账信息");

        verify(lessonAccountService, never()).applyTradeAdjust(anyLong(), anyLong(), anyInt(),
                anyString(), anyString(), anyString());
    }

    @Test
    void assertRefundableRejectsWhenLessonsAlreadyConsumed() {
        when(lessonAccountService.selectMember(5L, 2L)).thenReturn(buildMemberWithRemain(10));

        assertThatThrownBy(() -> service.assertRefundable(buildLessonOrder()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无法整单退款");
    }

    @Test
    void assertRefundablePassesWhenLessonsIntact() {
        when(lessonAccountService.selectMember(5L, 2L)).thenReturn(buildMemberWithRemain(30));

        service.assertRefundable(buildLessonOrder());

        verify(lessonAccountService).selectMember(5L, 2L);
    }

    @Test
    void revokeForRefundedOrderDeductsLessons() {
        service.revokeForRefundedOrder(buildLessonOrder(), "admin");

        verify(lessonAccountService).applyTradeAdjust(eq(5L), eq(2L), eq(-30), eq("REFUND"),
                anyString(), eq("admin"));
    }

    private AiLessonPackage buildPackage(String status) {
        AiLessonPackage pkg = new AiLessonPackage();
        pkg.setPackageId(3L);
        pkg.setPackageName("标准课时包");
        pkg.setLessonCount(30);
        pkg.setPriceAmount(new BigDecimal("999.00"));
        pkg.setStatus(status);
        return pkg;
    }

    private AiClass buildClass() {
        AiClass clazz = new AiClass();
        clazz.setClassId(5L);
        clazz.setStatus(1);
        return clazz;
    }

    private AiClassMember buildMember() {
        AiClassMember member = new AiClassMember();
        member.setClassId(5L);
        member.setStudentUserId(2L);
        member.setStatus(1);
        member.setTotalLessons(30);
        member.setUsedLessons(0);
        member.setRemainLessons(30);
        return member;
    }

    private AiClassMember buildMemberWithRemain(int remain) {
        AiClassMember member = buildMember();
        member.setRemainLessons(remain);
        member.setUsedLessons(30 - remain);
        return member;
    }

    private AiOrder buildLessonOrder() {
        AiOrder order = new AiOrder();
        order.setOrderNo("AIE1");
        order.setItemType("LESSON_PACKAGE");
        order.setPlanName("标准课时包");
        order.setClassId(5L);
        order.setStudentUserId(2L);
        order.setLessonCount(30);
        return order;
    }
}
