package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiConsumption;
import com.ruoyi.aiedu.domain.vo.AiStudentConsumptionVO;

import java.util.List;

public interface IAiConsumptionService {
    AiStudentConsumptionVO selectStudentConsumption(Long studentUserId, Long classId);

    List<AiConsumption> selectConsumptionList(AiConsumption consumption);

    int deductLesson(Long studentUserId, Long classId, Long sessionId, String source);

    /**
     * 退还一节课时。
     *
     * @param consumptionId 消耗记录ID
     * @param operatorUserId 操作人用户ID
     * @param operatorIsAdmin 操作人是否为管理员
     * @return 影响行数
     */
    int refundLesson(Long consumptionId, Long operatorUserId, boolean operatorIsAdmin);

    boolean isClassTeacher(Long userId, Long classId);
}
