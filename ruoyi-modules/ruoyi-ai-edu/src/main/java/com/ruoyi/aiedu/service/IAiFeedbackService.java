package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiFeedback;
import com.ruoyi.aiedu.domain.vo.AiFeedbackVO;

import java.util.List;

public interface IAiFeedbackService {
    AiFeedbackVO selectFeedbackById(Long feedbackId);

    List<AiFeedbackVO> selectFeedbackList(AiFeedback feedback);

    List<AiFeedbackVO> selectByClassId(Long classId);

    List<AiFeedbackVO> selectByParent(Long parentUserId);

    int submitFeedback(AiFeedback feedback);

    int replyFeedback(Long feedbackId, Long teacherUserId, String replyContent);

    int closeFeedback(Long feedbackId, Long operatorUserId);

    int deleteFeedbackById(Long feedbackId, Long operatorUserId);
}
