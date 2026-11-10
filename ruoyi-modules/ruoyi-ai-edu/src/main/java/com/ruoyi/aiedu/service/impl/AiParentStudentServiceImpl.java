package com.ruoyi.aiedu.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.domain.ParentBindStatus;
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
    public List<AiParentStudent> selectMyChildren() {
        return parentStudentMapper.selectActiveChildren(requireCurrentUserId());
    }

    @Override
    public List<AiParentStudent> selectMyPending() {
        return parentStudentMapper.selectPendingForStudent(requireCurrentUserId());
    }

    @Override
    public List<AiParentStudent> selectClassPending() {
        return parentStudentMapper.selectPendingByTeacher(requireCurrentUserId());
    }

    /**
     * 家长提交绑定申请。
     * <p>设计要点：</p>
     * <ul>
     *   <li>申请人若本身是在班学生，直接拒绝，避免学生之间互相绑定后读取他人数据；</li>
     *   <li>学生必须存在且已加入至少一个班级，否则家长申请后也没有任何可看数据；</li>
     *   <li>曾经被拒绝的申请复用原行重置为待确认，避免唯一键冲突。</li>
     * </ul>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int apply(Long parentUserId, String studentPhone, String relation) {
        if (parentUserId == null) {
            throw new ServiceException(AiEduErrorCode.UNAUTHORIZED.getMessage());
        }
        if (!StringUtils.hasText(studentPhone)) {
            throw new ServiceException("请填写学生手机号");
        }
        List<AiClassMember> ownMemberships = classMemberMapper.selectActiveByStudentUserId(parentUserId);
        if (ownMemberships != null && !ownMemberships.isEmpty()) {
            throw new ServiceException("学生账号不能发起家长绑定");
        }
        Long studentUserId = parentStudentMapper.selectUserIdByPhone(studentPhone.trim());
        if (studentUserId == null || Objects.equals(studentUserId, parentUserId)) {
            throw new ServiceException(AiEduErrorCode.PARENT_STUDENT_NOT_FOUND.getMessage());
        }
        List<AiClassMember> memberships = classMemberMapper.selectActiveByStudentUserId(studentUserId);
        if (memberships == null || memberships.isEmpty()) {
            throw new ServiceException("该学生尚未加入任何班级");
        }

        AiParentStudent existing = parentStudentMapper.selectAnyByParentAndStudent(parentUserId, studentUserId);
        String operator = String.valueOf(parentUserId);
        if (existing != null) {
            Integer status = existing.getStatus();
            if (Objects.equals(ParentBindStatus.ACTIVE.getCode(), status)) {
                throw new ServiceException(AiEduErrorCode.PARENT_STUDENT_EXISTS.getMessage());
            }
            if (Objects.equals(ParentBindStatus.PENDING.getCode(), status)) {
                throw new ServiceException(AiEduErrorCode.PARENT_BIND_PENDING.getMessage());
            }
            return parentStudentMapper.updateStatus(existing.getId(), ParentBindStatus.PENDING.getCode(),
                    parentUserId, null, null, operator);
        }

        AiParentStudent record = new AiParentStudent();
        record.setParentUserId(parentUserId);
        record.setStudentUserId(studentUserId);
        record.setRelation(normalizeRelation(relation));
        record.setStatus(ParentBindStatus.PENDING.getCode());
        record.setApplyUserId(parentUserId);
        record.setCreateBy(operator);
        record.setCreateTime(new Date());
        return parentStudentMapper.insertParentStudent(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int confirm(Long userId, String username, Long id) {
        AiParentStudent relation = requirePendingRelation(userId, id);
        return parentStudentMapper.updateStatus(relation.getId(), ParentBindStatus.ACTIVE.getCode(),
                relation.getApplyUserId(), username, new Date(), username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int reject(Long userId, String username, Long id) {
        AiParentStudent relation = requirePendingRelation(userId, id);
        return parentStudentMapper.updateStatus(relation.getId(), ParentBindStatus.REJECTED.getCode(),
                relation.getApplyUserId(), username, new Date(), username);
    }

    /**
     * 绑定家长与学生。
     * <p>
     * 仅管理员或学生所在班级的教师可代绑，且学生必须是该班级在班成员。
     * 禁止家长自行绑定任意学生，避免越权读取他人课时/反馈。
     * 教师代绑视为已确认，直接生效；若已存在待确认申请则直接激活该申请。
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
        String username = SecurityUtils.getUsername();
        AiParentStudent existing = parentStudentMapper.selectAnyByParentAndStudent(
                record.getParentUserId(), record.getStudentUserId());
        if (existing != null) {
            if (Objects.equals(ParentBindStatus.ACTIVE.getCode(), existing.getStatus())) {
                throw new ServiceException(AiEduErrorCode.PARENT_STUDENT_EXISTS.getMessage());
            }
            return parentStudentMapper.updateStatus(existing.getId(), ParentBindStatus.ACTIVE.getCode(),
                    currentUserId, username, new Date(), username);
        }
        record.setRelation(normalizeRelation(record.getRelation()));
        record.setStatus(ParentBindStatus.ACTIVE.getCode());
        record.setApplyUserId(currentUserId);
        record.setConfirmBy(username);
        record.setConfirmTime(new Date());
        record.setCreateBy(String.valueOf(currentUserId));
        record.setCreateTime(new Date());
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
            throw new ServiceException(AiEduErrorCode.PARENT_BIND_NOT_FOUND.getMessage());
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
     * 读取待确认的申请并校验操作权限：学生本人、学生所在班级教师或管理员。
     */
    private AiParentStudent requirePendingRelation(Long userId, Long id) {
        if (userId == null) {
            throw new ServiceException(AiEduErrorCode.UNAUTHORIZED.getMessage());
        }
        AiParentStudent relation = parentStudentMapper.selectById(id);
        if (relation == null) {
            throw new ServiceException(AiEduErrorCode.PARENT_BIND_NOT_FOUND.getMessage());
        }
        if (!Objects.equals(ParentBindStatus.PENDING.getCode(), relation.getStatus())) {
            throw new ServiceException(AiEduErrorCode.PARENT_BIND_NOT_PENDING.getMessage());
        }
        boolean allowed = isAdmin(userId)
                || Objects.equals(userId, relation.getStudentUserId())
                || isTeacherOfStudentClass(userId, relation.getStudentUserId());
        if (!allowed) {
            throw new ServiceException(AiEduErrorCode.PARENT_BIND_DENIED.getMessage());
        }
        return relation;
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

    private String normalizeRelation(String relation) {
        if (!StringUtils.hasText(relation)) {
            return "家长";
        }
        String trimmed = relation.trim();
        return trimmed.length() > 16 ? trimmed.substring(0, 16) : trimmed;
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
        if (isTeacherOfStudentClass(currentUserId, studentUserId)) {
            return;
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
