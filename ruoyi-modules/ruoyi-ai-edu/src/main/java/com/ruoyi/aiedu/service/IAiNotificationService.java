package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiNotification;
import com.ruoyi.aiedu.domain.vo.AiNotificationVO;

import java.util.List;

public interface IAiNotificationService {
    AiNotificationVO selectNotificationById(Long notificationId);

    List<AiNotificationVO> selectNotificationList(AiNotification notification);

    List<AiNotificationVO> selectByClassId(Long classId, Long scopeUserId);

    int insertDraft(AiNotification notification);

    int publish(Long notificationId);

    int updateNotification(AiNotification notification);

    int archive(Long notificationId);

    int deleteNotificationById(Long notificationId);

    /**
     * 学生/家长视角：查询自己可见的已发布通知。
     *
     * @param userId     当前用户
     * @param unreadOnly 只看未读
     * @return 通知列表
     */
    List<AiNotificationVO> selectMyNotifications(Long userId, boolean unreadOnly);

    /**
     * 学生/家长视角：未读通知数。
     */
    int countMyUnread(Long userId);

    /**
     * 学生/家长视角：通知详情（不可见时抛业务异常）。
     */
    AiNotificationVO selectMyNotificationDetail(Long userId, Long notificationId);

    /**
     * 标记单条已读；不可见通知拒绝操作。
     */
    int markRead(Long userId, Long notificationId);

    /**
     * 标记自己可见的全部通知已读。
     */
    int markAllRead(Long userId);
}
