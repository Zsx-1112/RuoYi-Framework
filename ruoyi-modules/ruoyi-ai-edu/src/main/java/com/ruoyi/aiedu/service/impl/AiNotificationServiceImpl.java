package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiNotification;
import com.ruoyi.aiedu.domain.vo.AiNotificationVO;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiNotificationMapper;
import com.ruoyi.aiedu.service.IAiNotificationService;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class AiNotificationServiceImpl implements IAiNotificationService {

    private final AiNotificationMapper notificationMapper;
    private final AiClassMapper classMapper;

    public AiNotificationServiceImpl(AiNotificationMapper notificationMapper, AiClassMapper classMapper) {
        this.notificationMapper = notificationMapper;
        this.classMapper = classMapper;
    }

    @Override
    public AiNotificationVO selectNotificationById(Long notificationId) {
        AiNotificationVO vo;
        Long currentUserId = requireCurrentUserId();
        if (isAdmin(currentUserId)) {
            vo = notificationMapper.selectNotificationById(notificationId);
        } else {
            vo = notificationMapper.selectVisibleById(notificationId, currentUserId);
        }
        if (vo == null) {
            throw new ServiceException(AiEduErrorCode.NOTIFICATION_NOT_FOUND.getMessage());
        }
        return vo;
    }

    @Override
    public List<AiNotificationVO> selectNotificationList(AiNotification notification) {
        Long currentUserId = requireCurrentUserId();
        if (!isAdmin(currentUserId)) {
            notification.setScopeUserId(currentUserId);
        }
        return notificationMapper.selectNotificationList(notification);
    }

    @Override
    public List<AiNotificationVO> selectByClassId(Long classId, Long scopeUserId) {
        Long currentUserId = requireCurrentUserId();
        Long scope = isAdmin(currentUserId) ? scopeUserId : currentUserId;
        return notificationMapper.selectByClassId(classId, scope);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertDraft(AiNotification notification) {
        Long currentUserId = requireCurrentUserId();
        requireClassTeacher(currentUserId, notification.getClassId());
        notification.setTeacherUserId(currentUserId);
        notification.setStatus("DRAFT");
        notification.setCreateBy(String.valueOf(currentUserId));
        notification.setCreateTime(new Date());
        return notificationMapper.insertNotification(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int publish(Long notificationId) {
        requireEditable(notificationId, requireCurrentUserId());
        AiNotification update = new AiNotification();
        update.setNotificationId(notificationId);
        update.setStatus("PUBLISHED");
        update.setPublishAt(new Date());
        update.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        return notificationMapper.updateNotification(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateNotification(AiNotification notification) {
        Long currentUserId = requireCurrentUserId();
        AiNotificationVO existing = requireEditable(notification.getNotificationId(), currentUserId);
        if (notification.getClassId() != null
                && !Objects.equals(notification.getClassId(), existing.getClassId())) {
            requireClassTeacher(currentUserId, notification.getClassId());
        }
        notification.setUpdateBy(String.valueOf(currentUserId));
        return notificationMapper.updateNotification(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int archive(Long notificationId) {
        Long currentUserId = requireCurrentUserId();
        requireEditable(notificationId, currentUserId);
        AiNotification update = new AiNotification();
        update.setNotificationId(notificationId);
        update.setStatus("ARCHIVED");
        update.setUpdateBy(String.valueOf(currentUserId));
        return notificationMapper.updateNotification(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteNotificationById(Long notificationId) {
        requireEditable(notificationId, requireCurrentUserId());
        return notificationMapper.deleteNotificationById(notificationId);
    }

    @Override
    public List<AiNotificationVO> selectMyNotifications(Long userId, boolean unreadOnly) {
        return notificationMapper.selectMyNotifications(requireUserId(userId), unreadOnly);
    }

    @Override
    public int countMyUnread(Long userId) {
        return notificationMapper.countMyUnread(requireUserId(userId));
    }

    @Override
    public AiNotificationVO selectMyNotificationDetail(Long userId, Long notificationId) {
        AiNotificationVO vo = notificationMapper.selectMyNotificationById(notificationId, requireUserId(userId));
        if (vo == null) {
            throw new ServiceException(AiEduErrorCode.NOTIFICATION_NOT_FOUND.getMessage());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int markRead(Long userId, Long notificationId) {
        Long currentUserId = requireUserId(userId);
        // 只有自己可见（已发布且在班/为该班家长）的通知才允许写已读，防止伪造 notificationId
        if (notificationMapper.selectMyNotificationById(notificationId, currentUserId) == null) {
            throw new ServiceException(AiEduErrorCode.NOTIFICATION_NOT_FOUND.getMessage());
        }
        return notificationMapper.markRead(notificationId, currentUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int markAllRead(Long userId) {
        return notificationMapper.markAllRead(requireUserId(userId));
    }

    private Long requireUserId(Long userId) {
        if (userId == null) {
            throw new ServiceException(AiEduErrorCode.UNAUTHORIZED.getMessage());
        }
        return userId;
    }

    /**
     * 校验通知存在，且当前用户是发布教师或管理员。
     */
    private AiNotificationVO requireEditable(Long notificationId, Long currentUserId) {
        AiNotificationVO existing = notificationMapper.selectNotificationById(notificationId);
        if (existing == null) {
            throw new ServiceException(AiEduErrorCode.NOTIFICATION_NOT_FOUND.getMessage());
        }
        if (!isAdmin(currentUserId) && !Objects.equals(existing.getTeacherUserId(), currentUserId)) {
            throw new ServiceException("无权操作该通知");
        }
        return existing;
    }

    private void requireClassTeacher(Long currentUserId, Long classId) {
        if (classId == null) {
            throw new ServiceException(AiEduErrorCode.CLASS_NOT_FOUND.getMessage());
        }
        AiClass clazz = classMapper.selectByClassId(classId);
        if (clazz == null) {
            throw new ServiceException(AiEduErrorCode.CLASS_NOT_FOUND.getMessage());
        }
        if (!isAdmin(currentUserId) && !currentUserId.equals(clazz.getTeacherUserId())) {
            throw new ServiceException(AiEduErrorCode.CLASS_ACCESS_DENIED.getMessage());
        }
    }

    private Long requireCurrentUserId() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(AiEduErrorCode.UNAUTHORIZED.getMessage());
        }
        return userId;
    }

    private boolean isAdmin(Long userId) {
        return UserConstants.isAdmin(userId);
    }
}
