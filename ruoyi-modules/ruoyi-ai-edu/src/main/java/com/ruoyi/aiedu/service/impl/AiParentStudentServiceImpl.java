package com.ruoyi.aiedu.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.service.IAiParentStudentService;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.security.utils.SecurityUtils;

@Service
public class AiParentStudentServiceImpl implements IAiParentStudentService {

    private final AiParentStudentMapper parentStudentMapper;
    private final AiClassMapper classMapper;
    private final AiClassMemberMapper classMemberMapper;

    public AiParentStudentServiceImpl(AiParentStudentMapper parentStudentMapper,
                                      AiClassMapper classMapper,
                                      AiClassMemberMapper classMemberMapper) {
        this.parentStudentMapper = parentStudentMapper;
        this.classMapper = classMapper;
        this.classMemberMapper = classMemberMapper;
    }

    @Override
    public List<AiParentStudent> selectByParent(Long parentUserId) {
        Long currentUserId = requireCurrentUserId();
        requireSelfOrAdmin(currentUserId, parentUserId);
        return parentStudentMapper.selectByParent(parentUserId);
    }

    @Override
    public List<AiParentStudent> selectByStudent(Long studentUserId) {
        requireStudentAccess(requireCurrentUserId(), studentUserId);
        return parentStudentMapper.selectByStudent(studentUserId);
    }

    @Override
    public List<AiParentStudent> selectByClassId(Long classId) {
        requireClassTeacher(requireCurrentUserId(), classId);
        return parentStudentMapper.selectByClassId(classId);
    }

    @Override
    public List<Long> selectParentIdsByStudent(Long studentUserId) {
        requireStudentAccess(requireCurrentUserId(), studentUserId);
        return parentStudentMapper.selectParentIdsByStudent(studentUserId);
    }

    /**
     * 绑定家长与学生。
     * <p>
     * 仅管理员或学生所在班级的教师可绑定，且学生必须是该班级在班成员。
     * 禁止家长自行绑定任意学生，避免越权读取他人课时/反馈。
     * </p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int bindRelation(AiParentStudent record) {
        Long currentUserId = requireCurrentUserId();
        if (record.getParentUserId() == null || record.getStudentUserId() == null) {
            throw new ServiceException("家长和学生不能为空");
        }
        if (Objects.equals(record.getParentUserId(), record.getStudentUserId())) {
            throw new ServiceException("家长和学生不能是同一用户");
        }
        if (!isAdmin(currentUserId)) {
            if (record.getClassId() == null) {
                throw new ServiceException("请指定学生所在班级");
            }
            requireClassTeacher(currentUserId, record.getClassId());
        }
        if (record.getClassId() != null) {
            AiClassMember member = classMemberMapper.selectByClassAndStudent(
                    record.getClassId(), record.getStudentUserId());
            if (member == null || member.getStatus() == null
                    || member.getStatus().intValue() != 1) {
                throw new ServiceException("学生不在此班级中");
            }
        }
        if (parentStudentMapper.countSysUser(record.getParentUserId()) == 0
                || parentStudentMapper.countSysUser(record.getStudentUserId()) == 0) {
            throw new ServiceException("家长或学生用户不存在");
        }
        AiParentStudent existing = parentStudentMapper.selectByParentAndStudent(
                record.getParentUserId(), record.getStudentUserId());
        if (existing != null) {
            throw new ServiceException(AiEduErrorCode.PARENT_STUDENT_EXISTS.getMessage());
        }
        record.setCreateBy(String.valueOf(currentUserId));
        record.setCreateTime(new java.util.Date());
        return parentStudentMapper.insertParentStudent(record);
    }

    /**
     * 解绑家长与学生：仅家长本人、管理员或学生所在班级教师可操作。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int unbindRelation(Long id) {
        Long currentUserId = requireCurrentUserId();
        AiParentStudent relation = parentStudentMapper.selectById(id);
        if (relation == null) {
            throw new ServiceException(AiEduErrorCode.PARENT_NOT_FOUND.getMessage());
        }
        boolean allowed = isAdmin(currentUserId)
                || Objects.equals(currentUserId, relation.getParentUserId())
                || isTeacherOfStudentClass(currentUserId, relation.getStudentUserId());
        if (!allowed) {
            throw new ServiceException(AiEduErrorCode.PARENT_NOT_FOUND.getMessage());
        }
        return parentStudentMapper.deleteParentStudent(id);
    }

    /**
     * 判断用户是否为该学生任一在班班级的教师。
     */
    private boolean isTeacherOfStudentClass(Long userId, Long studentUserId) {
        if (userId == null || studentUserId == null) {
            return false;
        }
        List<AiClassMember> memberships = classMemberMapper.selectActiveByStudentUserId(studentUserId);
        if (memberships == null) {
            return false;
        }
        for (AiClassMember membership : memberships) {
            AiClass clazz = classMapper.selectByClassId(membership.getClassId());
            if (clazz != null && userId.equals(clazz.getTeacherUserId())) {
                return true;
            }
        }
        return false;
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

    private void requireSelfOrAdmin(Long currentUserId, Long targetUserId) {
        if (!isAdmin(currentUserId) && !currentUserId.equals(targetUserId)) {
            throw new ServiceException(AiEduErrorCode.PARENT_NOT_FOUND.getMessage());
        }
    }

    private void requireStudentAccess(Long currentUserId, Long studentUserId) {
        if (isAdmin(currentUserId) || currentUserId.equals(studentUserId)) {
            return;
        }
        if (parentStudentMapper.selectByParentAndStudent(currentUserId, studentUserId) != null) {
            return;
        }
        List<AiClassMember> memberships = classMemberMapper.selectActiveByStudentUserId(studentUserId);
        if (memberships != null) {
            for (AiClassMember membership : memberships) {
                AiClass clazz = classMapper.selectByClassId(membership.getClassId());
                if (clazz != null && currentUserId.equals(clazz.getTeacherUserId())) {
                    return;
                }
            }
        }
        throw new ServiceException(AiEduErrorCode.PARENT_NOT_FOUND.getMessage());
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
}
