package com.ruoyi.aiedu.service.impl;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.domain.dto.AiClassCreateDTO;
import com.ruoyi.aiedu.domain.dto.AiClassJoinDTO;
import com.ruoyi.aiedu.domain.dto.AiClassUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiClassMemberVO;
import com.ruoyi.aiedu.domain.vo.AiClassVO;
import com.ruoyi.aiedu.mapper.AiAssignmentMapper;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.mapper.AiScheduleMapper;
import com.ruoyi.aiedu.service.IAiClassService;
import com.ruoyi.aiedu.service.IAiInviteCodeService;
import com.ruoyi.aiedu.service.IAiTeacherNotifyService;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.redis.service.RedisService;

/**
 * 班级管理服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiClassServiceImpl implements IAiClassService {

    private static final Logger log = LoggerFactory.getLogger(AiClassServiceImpl.class);

    private static final int CLASS_STATUS_ACTIVE = 1;
    private static final int CLASS_STATUS_DISMISSED = 0;
    private static final int MEMBER_STATUS_ACTIVE = 1;
    private static final int MEMBER_STATUS_QUIT = 0;

    /**
     * 教师班级列表缓存 key 前缀
     */
    private static final String TEACHER_CLASS_CACHE_PREFIX = "aiedu:teacher:classes:";
    /**
     * 缓存 5 分钟
     */
    private static final long TEACHER_CLASS_CACHE_TTL = 300L;

    /**
     * 邀请码字符集（去除易混字符 0/O/1/l/I）。
     */
    private static final String INVITE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int INVITE_LEN = 8;
    private static final int MAX_INVITE_RETRY = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Autowired
    private AiClassMapper aiClassMapper;

    @Autowired
    private AiClassMemberMapper aiClassMemberMapper;

    @Autowired
    private AiAssignmentMapper aiAssignmentMapper;

    @Autowired
    private AiScheduleMapper aiScheduleMapper;

    @Autowired
    private AiClassSessionMapper aiClassSessionMapper;

    @Autowired
    private IAiInviteCodeService inviteCodeService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private IAiTeacherNotifyService notifyService;

    @Autowired
    private AiParentStudentMapper aiParentStudentMapper;

    /**
     * 创建班级。
     *
     * @param teacherUserId 教师用户ID
     * @param username      操作用户名
     * @param dto           班级创建参数（名称、年级、学科、备注）
     * @return 创建成功的班级视图对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiClassVO createClass(Long teacherUserId, String username, AiClassCreateDTO dto) {
        // 权限收敛：学生账号不能在系统内再开班级，避免通过建班把学生账号提升为教师
        if (!UserConstants.isAdmin(teacherUserId)
                && !aiClassMemberMapper.selectActiveByStudentUserId(teacherUserId).isEmpty()) {
            throw new ServiceException("学生账号不能创建班级");
        }
        Date now = DateUtils.getNowDate();
        AiClass entity = new AiClass();
        entity.setTeacherUserId(teacherUserId);
        entity.setClassName(dto.getClassName());
        entity.setGrade(dto.getGrade());
        entity.setSubject(dto.getSubject());
        entity.setInviteCode(generateUniqueInviteCode());
        entity.setStatus(CLASS_STATUS_ACTIVE);
        entity.setRemark(dto.getRemark());
        entity.setCreateBy(username);
        entity.setCreateTime(now);
        entity.setUpdateBy(username);
        entity.setUpdateTime(now);
        aiClassMapper.insertAiClass(entity);
        AiClassVO vo = toClassVO(entity);
        vo.setMemberCount(0);
        vo.setAssignmentCount(0);
        // 新建班级后清除该教师缓存
        evictTeacherClassCache(teacherUserId);
        return vo;
    }

    /**
     * 查询教师名下所有班级（含成员数与作业数），使用 Cache-Aside 缓存策略。
     *
     * @param teacherUserId 教师用户ID
     * @return 班级视图对象列表
     */
    @Override
    public List<AiClassVO> myClasses(Long teacherUserId) {
        String cacheKey = TEACHER_CLASS_CACHE_PREFIX + teacherUserId;
        // Cache-Aside：先读缓存，命中直接返回（包含空集合，防止穿透）
        Object cached;
        try {
            cached = redisService.getCacheObject(cacheKey);
        } catch (Exception e) {
            // Redis 读失败（连接超时 / 配置错误 / 序列化异常等）：降级为查 DB
            log.error("[class:myClasses] Redis 读缓存失败, 降级走 DB cacheKey={} teacherUserId={} errType={} msg={}",
                    cacheKey, teacherUserId, e.getClass().getName(), e.getMessage(), e);
            cached = null;
        }
        if (cached instanceof List) {
            @SuppressWarnings("unchecked")
            List<AiClassVO> hit = (List<AiClassVO>) cached;
            log.debug("[class:myClasses] 缓存命中 cacheKey={} size={}", cacheKey, hit.size());
            return hit;
        }

        List<AiClass> classes = aiClassMapper.selectByTeacherUserId(teacherUserId);
        // 批量取回成员数与作业数，避免逐班 2N 次查询
        List<Long> classIds = classes.stream().map(AiClass::getClassId).collect(Collectors.toList());
        Map<Long, Integer> memberCounts = batchActiveMemberCounts(classIds);
        Map<Long, Integer> assignmentCounts = batchAssignmentCounts(classIds);
        List<AiClassVO> result = new ArrayList<>(classes.size());
        for (AiClass c : classes) {
            AiClassVO vo = toClassVO(c);
            vo.setMemberCount(memberCounts.getOrDefault(c.getClassId(), 0));
            vo.setAssignmentCount(assignmentCounts.getOrDefault(c.getClassId(), 0));
            result.add(vo);
        }
        // 即使是空列表也缓存，避免大流量下反复穿透
        try {
            redisService.setCacheObject(cacheKey, result, TEACHER_CLASS_CACHE_TTL, TimeUnit.SECONDS);
            log.debug("[class:myClasses] 已写入缓存 cacheKey={} size={} ttl={}s",
                    cacheKey, result.size(), TEACHER_CLASS_CACHE_TTL);
        } catch (Exception e) {
            // 写失败不阻塞主流程：DB 数据已查到了，下一次请求重新走 DB 即可
            log.error("[class:myClasses] Redis 写缓存失败 cacheKey={} teacherUserId={} size={} errType={} msg={}",
                    cacheKey, teacherUserId, result.size(), e.getClass().getName(), e.getMessage(), e);
        }
        return result;
    }

    /**
     * 写入新班级 / 解散班级 / 成员变更后失效缓存（事务提交后执行，避免其他线程读到未提交数据又把旧缓存写回）。
     */
    private void evictTeacherClassCache(Long teacherUserId) {
        if (teacherUserId == null) {
            return;
        }
        runAfterCommit(() -> {
            String key = TEACHER_CLASS_CACHE_PREFIX + teacherUserId;
            try {
                redisService.deleteObject(key);
                log.info("[class:evictTeacherClassCache] 缓存已失效 key={} teacherUserId={}", key, teacherUserId);
            } catch (Exception e) {
                log.error("[class:evictTeacherClassCache] Redis 删除失败 key={} teacherUserId={} errType={} msg={}",
                        key, teacherUserId, e.getClass().getName(), e.getMessage(), e);
            }
        });
    }

    /**
     * 存在活动事务时在提交后执行 action，否则立即执行。
     */
    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    /**
     * 查询班级详情，需校验教师身份。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @return 班级视图对象
     * @throws ServiceException 班级不存在或无权访问
     */
    @Override
    public AiClassVO classDetail(Long teacherUserId, Long classId) {
        AiClass entity = aiClassMapper.selectByClassId(classId);
        if (entity == null) {
            throw new ServiceException("班级不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            throw new ServiceException("无权访问该班级");
        }
        AiClassVO vo = toClassVO(entity);
        vo.setMemberCount(aiClassMemberMapper.countActiveByClassId(classId));
        vo.setAssignmentCount(aiAssignmentMapper.selectByClassId(classId).size());
        return vo;
    }

    /**
     * 查询班级成员列表（仅激活成员），需校验教师身份。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @return 班级成员视图对象列表
     * @throws ServiceException 班级不存在或无权访问
     */
    @Override
    public List<AiClassMemberVO> classMembers(Long teacherUserId, Long classId) {
        AiClass entity = aiClassMapper.selectByClassId(classId);
        if (entity == null) {
            throw new ServiceException("班级不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            throw new ServiceException("无权访问该班级成员");
        }
        return aiClassMemberMapper.selectActiveByClassIdWithNickname(classId);
    }

    /**
     * 学生通过邀请码加入班级。
     * <p>校验邀请码有效性、班级状态、重复加入等，并在加入后推送 SSE 通知给教师。</p>
     *
     * @param studentUserId 学生用户ID
     * @param username      学生昵称
     * @param dto           加入参数（邀请码）
     * @return 加入后的班级视图对象
     * @throws ServiceException 邀请码无效、班级已解散、已失效、教师重复加入、已在班级中
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiClassVO joinClass(Long studentUserId, String username, AiClassJoinDTO dto) {
        log.info("[joinClass] enter studentUserId={} username={} inviteCode={}",
                studentUserId, username, dto == null ? null : dto.getInviteCode());
        // 权限收敛：家长账号走家长端，不作为学生入班，避免家长借邀请码读取班级教学内容
        if (!UserConstants.isAdmin(studentUserId)
                && !aiParentStudentMapper.selectByParent(studentUserId).isEmpty()) {
            log.warn("[joinClass] reject: 家长账号不能入班 studentUserId={}", studentUserId);
            throw new ServiceException("家长账号不能加入班级，请使用孩子的账号");
        }
        AiClass entity = aiClassMapper.selectByInviteCode(dto.getInviteCode());
        if (entity == null) {
            log.warn("[joinClass] reject: inviteCode 不存在 inviteCode={}", dto.getInviteCode());
            throw new ServiceException("邀请码无效");
        }
        log.info("[joinClass] class found classId={} teacherUserId={} status={}",
                entity.getClassId(), entity.getTeacherUserId(), entity.getStatus());
        if (CLASS_STATUS_DISMISSED == entity.getStatus()) {
            log.warn("[joinClass] reject: 班级已解散 classId={}", entity.getClassId());
            throw new ServiceException("该班级已解散，无法加入");
        }
        boolean codeValid = inviteCodeService.isCodeValid(entity.getInviteCode());
        log.info("[joinClass] 邀请码校验 inviteCode={} valid={}", entity.getInviteCode(), codeValid);
        if (!codeValid) {
            log.warn("[joinClass] reject: 邀请码已失效 classId={} inviteCode={}",
                    entity.getClassId(), entity.getInviteCode());
            throw new ServiceException("邀请码已失效，请联系教师");
        }
        if (entity.getTeacherUserId().equals(studentUserId)) {
            log.warn("[joinClass] reject: 教师重复加入 classId={} teacherUserId={}",
                    entity.getClassId(), studentUserId);
            throw new ServiceException("教师无需加入自己的班级");
        }
        AiClassMember existing = aiClassMemberMapper.selectByClassAndStudent(entity.getClassId(), studentUserId);
        Date now = DateUtils.getNowDate();
        if (existing == null) {
            AiClassMember member = new AiClassMember();
            member.setClassId(entity.getClassId());
            member.setStudentUserId(studentUserId);
            member.setJoinTime(now);
            member.setStatus(MEMBER_STATUS_ACTIVE);
            member.setCreateBy(username);
            member.setCreateTime(now);
            member.setUpdateBy(username);
            member.setUpdateTime(now);
            aiClassMemberMapper.insertAiClassMember(member);
        } else if (MEMBER_STATUS_QUIT == existing.getStatus()) {
            // 重新激活
            aiClassMemberMapper.updateStatusByClassAndStudent(entity.getClassId(), studentUserId, MEMBER_STATUS_ACTIVE);
        } else {
            log.warn("[joinClass] reject: 已在该班级中 classId={} studentUserId={} memberStatus={}",
                    entity.getClassId(), studentUserId, existing.getStatus());
            throw new ServiceException("你已在该班级中");
        }
        // 成员变更后驱逐教师班级列表缓存（memberCount 变化）
        evictTeacherClassCache(entity.getTeacherUserId());
        // 通知教师：新成员加入（事务提交后发送，避免客户端先收到通知但刷新数据读到回滚后的结果）
        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("classId", entity.getClassId());
        payload.put("className", entity.getClassName());
        payload.put("studentUserId", studentUserId);
        payload.put("studentName", username);
        payload.put("joinTime", now);
        payload.put("activeMemberCount", voOrEmptyMemberCount(entity.getClassId()));
        runAfterCommit(() -> {
            try {
                log.info("[joinClass] SSE payload={} teacherUserId={}", payload, entity.getTeacherUserId());
                notifyService.publish(entity.getTeacherUserId(), IAiTeacherNotifyService.EVENT_MEMBER_JOINED, payload);
                log.info("[joinClass] SSE publish 完成 teacherUserId={} event=member:joined",
                        entity.getTeacherUserId());
            } catch (Exception e) {
                // 不影响主流程：写入成功即可，通知失败仅记录
                log.error("[joinClass] SSE 发送失败 teacherUserId={} classId={} errType={} msg={}",
                        entity.getTeacherUserId(), entity.getClassId(),
                        e.getClass().getName(), e.getMessage(), e);
            }
        });
        AiClassVO vo = toClassVO(entity);
        vo.setMemberCount(aiClassMemberMapper.countActiveByClassId(entity.getClassId()));
        vo.setAssignmentCount(aiAssignmentMapper.selectByClassId(entity.getClassId()).size());
        return vo;
    }

    /**
     * 安全获取班级活跃成员数，异常时返回 0。
     *
     * @param classId 班级ID
     * @return 活跃成员数
     */
    private int voOrEmptyMemberCount(Long classId) {
        try {
            return aiClassMemberMapper.countActiveByClassId(classId);
        } catch (Exception e) {
            // 仅降级展示，但必须留痕：静默返回 0 会把数据库故障伪装成"班级无人"
            log.error("[class:voOrEmptyMemberCount] 统计活跃成员失败, 降级为0 classId={} errType={} msg={}",
                    classId, e.getClass().getName(), e.getMessage(), e);
            return 0;
        }
    }

    /**
     * 查询学生已加入的班级列表（仅激活状态的班级）。
     *
     * @param studentUserId 学生用户ID
     * @return 班级视图对象列表
     */
    @Override
    public List<AiClassVO> joinedClasses(Long studentUserId) {
        List<AiClassMember> members = aiClassMemberMapper.selectActiveByStudentUserId(studentUserId);
        List<Long> classIds = members.stream().map(AiClassMember::getClassId).distinct().collect(Collectors.toList());
        // 批量取回班级、成员数与作业数，避免逐班 3N 次查询
        Map<Long, AiClass> classMap = new HashMap<>();
        if (!classIds.isEmpty()) {
            for (AiClass c : aiClassMapper.selectByClassIds(classIds)) {
                classMap.put(c.getClassId(), c);
            }
        }
        Map<Long, Integer> memberCounts = batchActiveMemberCounts(classIds);
        Map<Long, Integer> assignmentCounts = batchAssignmentCounts(classIds);
        List<AiClassVO> result = new ArrayList<>(members.size());
        for (AiClassMember m : members) {
            AiClass entity = classMap.get(m.getClassId());
            if (entity == null || CLASS_STATUS_ACTIVE != entity.getStatus().intValue()) {
                continue;
            }
            AiClassVO vo = toClassVO(entity);
            vo.setMemberCount(memberCounts.getOrDefault(entity.getClassId(), 0));
            vo.setAssignmentCount(assignmentCounts.getOrDefault(entity.getClassId(), 0));
            // 学生视角附带本班课时账户，供小程序「课时余额」直接展示
            vo.setTotalLessons(m.getTotalLessons() == null ? 0 : m.getTotalLessons());
            vo.setUsedLessons(m.getUsedLessons() == null ? 0 : m.getUsedLessons());
            vo.setRemainLessons(m.getRemainLessons() == null ? 0 : m.getRemainLessons());
            result.add(vo);
        }
        return result;
    }

    /**
     * 查看某学生的班级列表：本人直接放行，他人必须是已生效的家长绑定。
     */
    @Override
    public List<AiClassVO> joinedClassesForViewer(Long viewerUserId, Long studentUserId) {
        if (studentUserId == null || studentUserId.equals(viewerUserId)) {
            return joinedClasses(viewerUserId);
        }
        AiParentStudent relation = aiParentStudentMapper.selectByParentAndStudent(viewerUserId, studentUserId);
        if (relation == null) {
            throw new ServiceException("只能查看本人或已绑定的孩子的课时");
        }
        return joinedClasses(studentUserId);
    }

    /**
     * 批量查询多个班级的活跃成员数。
     *
     * @param classIds 班级ID列表
     * @return classId -> 活跃成员数
     */
    private Map<Long, Integer> batchActiveMemberCounts(List<Long> classIds) {
        Map<Long, Integer> result = new HashMap<>();
        if (classIds == null || classIds.isEmpty()) {
            return result;
        }
        for (Map<String, Object> row : aiClassMemberMapper.countActiveByClassIds(classIds)) {
            if (row.get("classId") instanceof Number && row.get("memberCount") instanceof Number) {
                result.put(((Number) row.get("classId")).longValue(),
                        ((Number) row.get("memberCount")).intValue());
            }
        }
        return result;
    }

    /**
     * 批量查询多个班级的作业数。
     *
     * @param classIds 班级ID列表
     * @return classId -> 作业数
     */
    private Map<Long, Integer> batchAssignmentCounts(List<Long> classIds) {
        Map<Long, Integer> result = new HashMap<>();
        if (classIds == null || classIds.isEmpty()) {
            return result;
        }
        for (Map<String, Object> row : aiAssignmentMapper.countByClassIds(classIds)) {
            if (row.get("classId") instanceof Number && row.get("assignmentCount") instanceof Number) {
                result.put(((Number) row.get("classId")).longValue(),
                        ((Number) row.get("assignmentCount")).intValue());
            }
        }
        return result;
    }

    /**
     * 根据邀请码预览班级信息（用于加入前展示）。
     *
     * @param inviteCode 邀请码
     * @return 班级视图对象
     * @throws ServiceException 邀请码为空、无效、班级已解散、邀请码已失效
     */
    @Override
    public AiClassVO previewByCode(String inviteCode) {
        if (inviteCode == null || inviteCode.trim().isEmpty()) {
            throw new ServiceException("邀请码不能为空");
        }
        AiClass entity = aiClassMapper.selectByInviteCode(inviteCode.trim().toUpperCase());
        if (entity == null || CLASS_STATUS_ACTIVE != entity.getStatus().intValue()) {
            throw new ServiceException("邀请码无效或班级已解散");
        }
        if (!inviteCodeService.isCodeValid(entity.getInviteCode())) {
            throw new ServiceException("邀请码已失效");
        }
        AiClassVO vo = toClassVO(entity);
        vo.setMemberCount(aiClassMemberMapper.countActiveByClassId(entity.getClassId()));
        vo.setAssignmentCount(aiAssignmentMapper.selectByClassId(entity.getClassId()).size());
        return vo;
    }

    /**
     * 解散班级，同时失效邀请码并清除教师缓存。
     *
     * @param teacherUserId 教师用户ID
     * @param username      操作用户名
     * @param classId       班级ID
     * @return 影响行数
     * @throws ServiceException 班级不存在、无权解散、班级已解散、解散失败
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int dismissClass(Long teacherUserId, String username, Long classId) {
        AiClass entity = aiClassMapper.selectByClassId(classId);
        if (entity == null) {
            throw new ServiceException("班级不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            throw new ServiceException("无权解散该班级");
        }
        if (CLASS_STATUS_DISMISSED == entity.getStatus()) {
            throw new ServiceException("班级已解散，请勿重复操作");
        }
        Date now = DateUtils.getNowDate();
        int rows = aiClassMapper.updateStatus(classId, CLASS_STATUS_DISMISSED, username, now);
        if (rows == 0) {
            throw new ServiceException("解散失败，请稍后重试");
        }
        // 级联收尾：退班（否则学生仍能签到/看作业）、停用排课（否则滚动任务继续生成课时）、
        // 清理尚未开始的课时（已完成的课时保留，供历史与对账使用）
        aiClassMemberMapper.deactivateByClassId(classId, username);
        aiScheduleMapper.disableByClassId(classId, username);
        aiClassSessionMapper.deleteFutureScheduledByClassId(classId, DateUtils.getNowDate());
        // 失效邀请码 + 清缓存
        inviteCodeService.invalidateClass(classId, entity.getInviteCode());
        evictTeacherClassCache(teacherUserId);
        return rows;
    }

    /**
     * 更新班级信息，需校验教师身份与班级状态。
     *
     * @param teacherUserId 教师用户ID
     * @param username      操作用户名
     * @param classId       班级ID
     * @param dto           更新参数（名称、年级、学科、备注）
     * @return 更新后的班级视图对象
     * @throws ServiceException 班级不存在、无权修改、班级已解散、修改失败
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiClassVO updateClass(Long teacherUserId, String username, Long classId, AiClassUpdateDTO dto) {
        AiClass entity = aiClassMapper.selectByClassId(classId);
        if (entity == null) {
            throw new ServiceException("班级不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            throw new ServiceException("无权修改该班级");
        }
        if (CLASS_STATUS_DISMISSED == entity.getStatus()) {
            throw new ServiceException("班级已解散，无法修改");
        }
        String className = dto.getClassName() != null ? dto.getClassName().trim() : entity.getClassName();
        String grade = dto.getGrade() != null ? dto.getGrade().trim() : entity.getGrade();
        String subject = dto.getSubject() != null ? dto.getSubject().trim() : entity.getSubject();
        String remark = dto.getRemark() != null ? dto.getRemark().trim() : entity.getRemark();
        Date now = DateUtils.getNowDate();
        int rows = aiClassMapper.updateClass(classId, className, grade, subject, remark, username, now);
        if (rows == 0) {
            throw new ServiceException("修改失败，请稍后重试");
        }
        evictTeacherClassCache(teacherUserId);
        AiClass updated = aiClassMapper.selectByClassId(classId);
        AiClassVO vo = toClassVO(updated);
        vo.setMemberCount(aiClassMemberMapper.countActiveByClassId(classId));
        vo.setAssignmentCount(aiAssignmentMapper.selectByClassId(classId).size());
        return vo;
    }

    /**
     * 教师移除班级成员（将成员状态设为已退）。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @param studentUserId 学生用户ID
     * @throws ServiceException 班级不存在、无权操作、学生不在班级中
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long teacherUserId, Long classId, Long studentUserId) {
        AiClass entity = aiClassMapper.selectByClassId(classId);
        if (entity == null) {
            throw new ServiceException("班级不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            throw new ServiceException("无权操作该班级");
        }
        AiClassMember member = aiClassMemberMapper.selectByClassAndStudent(classId, studentUserId);
        if (member == null || MEMBER_STATUS_QUIT == member.getStatus().intValue()) {
            throw new ServiceException("该学生不在班级中");
        }
        aiClassMemberMapper.updateStatusByClassAndStudent(classId, studentUserId, MEMBER_STATUS_QUIT);
        // 成员变更后驱逐教师班级列表缓存
        evictTeacherClassCache(entity.getTeacherUserId());
    }

    /**
     * 学生主动退出班级（将成员状态设为已退）。
     *
     * @param studentUserId 学生用户ID
     * @param classId       班级ID
     * @throws ServiceException 班级不存在或已解散、学生不在班级中
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void leaveClass(Long studentUserId, Long classId) {
        AiClass entity = aiClassMapper.selectByClassId(classId);
        if (entity == null || CLASS_STATUS_DISMISSED == entity.getStatus()) {
            throw new ServiceException("班级不存在或已解散");
        }
        AiClassMember member = aiClassMemberMapper.selectByClassAndStudent(classId, studentUserId);
        if (member == null || MEMBER_STATUS_QUIT == member.getStatus().intValue()) {
            throw new ServiceException("你不在该班级中");
        }
        aiClassMemberMapper.updateStatusByClassAndStudent(classId, studentUserId, MEMBER_STATUS_QUIT);
        // 成员变更后驱逐教师班级列表缓存
        evictTeacherClassCache(entity.getTeacherUserId());
    }

    /**
     * 将班级实体转换为视图对象，并从 Redis 读取邀请码失效时间。
     *
     * @param entity 班级实体
     * @return 班级视图对象
     */
    private AiClassVO toClassVO(AiClass entity) {
        AiClassVO vo = new AiClassVO();
        vo.setClassId(entity.getClassId());
        vo.setTeacherUserId(entity.getTeacherUserId());
        vo.setClassName(entity.getClassName());
        vo.setGrade(entity.getGrade());
        vo.setSubject(entity.getSubject());
        vo.setInviteCode(entity.getInviteCode());
        vo.setStatus(entity.getStatus());
        vo.setRemark(entity.getRemark());
        vo.setCreateTime(entity.getCreateTime());
        // 从 Redis 读取邀请码失效时间
        if (entity.getInviteCode() != null) {
            String codeKey = "aiedu:invite:code:" + entity.getInviteCode().trim().toUpperCase();
            try {
                Object expireTs = redisService.getCacheObject(codeKey);
                if (expireTs != null) {
                    long ts = Long.parseLong(expireTs.toString());
                    // 判断是否为永久有效：如果时间戳在2100年之后，视为永久有效
                    // 2100-01-01 00:00:00 UTC 的时间戳约为 4102444800000
                    long PERMANENT_THRESHOLD = 4102444800000L;
                    if (ts < PERMANENT_THRESHOLD) {
                        vo.setExpireAt(new Date(ts));
                    }
                    // 否则 expireAt 保持 null，表示永久有效
                }
            } catch (Exception e) {
                // Redis 读失败仅降级展示（expireAt 保持 null），但必须留痕便于排查缓存故障
                log.warn("读取邀请码失效时间失败, inviteCode={} errType={} msg={}",
                        entity.getInviteCode(), e.getClass().getName(), e.getMessage());
            }
        }
        return vo;
    }

    /**
     * 生成 8 位不重复邀请码。冲突时自动重试，商用化时若发现冲突率 > 0.1%，
     * 可改为 Redis 分布式预占 + DB 唯一键兜底。
     */
    private String generateUniqueInviteCode() {
        for (int i = 0; i < MAX_INVITE_RETRY; i++) {
            String code = randomInviteCode();
            if (aiClassMapper.selectByInviteCode(code) == null) {
                return code;
            }
        }
        throw new ServiceException("邀请码生成失败，请稍后重试");
    }

    /**
     * 随机生成 8 位邀请码（排除了易混字符 0/O/1/l/I）。
     *
     * @return 随机邀请码
     */
    private String randomInviteCode() {
        StringBuilder sb = new StringBuilder(INVITE_LEN);
        for (int i = 0; i < INVITE_LEN; i++) {
            sb.append(INVITE_CHARS.charAt(RANDOM.nextInt(INVITE_CHARS.length())));
        }
        return sb.toString();
    }
}
