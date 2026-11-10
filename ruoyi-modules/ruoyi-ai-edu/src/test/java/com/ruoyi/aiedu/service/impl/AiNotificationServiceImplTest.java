package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.vo.AiNotificationVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiNotificationMapper;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 通知闭环：学生/家长视角的可见性、已读与未读数。
 */
@ExtendWith(MockitoExtension.class)
class AiNotificationServiceImplTest {

    private static final Long STUDENT_ID = 100L;
    private static final Long NOTIFICATION_ID = 8L;

    @Mock
    private AiNotificationMapper notificationMapper;

    @Mock
    private AiClassMapper classMapper;

    @InjectMocks
    private AiNotificationServiceImpl service;

    @Test
    void markReadRejectsInvisibleNotification() {
        when(notificationMapper.selectMyNotificationById(NOTIFICATION_ID, STUDENT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.markRead(STUDENT_ID, NOTIFICATION_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("通知");
        verify(notificationMapper, never()).markRead(anyLong(), anyLong());
    }

    @Test
    void markReadWritesRowForVisibleNotification() {
        when(notificationMapper.selectMyNotificationById(NOTIFICATION_ID, STUDENT_ID))
                .thenReturn(visible(false));
        when(notificationMapper.markRead(NOTIFICATION_ID, STUDENT_ID)).thenReturn(1);

        assertThat(service.markRead(STUDENT_ID, NOTIFICATION_ID)).isEqualTo(1);
        verify(notificationMapper).markRead(NOTIFICATION_ID, STUDENT_ID);
    }

    @Test
    void markReadIsIdempotent() {
        when(notificationMapper.selectMyNotificationById(NOTIFICATION_ID, STUDENT_ID))
                .thenReturn(visible(true));
        // 已读再一次标记：MySQL 返回 2（update 计行），不应报错
        when(notificationMapper.markRead(NOTIFICATION_ID, STUDENT_ID)).thenReturn(2);

        assertThat(service.markRead(STUDENT_ID, NOTIFICATION_ID)).isEqualTo(2);
    }

    @Test
    void markAllReadDelegatesWithCurrentUser() {
        when(notificationMapper.markAllRead(STUDENT_ID)).thenReturn(3);

        assertThat(service.markAllRead(STUDENT_ID)).isEqualTo(3);
        verify(notificationMapper).markAllRead(STUDENT_ID);
    }

    @Test
    void countMyUnreadDelegates() {
        when(notificationMapper.countMyUnread(STUDENT_ID)).thenReturn(4);

        assertThat(service.countMyUnread(STUDENT_ID)).isEqualTo(4);
    }

    @Test
    void myDetailThrowsWhenNotVisible() {
        when(notificationMapper.selectMyNotificationById(NOTIFICATION_ID, STUDENT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.selectMyNotificationDetail(STUDENT_ID, NOTIFICATION_ID))
                .isInstanceOf(ServiceException.class);
    }

    @Test
    void myListPassesUnreadFlag() {
        when(notificationMapper.selectMyNotifications(STUDENT_ID, true)).thenReturn(List.of(visible(false)));

        assertThat(service.selectMyNotifications(STUDENT_ID, true)).hasSize(1);
        verify(notificationMapper).selectMyNotifications(STUDENT_ID, true);
    }

    @Test
    void myListRejectsMissingUser() {
        assertThatThrownBy(() -> service.selectMyNotifications(null, false))
                .isInstanceOf(ServiceException.class);
        verify(notificationMapper, never()).selectMyNotifications(anyLong(), anyBoolean());
    }

    private AiNotificationVO visible(boolean read) {
        AiNotificationVO vo = new AiNotificationVO();
        vo.setNotificationId(NOTIFICATION_ID);
        vo.setTitle("周末家长会");
        vo.setStatus("PUBLISHED");
        vo.setReadFlag(read);
        return vo;
    }
}
