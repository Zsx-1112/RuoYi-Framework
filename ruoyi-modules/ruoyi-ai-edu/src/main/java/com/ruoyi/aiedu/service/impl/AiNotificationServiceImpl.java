package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiNotification;
import com.ruoyi.aiedu.domain.vo.AiNotificationVO;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.aiedu.mapper.AiNotificationMapper;
import com.ruoyi.aiedu.service.IAiNotificationService;
import com.ruoyi.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class AiNotificationServiceImpl implements IAiNotificationService {

    private final AiNotificationMapper notificationMapper;

    public AiNotificationServiceImpl(AiNotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    @Override
    public AiNotificationVO selectNotificationById(Long notificationId) {
        return notificationMapper.selectNotificationById(notificationId);
    }

    @Override
    public List<AiNotificationVO> selectNotificationList(AiNotification notification) {
        return notificationMapper.selectNotificationList(notification);
    }

    @Override
    public List<AiNotificationVO> selectByClassId(Long classId) {
        return notificationMapper.selectByClassId(classId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertDraft(AiNotification notification) {
        notification.setStatus("DRAFT");
        return notificationMapper.insertNotification(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int publish(Long notificationId) {
        AiNotificationVO existing = notificationMapper.selectNotificationById(notificationId);
        if (existing == null) {
            throw new ServiceException(AiEduErrorCode.NOTIFICATION_NOT_FOUND.getMessage());
        }
        AiNotification update = new AiNotification();
        update.setNotificationId(notificationId);
        update.setStatus("PUBLISHED");
        update.setPublishAt(new Date());
        return notificationMapper.updateNotification(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateNotification(AiNotification notification) {
        if (notificationMapper.selectNotificationById(notification.getNotificationId()) == null) {
            throw new ServiceException(AiEduErrorCode.NOTIFICATION_NOT_FOUND.getMessage());
        }
        return notificationMapper.updateNotification(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int archive(Long notificationId) {
        AiNotificationVO existing = notificationMapper.selectNotificationById(notificationId);
        if (existing == null) {
            throw new ServiceException(AiEduErrorCode.NOTIFICATION_NOT_FOUND.getMessage());
        }
        AiNotification update = new AiNotification();
        update.setNotificationId(notificationId);
        update.setStatus("ARCHIVED");
        return notificationMapper.updateNotification(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteNotificationById(Long notificationId) {
        if (notificationMapper.selectNotificationById(notificationId) == null) {
            throw new ServiceException(AiEduErrorCode.NOTIFICATION_NOT_FOUND.getMessage());
        }
        return notificationMapper.deleteNotificationById(notificationId);
    }
}
