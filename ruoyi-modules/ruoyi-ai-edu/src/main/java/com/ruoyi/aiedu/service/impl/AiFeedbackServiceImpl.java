package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiFeedback;
import com.ruoyi.aiedu.domain.vo.AiFeedbackVO;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiFeedbackMapper;
import com.ruoyi.aiedu.service.IAiFeedbackService;
import com.ruoyi.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class AiFeedbackServiceImpl implements IAiFeedbackService {

    private final AiFeedbackMapper feedbackMapper;

    private final AiClassMapper classMapper;

    public AiFeedbackServiceImpl(AiFeedbackMapper feedbackMapper, AiClassMapper classMapper) {
        this.feedbackMapper = feedbackMapper;
        this.classMapper = classMapper;
    }

    /**
     * 校验操作人对反馈记录的所有权：班级教师可回复/关闭/删除，家长可关闭自己提交的反馈。
     *
     * @param feedbackId     反馈ID
     * @param operatorUserId 操作人用户ID
     * @return 反馈记录
     * @throws ServiceException 如果反馈不存在或无权操作
     */
    private AiFeedback requireOwnedFeedback(Long feedbackId, Long operatorUserId) {
        AiFeedback existing = feedbackMapper.selectFeedbackById(feedbackId);
        if (existing == null) {
            throw new ServiceException(AiEduErrorCode.FEEDBACK_NOT_FOUND.getMessage());
        }
        if (isClassTeacher(existing.getClassId(), operatorUserId)) {
            return existing;
        }
        if (Objects.equals(existing.getParentUserId(), operatorUserId)) {
            return existing;
        }
        throw new ServiceException(AiEduErrorCode.FEEDBACK_ACCESS_DENIED.getMessage());
    }

    /**
     * 判断用户是否为指定班级的教师。
     *
     * @param classId 班级ID
     * @param userId  用户ID
     * @return 是班级教师返回 true
     */
    private boolean isClassTeacher(Long classId, Long userId) {
        if (classId == null || userId == null) {
            return false;
        }
        AiClass cls = classMapper.selectByClassId(classId);
        return cls != null && userId.equals(cls.getTeacherUserId());
    }

    @Override
    public AiFeedbackVO selectFeedbackById(Long feedbackId) {
        AiFeedbackVO vo = feedbackMapper.selectFeedbackById(feedbackId);
        if (vo == null) {
            throw new ServiceException(AiEduErrorCode.FEEDBACK_NOT_FOUND.getMessage());
        }
        return vo;
    }

    @Override
    public List<AiFeedbackVO> selectFeedbackList(AiFeedback feedback) {
        return feedbackMapper.selectFeedbackList(feedback);
    }

    @Override
    public List<AiFeedbackVO> selectByClassId(Long classId) {
        return feedbackMapper.selectByClassId(classId);
    }

    @Override
    public List<AiFeedbackVO> selectByParent(Long parentUserId) {
        return feedbackMapper.selectByParent(parentUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submitFeedback(AiFeedback feedback) {
        feedback.setStatus("PENDING");
        return feedbackMapper.insertFeedback(feedback);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int replyFeedback(Long feedbackId, Long teacherUserId, String replyContent) {
        AiFeedback existing = requireOwnedFeedback(feedbackId, teacherUserId);
        if (!isClassTeacher(existing.getClassId(), teacherUserId)) {
            throw new ServiceException(AiEduErrorCode.FEEDBACK_ACCESS_DENIED.getMessage());
        }
        AiFeedback update = new AiFeedback();
        update.setFeedbackId(feedbackId);
        update.setStatus("RESOLVED");
        update.setReplyContent(replyContent);
        update.setRepliedAt(new Date());
        update.setRepliedBy(teacherUserId);
        return feedbackMapper.updateFeedback(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int closeFeedback(Long feedbackId, Long operatorUserId) {
        requireOwnedFeedback(feedbackId, operatorUserId);
        AiFeedback update = new AiFeedback();
        update.setFeedbackId(feedbackId);
        update.setStatus("CLOSED");
        return feedbackMapper.updateFeedback(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteFeedbackById(Long feedbackId, Long operatorUserId) {
        requireOwnedFeedback(feedbackId, operatorUserId);
        return feedbackMapper.deleteFeedbackById(feedbackId);
    }
}
