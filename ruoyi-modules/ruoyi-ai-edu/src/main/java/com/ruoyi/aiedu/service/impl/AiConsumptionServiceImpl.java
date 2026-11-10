package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiConsumption;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;
import com.ruoyi.aiedu.domain.vo.AiStudentConsumptionVO;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.mapper.AiConsumptionMapper;
import com.ruoyi.aiedu.service.IAiConsumptionService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class AiConsumptionServiceImpl implements IAiConsumptionService {

    private final AiConsumptionMapper consumptionMapper;
    private final AiClassMemberMapper classMemberMapper;
    private final AiClassMapper classMapper;
    private final AiClassSessionMapper classSessionMapper;

    public AiConsumptionServiceImpl(AiConsumptionMapper consumptionMapper,
                                    AiClassMemberMapper classMemberMapper,
                                    AiClassMapper classMapper,
                                    AiClassSessionMapper classSessionMapper) {
        this.consumptionMapper = consumptionMapper;
        this.classMemberMapper = classMemberMapper;
        this.classMapper = classMapper;
        this.classSessionMapper = classSessionMapper;
    }

    /**
     * 查询学生在班级中的课时消耗统计（总课时、已用、剩余）及明细记录。
     *
     * @param studentUserId 学生用户ID
     * @param classId       班级ID
     * @return 学生课时消耗视图对象
     */
    @Override
    public AiStudentConsumptionVO selectStudentConsumption(Long studentUserId, Long classId) {
        Map<String, Object> stats = classMemberMapper.selectMemberStats(studentUserId, classId);
        List<AiConsumption> records = consumptionMapper.selectByStudentAndClass(studentUserId, classId);
        AiStudentConsumptionVO vo = new AiStudentConsumptionVO();
        vo.setStudentUserId(studentUserId);
        vo.setTotalLessons(stats != null ? ((Number) stats.getOrDefault("total_lessons", 0)).intValue() : 0);
        vo.setUsedLessons(stats != null ? ((Number) stats.getOrDefault("used_lessons", 0)).intValue() : 0);
        vo.setRemainLessons(stats != null ? ((Number) stats.getOrDefault("remain_lessons", 0)).intValue() : 0);
        vo.setRecords(records);
        return vo;
    }

    /**
     * 条件查询课时消耗记录列表。
     *
     * @param consumption 查询条件
     * @return 课时消耗记录列表
     */
    @Override
    public List<AiConsumption> selectConsumptionList(AiConsumption consumption) {
        return consumptionMapper.selectConsumptionList(consumption);
    }

    /**
     * 判断指定用户是否为该班级的教师。
     *
     * @param userId  用户ID
     * @param classId 班级ID
     * @return true 为用户是该班级教师；false 否则
     */
    @Override
    public boolean isClassTeacher(Long userId, Long classId) {
        if (userId == null || classId == null) {
            return false;
        }
        AiClass clazz = classMapper.selectByClassId(classId);
        return clazz != null && Objects.equals(clazz.getTeacherUserId(), userId);
    }

    /**
     * 扣除学生一节课时。
     * <p>
     * 幂等：同一学生在同一课时上只扣一次，重复调用直接返回成功且不重复扣减。
     * 同时校验课时归属班级、学生为该班在册成员。
     *
     * @param studentUserId 学生用户ID
     * @param classId       班级ID
     * @param sessionId     课时ID
     * @param source        消耗来源
     * @return 影响行数
     * @throws ServiceException 课时/成员关系非法或剩余课时不足
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deductLesson(Long studentUserId, Long classId, Long sessionId, String source) {
        // 幂等预检：同一学生同一课时已扣过则直接视为成功
        if (sessionId != null
                && consumptionMapper.selectByStudentAndSession(studentUserId, sessionId) != null) {
            return 1;
        }
        // 课时必须存在且属于该班级，防止跨班级伪造 sessionId
        if (sessionId != null) {
            AiClassSessionVO session = classSessionMapper.selectSessionById(sessionId);
            if (session == null || !Objects.equals(session.getClassId(), classId)) {
                throw new ServiceException("课时不存在或不属于该班级");
            }
        }
        // 学生必须为该班在册（active）成员
        var member = classMemberMapper.selectByClassAndStudent(classId, studentUserId);
        if (member == null || member.getStatus() == null || member.getStatus().intValue() != 1) {
            throw new ServiceException("该学生不在此班级中");
        }
        Map<String, Object> stats = classMemberMapper.selectMemberStats(studentUserId, classId);
        int remain = stats != null ? ((Number) stats.getOrDefault("remain_lessons", 0)).intValue() : 0;
        if (remain <= 0) {
            throw new ServiceException(AiEduErrorCode.CONSUMPTION_INSUFFICIENT.getMessage());
        }
        AiConsumption consumption = new AiConsumption();
        consumption.setStudentUserId(studentUserId);
        consumption.setClassId(classId);
        consumption.setSessionId(sessionId);
        consumption.setConsumedAt(new Date());
        consumption.setSource(source);
        int result;
        try {
            result = consumptionMapper.insertConsumption(consumption);
            int rows = classMemberMapper.deductLessonAtomic(studentUserId, classId);
            if (rows == 0) {
                throw new ServiceException(AiEduErrorCode.CONSUMPTION_INSUFFICIENT.getMessage());
            }
        } catch (DuplicateKeyException e) {
            // 唯一键 uk_student_session 兜底并发重复扣减：视为已扣，幂等返回成功
            return 1;
        }
        return result;
    }

    /**
     * 按考勤结果同步扣课/退课（幂等）。
     *
     * @param studentUserId 学生ID
     * @param classId       班级ID
     * @param sessionId     课时ID
     * @param shouldConsume 是否应扣课
     * @param source        来源
     * @return 实际发生变更的行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int syncLessonConsumption(Long studentUserId, Long classId, Long sessionId, boolean shouldConsume,
                                     String source) {
        AiConsumption existing = sessionId == null ? null
                : consumptionMapper.selectByStudentAndSession(studentUserId, sessionId);
        if (shouldConsume) {
            // 已扣过则保持幂等，不重复扣减
            return existing == null ? deductLesson(studentUserId, classId, sessionId, source) : 0;
        }
        if (existing == null) {
            return 0;
        }
        int rows = classMemberMapper.refundLessonAtomic(studentUserId, classId);
        if (rows == 0) {
            throw new ServiceException(AiEduErrorCode.CONSUMPTION_RESTORE_FAILED.getMessage());
        }
        consumptionMapper.deleteConsumptionById(existing.getConsumptionId());
        return rows;
    }

    /**
     * 退还某节课产生的全部课时（取消课时）。
     *
     * @param sessionId 课时ID
     * @return 退还条数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refundSessionConsumption(Long sessionId) {
        if (sessionId == null) {
            return 0;
        }
        List<AiConsumption> records = consumptionMapper.selectBySessionId(sessionId);
        int count = 0;
        for (AiConsumption record : records) {
            int rows = classMemberMapper.refundLessonAtomic(record.getStudentUserId(), record.getClassId());
            if (rows > 0) {
                consumptionMapper.deleteConsumptionById(record.getConsumptionId());
                count += rows;
            }
        }
        return count;
    }

    /**
     * 退还一节课时（删除消耗记录并恢复课时数）。
     * <p>
     * 仅班级教师或管理员可执行，避免任意用户遍历 ID 刷课时。
     *
     * @param consumptionId  消耗记录ID
     * @param operatorUserId 操作人用户ID
     * @param operatorIsAdmin 操作人是否为管理员
     * @return 影响行数
     * @throws ServiceException 消耗记录不存在或无权限
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refundLesson(Long consumptionId, Long operatorUserId, boolean operatorIsAdmin) {
        AiConsumption consumption = consumptionMapper.selectConsumptionById(consumptionId);
        if (consumption == null) {
            throw new ServiceException(AiEduErrorCode.CONSUMPTION_NOT_FOUND.getMessage());
        }
        if (!operatorIsAdmin && !isClassTeacher(operatorUserId, consumption.getClassId())) {
            throw new ServiceException("无权操作该班级的扣课");
        }
        int rows = classMemberMapper.refundLessonAtomic(consumption.getStudentUserId(), consumption.getClassId());
        if (rows == 0) {
            throw new ServiceException(AiEduErrorCode.CONSUMPTION_RESTORE_FAILED.getMessage());
        }
        consumptionMapper.deleteConsumptionById(consumptionId);
        return 1;
    }
}
