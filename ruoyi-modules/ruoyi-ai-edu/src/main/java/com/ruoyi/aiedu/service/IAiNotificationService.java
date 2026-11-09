package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiNotification;
import com.ruoyi.aiedu.domain.vo.AiNotificationVO;

import java.util.List;

public interface IAiNotificationService {
    AiNotificationVO selectNotificationById(Long notificationId);

    List<AiNotificationVO> selectNotificationList(AiNotification notification);

    List<AiNotificationVO> selectByClassId(Long classId);

    int insertDraft(AiNotification notification);

    int publish(Long notificationId);

    int updateNotification(AiNotification notification);

    int archive(Long notificationId);

    int deleteNotificationById(Long notificationId);
}
