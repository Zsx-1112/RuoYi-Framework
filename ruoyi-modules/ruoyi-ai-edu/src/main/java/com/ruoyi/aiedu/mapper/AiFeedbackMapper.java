package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiFeedback;
import com.ruoyi.aiedu.domain.vo.AiFeedbackVO;

import java.util.List;

public interface AiFeedbackMapper {
    AiFeedbackVO selectFeedbackById(Long feedbackId);

    List<AiFeedbackVO> selectFeedbackList(AiFeedback feedback);

    List<AiFeedbackVO> selectByClassId(Long classId);

    List<AiFeedbackVO> selectByParent(Long parentUserId);

    List<AiFeedbackVO> selectByStudent(Long studentUserId);

    int insertFeedback(AiFeedback feedback);

    int updateFeedback(AiFeedback feedback);

    int deleteFeedbackById(Long feedbackId);
}
