package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiNotification;
import com.ruoyi.aiedu.domain.vo.AiNotificationVO;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AiNotificationMapper {
    AiNotificationVO selectNotificationById(Long notificationId);

    /**
     * 按用户可见范围查询通知详情。
     */
    AiNotificationVO selectVisibleById(@Param("notificationId") Long notificationId,
                                       @Param("userId") Long userId);

    List<AiNotificationVO> selectNotificationList(AiNotification notification);

    List<AiNotificationVO> selectByClassId(@Param("classId") Long classId,
                                           @Param("scopeUserId") Long scopeUserId);

    int insertNotification(AiNotification notification);

    int updateNotification(AiNotification notification);

    int deleteNotificationById(Long notificationId);

    /**
     * 学生/家长视角：查询自己可见的已发布通知（含已读状态）。
     *
     * @param userId     当前用户
     * @param unreadOnly 只看未读
     * @return 通知列表
     */
    List<AiNotificationVO> selectMyNotifications(@Param("userId") Long userId,
                                                 @Param("unreadOnly") boolean unreadOnly);

    /**
     * 学生/家长视角：取一条自己可见的通知详情。
     */
    AiNotificationVO selectMyNotificationById(@Param("notificationId") Long notificationId,
                                              @Param("userId") Long userId);

    /**
     * 学生/家长视角：未读通知数。
     */
    int countMyUnread(@Param("userId") Long userId);

    /**
     * 标记单条已读（幂等，重复标记只刷新 read_at）。
     */
    int markRead(@Param("notificationId") Long notificationId, @Param("userId") Long userId);

    /**
     * 标记全部可见通知已读，返回新增的已读记录数。
     */
    int markAllRead(@Param("userId") Long userId);
}
