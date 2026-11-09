package com.ruoyi.aiedu.service.impl;

import java.util.List;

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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int bindRelation(AiParentStudent record) {
        Long currentUserId = requireCurrentUserId();
        requireSelfOrAdmin(currentUserId, record.getParentUserId());
        AiParentStudent existing = parentStudentMapper.selectByParentAndStudent(
                record.getParentUserId(), record.getStudentUserId());
        if (existing != null) {
            throw new ServiceException(AiEduErrorCode.PARENT_STUDENT_EXISTS.getMessage());
        }
        return parentStudentMapper.insertParentStudent(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int unbindRelation(Long id) {
        Long currentUserId = requireCurrentUserId();
        AiParentStudent relation = parentStudentMapper.selectById(id);
        if (relation == null) {
            throw new ServiceException(AiEduErrorCode.PARENT_NOT_FOUND.getMessage());
        }
        requireSelfOrAdmin(currentUserId, relation.getParentUserId());
        return parentStudentMapper.deleteParentStudent(id);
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
