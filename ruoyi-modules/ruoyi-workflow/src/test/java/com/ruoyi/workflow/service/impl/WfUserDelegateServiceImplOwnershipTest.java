package com.ruoyi.workflow.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.workflow.domain.WfUserDelegate;
import com.ruoyi.workflow.mapper.WfUserDelegateMapper;

/**
 * 委托管理属主校验特征测试（P1-3 修复）
 */
@ExtendWith(MockitoExtension.class)
class WfUserDelegateServiceImplOwnershipTest {

    @Mock
    private WfUserDelegateMapper wfUserDelegateMapper;

    @InjectMocks
    private WfUserDelegateServiceImpl service;

    private WfUserDelegate delegate;

    @BeforeEach
    void setUp() {
        delegate = new WfUserDelegate();
        delegate.setDelegateId(1L);
        delegate.setDelegatorId(999L);
        delegate.setDelegateToId(100L);
        delegate.setStartTime(new Date());
        delegate.setEndTime(new Date());
        delegate.setEnabled("1");
    }

    @Test
    void testInsertForcesDelegatorToCurrentUserForNonAdmin() {
        delegate.setDelegatorId(999L);

        service.insertWfUserDelegate(delegate, 2L, "user2");

        ArgumentCaptor<WfUserDelegate> captor = ArgumentCaptor.forClass(WfUserDelegate.class);
        verify(wfUserDelegateMapper).insertWfUserDelegate(captor.capture());
        assertThat(captor.getValue().getDelegatorId()).isEqualTo(2L);
    }

    @Test
    void testAdminMayCreateDelegateForOthers() {
        delegate.setDelegatorId(999L);

        service.insertWfUserDelegate(delegate, 1L, "admin");

        ArgumentCaptor<WfUserDelegate> captor = ArgumentCaptor.forClass(WfUserDelegate.class);
        verify(wfUserDelegateMapper).insertWfUserDelegate(captor.capture());
        assertThat(captor.getValue().getDelegatorId()).isEqualTo(999L);
    }

    @Test
    void testDeleteOtherOwnersDelegateRejected() {
        when(wfUserDelegateMapper.selectWfUserDelegateById(1L)).thenReturn(delegate);

        assertThatThrownBy(() -> service.deleteWfUserDelegateByIds(new Long[]{1L}, 2L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权操作他人的委托配置");
    }

    @Test
    void testAdminDeletesOthersDelegateAllowed() {
        // admin（userId=1）跳过属主检查，直接删除
        service.deleteWfUserDelegateByIds(new Long[]{1L}, 1L);

        verify(wfUserDelegateMapper).deleteWfUserDelegateByIds(any());
    }

    @Test
    void testUpdateOtherOwnersDelegateRejected() {
        when(wfUserDelegateMapper.selectWfUserDelegateById(1L)).thenReturn(delegate);

        assertThatThrownBy(() -> service.updateWfUserDelegate(delegate, 2L, "user2"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权操作他人的委托配置");
    }

    @Test
    void testGetOwnedDelegateRejectedForNonOwner() {
        when(wfUserDelegateMapper.selectWfUserDelegateById(1L)).thenReturn(delegate);

        assertThatThrownBy(() -> service.selectOwnedWfUserDelegate(1L, 2L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权操作他人的委托配置");
    }
}
