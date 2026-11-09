package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiNotification;
import com.ruoyi.aiedu.domain.vo.AiNotificationVO;

import java.util.List;

public interface AiNotificationMapper {
    AiNotificationVO selectNotificationById(Long notificationId);

    List<AiNotificationVO> selectNotificationList(AiNotification notification);

    List<AiNotificationVO> selectByClassId(Long classId);

    int insertNotification(AiNotification notification);

    int updateNotification(AiNotification notification);

    int deleteNotificationById(Long notificationId);
}
