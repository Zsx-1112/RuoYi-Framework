package com.ruoyi.aiedu.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiLessonAdjustLog;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiLessonAdjustLogMapper;
import com.ruoyi.aiedu.service.IAiLessonAccountService;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 班级课时账户服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiLessonAccountServiceImpl implements IAiLessonAccountService {

    private static final int MEMBER_STATUS_ACTIVE = 1;
    /** 系统/交易驱动变更的操作人ID（流水表为 bigint，无人可关联时记 0） */
    private static final Long SYSTEM_OPERATOR_ID = 0L;

    private final AiClassMemberMapper classMemberMapper;
    private final AiClassMapper classMapper;
    private final AiLessonAdjustLogMapper lessonLogMapper;

    public AiLessonAccountServiceImpl(AiClassMemberMapper classMemberMapper,
                                      AiClassMapper classMapper,
                                      AiLessonAdjustLogMapper lessonLogMapper) {
        this.classMemberMapper = classMemberMapper;
        this.classMapper = classMapper;
        this.lessonLogMapper = lessonLogMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int adjustLesson(Long classId, Long studentUserId, Integer changeLessons, String remark,
                            Long operatorUserId) {
        if (classId == null || studentUserId == null) {
            throw new ServiceException("班级和学生不能为空");
        }
        if (changeLessons == null || changeLessons == 0) {
            throw new ServiceException("调整课时不能为 0");
        }
        requireClassTeacherOrAdmin(operatorUserId, classId);

        AiClassMember member = requireActiveMember(classId, studentUserId);
        int beforeTotal = safe(member.getTotalLessons());
        int beforeUsed = safe(member.getUsedLessons());
        // 首次充值时把流水标记为 INIT，便于对账时区分「开户」与「后续调整」
        String changeType = beforeTotal == 0 && beforeUsed == 0 && changeLessons > 0 ? "INIT" : "ADJUST";
        return doAdjust(member, changeLessons, changeType, remark, String.valueOf(operatorUserId), operatorUserId,
                false);
    }

    /**
     * 交易驱动的课时变更。
     *
     * <p>支付成功时按订单加课时、退款时按订单回冲。调用方已经完成订单与权限校验，
     * 这里只保证余额约束：回冲不能把剩余课时扣成负数（课时已被消耗时由调用方
     * 决定是拒绝退款还是记录告警）。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int applyTradeAdjust(Long classId, Long studentUserId, Integer changeLessons, String changeType,
                                String remark, String operator) {
        if (classId == null || studentUserId == null) {
            throw new ServiceException("班级和学生不能为空");
        }
        if (changeLessons == null || changeLessons == 0) {
            throw new ServiceException("课时变更数不能为 0");
        }
        AiClassMember member = requireMemberRow(classId, studentUserId);
        String updateBy = operator == null || operator.isBlank() ? "system" : operator;
        return doAdjust(member, changeLessons, changeType, remark, updateBy, SYSTEM_OPERATOR_ID, true);
    }

    @Override
    public AiClassMember selectMember(Long classId, Long studentUserId) {
        if (classId == null || studentUserId == null) {
            return null;
        }
        return classMemberMapper.selectByClassAndStudent(classId, studentUserId);
    }

    @Override
    public List<AiLessonAdjustLog> selectLogs(Long classId, Long studentUserId, Long operatorUserId) {
        if (classId == null || studentUserId == null) {
            throw new ServiceException("班级和学生不能为空");
        }
        boolean admin = UserConstants.isAdmin(operatorUserId);
        boolean self = Objects.equals(studentUserId, operatorUserId);
        if (!admin && !self && !isClassTeacher(operatorUserId, classId)) {
            throw new ServiceException(AiEduErrorCode.CLASS_ACCESS_DENIED.getMessage());
        }
        return lessonLogMapper.selectLogs(classId, studentUserId);
    }

    /**
     * 读取仍在班的学生成员记录。
     *
     * @throws ServiceException 学生不在班
     */
    private AiClassMember requireActiveMember(Long classId, Long studentUserId) {
        AiClassMember member = classMemberMapper.selectByClassAndStudent(classId, studentUserId);
        if (member == null || member.getStatus() == null
                || member.getStatus().intValue() != MEMBER_STATUS_ACTIVE) {
            throw new ServiceException("该学生不在此班级中");
        }
        return member;
    }

    /**
     * 读取成员记录（不校验是否仍在班），交易驱动的课时变更使用。
     *
     * <p>学生下单后、支付前退出班级时，成员记录仍在但 status=0；
     * 钱已经收了，课时必须如实入账，因此这里只要求成员记录存在。</p>
     *
     * @throws ServiceException 成员记录不存在
     */
    private AiClassMember requireMemberRow(Long classId, Long studentUserId) {
        AiClassMember member = classMemberMapper.selectByClassAndStudent(classId, studentUserId);
        if (member == null) {
            throw new ServiceException("该学生从未加入此班级，无法入账课时");
        }
        return member;
    }

    /**
     * 执行原子调整并写课时流水。
     *
     * @param member        调整前的成员快照
     * @param changeLessons 变更课时（正数入账，负数扣减）
     * @param changeType    流水类型
     * @param remark        备注
     * @param updateBy      更新人账号
     * @param operatorId    操作人ID（用于流水）
     * @param trade         true 为交易驱动（不校验在班状态）
     * @return 影响行数
     */
    private int doAdjust(AiClassMember member, int changeLessons, String changeType, String remark,
                         String updateBy, Long operatorId, boolean trade) {
        int beforeTotal = safe(member.getTotalLessons());
        int beforeUsed = safe(member.getUsedLessons());
        int beforeRemain = safe(member.getRemainLessons());
        if (beforeTotal + changeLessons < beforeUsed || beforeRemain + changeLessons < 0) {
            throw new ServiceException("课时调整后余额不能为负，且总课时不能低于已用课时");
        }

        int rows = trade
                ? classMemberMapper.tradeAdjustAtomic(member.getClassId(), member.getStudentUserId(),
                        changeLessons, updateBy)
                : classMemberMapper.adjustLessonAtomic(member.getClassId(), member.getStudentUserId(),
                        changeLessons, updateBy);
        if (rows == 0) {
            throw new ServiceException("课时调整失败，请确认学生仍在班级中且课时充足");
        }

        AiLessonAdjustLog log = new AiLessonAdjustLog();
        log.setClassId(member.getClassId());
        log.setStudentUserId(member.getStudentUserId());
        log.setChangeLessons(changeLessons);
        log.setBeforeTotal(beforeTotal);
        log.setBeforeUsed(beforeUsed);
        log.setBeforeRemain(beforeRemain);
        log.setAfterTotal(beforeTotal + changeLessons);
        log.setAfterUsed(beforeUsed);
        log.setAfterRemain(beforeRemain + changeLessons);
        log.setChangeType(changeType);
        log.setRemark(remark == null ? "" : remark.trim());
        log.setOperatorId(operatorId);
        lessonLogMapper.insertLog(log);
        return rows;
    }

    private void requireClassTeacherOrAdmin(Long operatorUserId, Long classId) {
        if (UserConstants.isAdmin(operatorUserId) || isClassTeacher(operatorUserId, classId)) {
            return;
        }
        throw new ServiceException(AiEduErrorCode.CLASS_ACCESS_DENIED.getMessage());
    }

    private boolean isClassTeacher(Long userId, Long classId) {
        if (userId == null || classId == null) {
            return false;
        }
        AiClass clazz = classMapper.selectByClassId(classId);
        return clazz != null && userId.equals(clazz.getTeacherUserId());
    }

    private int safe(Integer value) {
        return value == null ? 0 : value;
    }
}
