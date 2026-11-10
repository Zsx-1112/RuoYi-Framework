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

    /**
     * 按考勤结果同步扣课/退课（幂等）。
     * <p>出勤/迟到扣课；缺勤/请假/早退不扣课，若之前已扣则退回。</p>
     *
     * @param studentUserId 学生ID
     * @param classId       班级ID
     * @param sessionId     课时ID
     * @param shouldConsume 是否应扣课
     * @param source        来源
     * @return 实际发生变更的行数（0 表示无需变更）
     */
    int syncLessonConsumption(Long studentUserId, Long classId, Long sessionId, boolean shouldConsume, String source);

    /**
     * 退还某节课产生的全部课时（取消课时）。
     *
     * @param sessionId 课时ID
     * @return 退还条数
     */
    int refundSessionConsumption(Long sessionId);

    boolean isClassTeacher(Long userId, Long classId);
}
