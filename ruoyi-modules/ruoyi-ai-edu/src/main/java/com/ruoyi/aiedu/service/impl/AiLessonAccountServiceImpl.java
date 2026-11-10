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

        AiClassMember member = classMemberMapper.selectByClassAndStudent(classId, studentUserId);
        if (member == null || member.getStatus() == null
                || member.getStatus().intValue() != MEMBER_STATUS_ACTIVE) {
            throw new ServiceException("该学生不在此班级中");
        }

        int beforeTotal = safe(member.getTotalLessons());
        int beforeUsed = safe(member.getUsedLessons());
        int beforeRemain = safe(member.getRemainLessons());
        if (beforeTotal + changeLessons < beforeUsed || beforeRemain + changeLessons < 0) {
            throw new ServiceException("课时调整后余额不能为负，且总课时不能低于已用课时");
        }

        String operator = String.valueOf(operatorUserId);
        int rows = classMemberMapper.adjustLessonAtomic(classId, studentUserId, changeLessons, operator);
        if (rows == 0) {
            throw new ServiceException("课时调整失败，请确认学生仍在班级中且课时充足");
        }

        AiLessonAdjustLog log = new AiLessonAdjustLog();
        log.setClassId(classId);
        log.setStudentUserId(studentUserId);
        log.setChangeLessons(changeLessons);
        log.setBeforeTotal(beforeTotal);
        log.setBeforeUsed(beforeUsed);
        log.setBeforeRemain(beforeRemain);
        log.setAfterTotal(beforeTotal + changeLessons);
        log.setAfterUsed(beforeUsed);
        log.setAfterRemain(beforeRemain + changeLessons);
        log.setChangeType(beforeTotal == 0 && beforeUsed == 0 && changeLessons > 0 ? "INIT" : "ADJUST");
        log.setRemark(remark == null ? "" : remark.trim());
        log.setOperatorId(operatorUserId);
        lessonLogMapper.insertLog(log);
        return rows;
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
