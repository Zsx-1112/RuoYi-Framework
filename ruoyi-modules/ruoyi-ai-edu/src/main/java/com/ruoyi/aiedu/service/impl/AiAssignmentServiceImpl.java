package com.ruoyi.aiedu.service.impl;

import static com.ruoyi.aiedu.util.AiValueUtils.toInt;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.domain.AiAssignment;
import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiEssayRecord;
import com.ruoyi.aiedu.domain.AiLessonRecord;
import com.ruoyi.aiedu.domain.AiQuestionBank;
import com.ruoyi.aiedu.domain.AiQuestionRecord;
import com.ruoyi.aiedu.domain.AiSubmission;
import com.ruoyi.aiedu.domain.dto.AiAssignmentPublishDTO;
import com.ruoyi.aiedu.domain.dto.AiAssignmentUpdateDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionRejectDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionReviewDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionSubmitDTO;
import com.ruoyi.aiedu.domain.vo.AiAssignmentVO;
import com.ruoyi.aiedu.domain.vo.AiSubmissionVO;
import com.ruoyi.aiedu.mapper.AiAssignmentMapper;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiEssayRecordMapper;
import com.ruoyi.aiedu.mapper.AiLessonRecordMapper;
import com.ruoyi.aiedu.mapper.AiQuestionBankMapper;
import com.ruoyi.aiedu.mapper.AiQuestionRecordMapper;
import com.ruoyi.aiedu.mapper.AiSubmissionMapper;
import com.ruoyi.aiedu.service.IAiAssignmentService;
import com.ruoyi.aiedu.service.IAiPreReviewService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * 作业布置与提交服务实现。
 *
 * <p>流程：
 * <ol>
 *   <li>教师发布：写入作业表，可选地为每位在班学生预生成 submission（review_status=0），
 *       便于统计提交率；为减少写放大，默认不预生成，由查询时 LEFT JOIN 计算。</li>
 *   <li>学生提交：唯一键 (assignment_id, student_user_id) 保证幂等。</li>
 *   <li>教师批改：写入 final_score / teacher_comment，状态置 2。</li>
 * </ol>
 *
 * @author ruoyi
 */
@Service
public class AiAssignmentServiceImpl implements IAiAssignmentService {
    private static final Logger log = LoggerFactory.getLogger(AiAssignmentServiceImpl.class);

    private static final int STATUS_ACTIVE = 1;
    private static final int STATUS_CLOSED = 2;
    private static final int STATUS_WITHDRAWN = 3;
    private static final int CLASS_STATUS_ACTIVE = 1;

    private static final int SUBMIT_NOT_SUBMITTED = 0;
    private static final int SUBMIT_SUBMITTED = 1;
    private static final int SUBMIT_REVIEWED = 2;
    /** 已打回：教师退回，学生需修改后重新提交 */
    private static final int SUBMIT_RETURNED = 3;

    private static final Map<Integer, String> ASSIGNMENT_STATUS_NAME = new HashMap<>();
    private static final Map<Integer, String> SUBMISSION_STATUS_NAME = new HashMap<>();
    private static final int[] EMPTY_COUNTS = new int[]{0, 0};

    static {
        ASSIGNMENT_STATUS_NAME.put(STATUS_ACTIVE, "进行中");
        ASSIGNMENT_STATUS_NAME.put(STATUS_CLOSED, "已截止");
        ASSIGNMENT_STATUS_NAME.put(STATUS_WITHDRAWN, "已撤回");
        SUBMISSION_STATUS_NAME.put(SUBMIT_NOT_SUBMITTED, "未提交");
        SUBMISSION_STATUS_NAME.put(SUBMIT_SUBMITTED, "已提交");
        SUBMISSION_STATUS_NAME.put(SUBMIT_REVIEWED, "已批改");
        SUBMISSION_STATUS_NAME.put(SUBMIT_RETURNED, "已打回");
    }

    @Autowired
    private AiAssignmentMapper aiAssignmentMapper;

    @Autowired
    private AiClassMapper aiClassMapper;

    @Autowired
    private AiClassMemberMapper aiClassMemberMapper;

    @Autowired
    private AiSubmissionMapper aiSubmissionMapper;

    @Autowired
    private IAiPreReviewService aiPreReviewService;

    @Autowired
    private AiQuestionRecordMapper aiQuestionRecordMapper;

    @Autowired
    private AiLessonRecordMapper aiLessonRecordMapper;

    @Autowired
    private AiEssayRecordMapper aiEssayRecordMapper;

    @Autowired
    private AiQuestionBankMapper aiQuestionBankMapper;

    @Autowired
    private ObjectMapper objectMapper;

    // ============== 教师侧 ==============

    /**
     * 发布作业
     *
     * @param teacherUserId 教师用户ID
     * @param username      教师用户名
     * @param dto           作业发布DTO
     * @return 作业视图对象
     * @throws ServiceException 当班级不存在、班级已解散或用户无权限时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiAssignmentVO publish(Long teacherUserId, String username, AiAssignmentPublishDTO dto) {
        AiClass cls = aiClassMapper.selectByClassId(dto.getClassId());
        if (cls == null) {
            throw new ServiceException("班级不存在");
        }
        // 检查班级状态是否为活跃
        if (CLASS_STATUS_ACTIVE != cls.getStatus().intValue()) {
            throw new ServiceException("班级已解散，无法布置作业");
        }
        if (!teacherUserId.equals(cls.getTeacherUserId())) {
            throw new ServiceException("你不是该班级的教师，无权布置作业");
        }
        // 来源必须属于当前教师，避免把他人记录（或任意 ID）布置成作业
        requireSourceOwnership(teacherUserId, dto.getSourceType(), dto.getSourceId());
        // 作业可重复布置（同 source 多次发到同一班），不做查重限制
        Date now = DateUtils.getNowDate();
        AiAssignment entity = new AiAssignment();
        entity.setClassId(dto.getClassId());
        entity.setTeacherUserId(teacherUserId);
        entity.setSourceType(dto.getSourceType());
        entity.setSourceId(dto.getSourceId());
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setDeadline(dto.getDeadline());
        entity.setStatus(STATUS_ACTIVE);
        entity.setPublishTime(now);
        entity.setCreateBy(username);
        entity.setCreateTime(now);
        entity.setUpdateBy(username);
        entity.setUpdateTime(now);
        aiAssignmentMapper.insertAiAssignment(entity);
        AiAssignmentVO vo = toAssignmentVO(entity, cls, true);
        return vo;
    }


    /**
     * 获取教师发布的所有作业列表
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID，可选参数用于筛选特定班级的作业
     * @return 作业视图对象列表
     */
    @Override
    public List<AiAssignmentVO> teacherAssignments(Long teacherUserId, Long classId) {
        List<AiAssignment> list = aiAssignmentMapper.selectByTeacherUserId(teacherUserId);
        if (classId != null) {
            list = list.stream().filter(a -> classId.equals(a.getClassId())).collect(Collectors.toList());
        }
        return toAssignmentVOs(list, true);
    }

    /**
     * 获取作业详情
     *
     * @param teacherUserId 教师用户ID
     * @param assignmentId  作业ID
     * @return 作业视图对象
     * @throws ServiceException 当作业不存在或用户无权限时抛出异常
     */
    @Override
    public AiAssignmentVO assignmentDetail(Long teacherUserId, Long assignmentId) {
        AiAssignment entity = aiAssignmentMapper.selectByAssignmentId(assignmentId);
        if (entity == null) {
            throw new ServiceException("作业不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            throw new ServiceException("无权访问该作业");
        }
        AiClass cls = aiClassMapper.selectByClassId(entity.getClassId());
        AiAssignmentVO vo = toAssignmentVO(entity, cls, true);
        vo.setSourceData(loadSourceData(entity));
        return vo;
    }

    /**
     * 学生查看作业详情：校验其为该班在班成员，并附带来源内容（题目列表等）供作答。
     */
    @Override
    public AiAssignmentVO studentAssignmentDetail(Long studentUserId, Long assignmentId) {
        AiAssignment entity = aiAssignmentMapper.selectByAssignmentId(assignmentId);
        if (entity == null) {
            throw new ServiceException("作业不存在");
        }
        AiClassMember member = aiClassMemberMapper.selectByClassAndStudent(entity.getClassId(), studentUserId);
        if (member == null || member.getStatus() == null || 1 != member.getStatus().intValue()) {
            throw new ServiceException("你不在该班级中，无权查看该作业");
        }
        AiClass cls = aiClassMapper.selectByClassId(entity.getClassId());
        AiAssignmentVO vo = buildAssignmentVO(entity, cls, null, null);
        vo.setSourceData(loadSourceData(entity));
        return vo;
    }

    /**
     * 撤回作业
     *
     * @param teacherUserId 教师用户ID
     * @param username      教师用户名
     * @param assignmentId  作业ID
     * @return 影响的行数
     * @throws ServiceException 当作业不存在、无权限或已撤回时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int withdraw(Long teacherUserId, String username, Long assignmentId) {
        AiAssignment entity = aiAssignmentMapper.selectByAssignmentId(assignmentId);
        if (entity == null) {
            throw new ServiceException("作业不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            throw new ServiceException("无权撤回该作业");
        }
        if (STATUS_WITHDRAWN == entity.getStatus().intValue()) {
            throw new ServiceException("作业已撤回，请勿重复操作");
        }
        Date now = DateUtils.getNowDate();
        int rows = aiAssignmentMapper.updateStatus(assignmentId, STATUS_WITHDRAWN, username, now);
        if (rows == 0) {
            throw new ServiceException("撤回失败，请稍后重试");
        }
        return rows;
    }

    /**
     * 更新作业信息
     *
     * @param teacherUserId 教师用户ID
     * @param username      教师用户名
     * @param dto           作业更新DTO
     * @return 更新后的作业视图对象
     * @throws ServiceException 当作业不存在、无权限或已撤回时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiAssignmentVO updateAssignment(Long teacherUserId, String username, AiAssignmentUpdateDTO dto) {
        AiAssignment entity = aiAssignmentMapper.selectByAssignmentId(dto.getAssignmentId());
        if (entity == null) {
            throw new ServiceException("作业不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            throw new ServiceException("无权修改该作业");
        }
        if (STATUS_WITHDRAWN == entity.getStatus().intValue()) {
            throw new ServiceException("作业已撤回，无法修改");
        }
        String title = dto.getTitle() != null ? dto.getTitle().trim() : entity.getTitle();
        String description = dto.getDescription() != null ? dto.getDescription().trim() : entity.getDescription();
        Date deadline = dto.getDeadline() != null ? dto.getDeadline() : entity.getDeadline();
        Date now = DateUtils.getNowDate();
        int rows = aiAssignmentMapper.updateAssignment(dto.getAssignmentId(), title, description, deadline, username, now);
        if (rows == 0) {
            throw new ServiceException("修改失败，请稍后重试");
        }
        AiAssignment updated = aiAssignmentMapper.selectByAssignmentId(dto.getAssignmentId());
        AiClass cls = aiClassMapper.selectByClassId(updated.getClassId());
        return toAssignmentVO(updated, cls, true);
    }

    /**
     * 获取作业的所有提交记录
     *
     * @param teacherUserId 教师用户ID
     * @param assignmentId  作业ID
     * @return 提交记录视图对象列表
     * @throws ServiceException 当作业不存在或用户无权限时抛出异常
     */
    @Override
    public List<AiSubmissionVO> assignmentSubmissions(Long teacherUserId, Long assignmentId) {
        AiAssignment entity = aiAssignmentMapper.selectByAssignmentId(assignmentId);
        if (entity == null) {
            throw new ServiceException("作业不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            throw new ServiceException("无权查看该作业的提交");
        }
        // 以班级学生为主表，未提交学生也会返回一行（submissionId 为 null），用于「未交名单」
        List<AiSubmissionVO> board = aiSubmissionMapper.selectBoard(assignmentId, entity.getClassId());
        for (AiSubmissionVO vo : board) {
            vo.setAssignmentTitle(entity.getTitle());
            if (vo.getReviewStatus() == null) {
                vo.setReviewStatus(SUBMIT_NOT_SUBMITTED);
            }
            vo.setReviewStatusName(SUBMISSION_STATUS_NAME.get(vo.getReviewStatus()));
        }
        return board;
    }

    /**
     * 批改学生提交的作业
     *
     * @param teacherUserId 教师用户ID
     * @param username      教师用户名
     * @param dto           提交批改DTO
     * @return 批改后的提交记录视图对象
     * @throws ServiceException 当提交记录不存在、无权限或作业已撤回时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiSubmissionVO review(Long teacherUserId, String username, AiSubmissionReviewDTO dto) {
        AiSubmission submission = aiSubmissionMapper.selectBySubmissionId(dto.getSubmissionId());
        if (submission == null) {
            throw new ServiceException("提交记录不存在");
        }
        AiAssignment assignment = aiAssignmentMapper.selectByAssignmentId(submission.getAssignmentId());
        if (assignment == null) {
            throw new ServiceException("关联的作业不存在");
        }
        if (!teacherUserId.equals(assignment.getTeacherUserId())) {
            throw new ServiceException("无权批改该提交");
        }
        if (STATUS_WITHDRAWN == assignment.getStatus().intValue()) {
            throw new ServiceException("作业已撤回，无法批改");
        }
        Date now = DateUtils.getNowDate();
        int rows = aiSubmissionMapper.updateReviewResult(dto.getSubmissionId(), dto.getFinalScore(),
                dto.getTeacherComment(), now, username, now);
        if (rows == 0) {
            throw new ServiceException("批改失败，请稍后重试");
        }
        // 写后读回，返回最新 VO
        AiSubmission updated = aiSubmissionMapper.selectBySubmissionId(dto.getSubmissionId());
        return toSubmissionVO(updated, assignment.getTitle());
    }

    /**
     * 打回作业：教师退回后学生可修改并重新提交，上一轮评分作废。
     *
     * @param teacherUserId 教师用户ID
     * @param username      教师用户名
     * @param dto           打回参数（提交ID + 原因）
     * @return 打回后的提交记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiSubmissionVO reject(Long teacherUserId, String username, AiSubmissionRejectDTO dto) {
        AiSubmission submission = aiSubmissionMapper.selectBySubmissionId(dto.getSubmissionId());
        if (submission == null) {
            throw new ServiceException("提交记录不存在");
        }
        AiAssignment assignment = aiAssignmentMapper.selectByAssignmentId(submission.getAssignmentId());
        if (assignment == null) {
            throw new ServiceException("关联的作业不存在");
        }
        if (!teacherUserId.equals(assignment.getTeacherUserId())) {
            throw new ServiceException("无权打回该提交");
        }
        if (STATUS_WITHDRAWN == assignment.getStatus().intValue()) {
            throw new ServiceException("作业已撤回，无法打回");
        }
        if (submission.getReviewStatus() == null
                || (submission.getReviewStatus() != SUBMIT_SUBMITTED
                && submission.getReviewStatus() != SUBMIT_REVIEWED)) {
            throw new ServiceException("该提交当前状态不可打回");
        }
        Date now = DateUtils.getNowDate();
        int rows = aiSubmissionMapper.updateRejectResult(dto.getSubmissionId(), dto.getReason().trim(),
                username, now);
        if (rows == 0) {
            throw new ServiceException("打回失败，请稍后重试");
        }
        return toSubmissionVO(aiSubmissionMapper.selectBySubmissionId(dto.getSubmissionId()), assignment.getTitle());
    }

    // ============== 学生侧 ==============

    /**
     * 获取学生当前活跃的作业列表
     *
     * @param studentUserId 学生用户ID
     * @return 活跃作业视图对象列表
     */
    @Override
    public List<AiAssignmentVO> studentActiveAssignments(Long studentUserId) {
        return toAssignmentVOs(aiAssignmentMapper.selectActiveByStudentUserId(studentUserId,
                DateUtils.getNowDate()), false);
    }

    /**
     * 获取学生所有的作业列表
     *
     * @param studentUserId 学生用户ID
     * @return 所有作业视图对象列表，包含提交状态和成绩信息
     */
    @Override
    public List<AiAssignmentVO> studentAllAssignments(Long studentUserId) {
        // 复用现有"学生的所有作业"查询（按 JOIN 班级成员表）
        List<AiAssignment> list = aiAssignmentMapper.selectAllByStudentUserId(studentUserId);
        List<AiAssignmentVO> result = toAssignmentVOs(list, false);
        if (result.isEmpty()) {
            return result;
        }
        // 一次性拉取该学生的全部提交，填充到 VO（便于前端直接判断状态/显示分数）
        Map<Long, AiSubmission> submissionMap = new HashMap<>();
        try {
            for (AiSubmission s : aiSubmissionMapper.selectByStudentUserId(studentUserId)) {
                submissionMap.put(s.getAssignmentId(), s);
            }
        } catch (Exception e) {
            log.warn("填充作业学生信息失败 studentUserId={}", studentUserId, e);
            return result;
        }
        for (AiAssignmentVO vo : result) {
            AiSubmission submission = submissionMap.get(vo.getAssignmentId());
            if (submission == null) {
                continue;
            }
            // 提交状态：被打回（3）视为待完成，学生需要重新提交
            boolean returned = submission.getReviewStatus() != null
                    && SUBMIT_RETURNED == submission.getReviewStatus().intValue();
            vo.setSubmissionStatus(returned ? 0 : (submission.getSubmitTime() != null ? 1 : 0));
            vo.setMyFinalScore(submission.getFinalScore());
            vo.setMyAiScore(submission.getAiScore());
            vo.setMyReviewStatus(submission.getReviewStatus());
        }
        return result;
    }

    /**
     * 学生提交作业
     *
     * @param studentUserId 学生用户ID
     * @param username      学生用户名
     * @param dto           作业提交DTO
     * @return 提交记录视图对象
     * @throws ServiceException 当作业不存在、已截止、学生不在班级或作业已被批改时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiSubmissionVO submit(Long studentUserId, String username, AiSubmissionSubmitDTO dto) {
        AiAssignment assignment = aiAssignmentMapper.selectByAssignmentId(dto.getAssignmentId());
        if (assignment == null) {
            throw new ServiceException("作业不存在");
        }
        AiSubmission existing = aiSubmissionMapper.selectByAssignmentAndStudent(
                dto.getAssignmentId(), studentUserId);
        // 被打回的作业允许在截止后继续提交，否则学生永远无法完成重做
        boolean returned = existing != null && existing.getReviewStatus() != null
                && existing.getReviewStatus() == SUBMIT_RETURNED;
        if (!returned) {
            if (STATUS_ACTIVE != assignment.getStatus().intValue()) {
                throw new ServiceException("该作业当前不可提交");
            }
            if (assignment.getDeadline() != null
                    && assignment.getDeadline().getTime() < System.currentTimeMillis()) {
                throw new ServiceException("已超过截止时间，无法提交");
            }
        }
        // 校验学生是否在班级
        AiClassMember member = aiClassMemberMapper.selectByClassAndStudent(assignment.getClassId(), studentUserId);
        if (member == null || 1 != member.getStatus().intValue()) {
            throw new ServiceException("你不在该班级中，无法提交");
        }
        Date now = DateUtils.getNowDate();
        if (existing == null) {
            AiSubmission submission = new AiSubmission();
            submission.setAssignmentId(dto.getAssignmentId());
            submission.setStudentUserId(studentUserId);
            submission.setAnswerContent(dto.getAnswerContent());
            submission.setAttachUrl(dto.getAttachUrl());
            submission.setSubmitTime(now);
            submission.setReviewStatus(SUBMIT_SUBMITTED);
            submission.setCreateBy(username);
            submission.setCreateTime(now);
            submission.setUpdateBy(username);
            submission.setUpdateTime(now);
            aiSubmissionMapper.insertAiSubmission(submission);
            // 预批放到事务提交后执行，避免 AI 调用阻塞事务或因缓存未提交而读取不到数据
            runAfterCommit(() -> aiPreReviewService.preReviewAsync(submission.getSubmissionId()));
            return toSubmissionVO(submission, assignment.getTitle());
        } else {
            // 未提交/已提交/已打回 -> 允许覆盖提交；已批改 -> 需教师打回后才能重做
            if (existing.getReviewStatus() != null
                    && SUBMIT_REVIEWED == existing.getReviewStatus().intValue()) {
                throw new ServiceException("该作业已被批改，如需重做请联系老师打回");
            }
            int rows = aiSubmissionMapper.updateForResubmit(existing.getSubmissionId(),
                    dto.getAnswerContent(), dto.getAttachUrl(), now, username, now);
            if (rows == 0) {
                throw new ServiceException("提交失败，请稍后重试");
            }
            // 预批放到事务提交后执行
            runAfterCommit(() -> aiPreReviewService.preReviewAsync(existing.getSubmissionId()));
            return toSubmissionVO(aiSubmissionMapper.selectBySubmissionId(existing.getSubmissionId()),
                    assignment.getTitle());
        }
    }

    /**
     * 触发 AI 预批。仅对 ESSAY / QUESTION 类型的作业有意义，
     * 其他类型（如 BANK 题目）由前端决定是否调用。
     */
    private void triggerPreReview(Long submissionId) {
        try {
            aiPreReviewService.preReviewAsync(submissionId);
        } catch (Exception e) {
            log.warn("AI预批失败 submissionId={}", submissionId, e);
        }
    }

    /**
     * 在当前事务提交后执行动作；若不存在活动事务则立即执行。
     *
     * @param action 提交后要执行的动作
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
     * 获取学生自己的提交记录
     *
     * @param studentUserId 学生用户ID
     * @param assignmentId  作业ID
     * @return 提交记录视图对象，如果未提交则返回null
     */
    @Override
    public AiSubmissionVO mySubmission(Long studentUserId, Long assignmentId) {
        AiSubmission existing = aiSubmissionMapper.selectByAssignmentAndStudent(assignmentId, studentUserId);
        if (existing == null) {
            return null;
        }
        AiAssignment assignment = aiAssignmentMapper.selectByAssignmentId(assignmentId);
        return toSubmissionVO(existing, assignment == null ? null : assignment.getTitle());
    }

    /**
     * 关闭所有已过截止时间的进行中作业（定时任务调用）。
     *
     * @return 被关闭的作业数
     */
    @Override
    public int closeExpiredAssignments() {
        int rows = aiAssignmentMapper.closeExpired(DateUtils.getNowDate());
        if (rows > 0) {
            log.info("作业自动截止：本次关闭 {} 条", rows);
        }
        return rows;
    }

    // ============== 来源校验与回显 ==============

    /**
     * 校验作业来源记录属于当前教师，避免通过任意 ID 引用他人内容。
     *
     * @param teacherUserId 教师用户ID
     * @param sourceType    来源类型：QUESTION / LESSON / ESSAY / BANK
     * @param sourceId      来源记录ID
     */
    private void requireSourceOwnership(Long teacherUserId, String sourceType, Long sourceId) {
        if (sourceType == null || sourceType.isBlank()) {
            throw new ServiceException("作业来源类型不能为空");
        }
        if (sourceId == null) {
            throw new ServiceException("作业来源ID不能为空");
        }
        boolean owned;
        switch (sourceType) {
            case "QUESTION":
                owned = aiQuestionRecordMapper.selectAiQuestionRecordByIdAndUser(sourceId, teacherUserId) != null;
                break;
            case "LESSON":
                owned = aiLessonRecordMapper.selectAiLessonRecordByIdAndUser(sourceId, teacherUserId) != null;
                break;
            case "ESSAY":
                owned = aiEssayRecordMapper.selectAiEssayRecordByIdAndUser(sourceId, teacherUserId) != null;
                break;
            case "BANK":
                owned = aiQuestionBankMapper.selectByBankIdAndUserId(sourceId, teacherUserId) != null;
                break;
            default:
                throw new ServiceException("不支持的作业来源类型：" + sourceType);
        }
        if (!owned) {
            throw new ServiceException("作业来源内容不存在或不属于当前账号");
        }
    }

    /**
     * 读取作业来源内容，供教师/学生端展示与作答。
     *
     * @param a 作业实体
     * @return 解析后的 JSON 内容；无法读取时返回 null
     */
    private Object loadSourceData(AiAssignment a) {
        if (a.getSourceType() == null || a.getSourceId() == null) {
            return null;
        }
        Long teacherUserId = a.getTeacherUserId();
        String json;
        switch (a.getSourceType()) {
            case "QUESTION": {
                AiQuestionRecord record = aiQuestionRecordMapper
                        .selectAiQuestionRecordByIdAndUser(a.getSourceId(), teacherUserId);
                json = record == null ? null : record.getResultJson();
                break;
            }
            case "LESSON": {
                AiLessonRecord record = aiLessonRecordMapper
                        .selectAiLessonRecordByIdAndUser(a.getSourceId(), teacherUserId);
                json = record == null ? null : record.getResultJson();
                break;
            }
            case "ESSAY": {
                AiEssayRecord record = aiEssayRecordMapper
                        .selectAiEssayRecordByIdAndUser(a.getSourceId(), teacherUserId);
                json = record == null ? null : record.getResultJson();
                break;
            }
            case "BANK": {
                AiQuestionBank bank = aiQuestionBankMapper
                        .selectByBankIdAndUserId(a.getSourceId(), teacherUserId);
                json = bank == null ? null : bank.getQuestionJson();
                if (json != null && !json.isBlank()) {
                    // 题库单题包装成列表，与学生端「逐题作答」的结构保持一致
                    try {
                        return List.of(objectMapper.readValue(json, Object.class));
                    } catch (Exception e) {
                        log.warn("题库内容解析失败 bankId={}", a.getSourceId(), e);
                        return json;
                    }
                }
                break;
            }
            default:
                return null;
        }
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (Exception e) {
            log.warn("作业来源内容解析失败 sourceType={} sourceId={}", a.getSourceType(), a.getSourceId(), e);
            return json;
        }
    }

    // ============== 转换工具 ==============

    /**
     * 将作业实体转换为视图对象（单条场景，自行查询班级与统计）。
     *
     * @param a        作业实体
     * @param cls      班级信息
     * @param fillStat 是否填充统计信息
     * @return 作业视图对象
     */
    private AiAssignmentVO toAssignmentVO(AiAssignment a, AiClass cls, boolean fillStat) {
        if (!fillStat) {
            return buildAssignmentVO(a, cls, null, null);
        }
        Integer total = aiClassMemberMapper.countActiveByClassId(a.getClassId());
        int submitted = aiSubmissionMapper.countByAssignmentAndStatus(a.getAssignmentId(), SUBMIT_SUBMITTED);
        int reviewed = aiSubmissionMapper.countByAssignmentAndStatus(a.getAssignmentId(), SUBMIT_REVIEWED);
        return buildAssignmentVO(a, cls, total == null ? 0 : total, new int[]{submitted + reviewed, reviewed});
    }

    /**
     * 批量将作业实体转换为视图对象：班级、成员数、提交统计各只查一次（消除列表页 N+1）。
     *
     * @param list     作业列表
     * @param fillStat 是否填充统计信息
     * @return 作业视图对象列表
     */
    private List<AiAssignmentVO> toAssignmentVOs(List<AiAssignment> list, boolean fillStat) {
        if (list.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> classIds = list.stream().map(AiAssignment::getClassId).distinct().collect(Collectors.toList());
        Map<Long, AiClass> classMap = new HashMap<>();
        for (AiClass c : aiClassMapper.selectByClassIds(classIds)) {
            classMap.put(c.getClassId(), c);
        }
        if (!fillStat) {
            List<AiAssignmentVO> result = new ArrayList<>(list.size());
            for (AiAssignment a : list) {
                result.add(buildAssignmentVO(a, classMap.get(a.getClassId()), null, null));
            }
            return result;
        }
        Map<Long, Integer> memberCounts = new HashMap<>();
        for (Map<String, Object> row : aiClassMemberMapper.countActiveByClassIds(classIds)) {
            if (row.get("classId") instanceof Number && row.get("memberCount") instanceof Number) {
                memberCounts.put(((Number) row.get("classId")).longValue(),
                        ((Number) row.get("memberCount")).intValue());
            }
        }
        Map<Long, int[]> statMap = new HashMap<>();
        List<Long> assignmentIds = list.stream().map(AiAssignment::getAssignmentId).collect(Collectors.toList());
        for (Map<String, Object> row : aiSubmissionMapper.countByAssignmentIds(assignmentIds)) {
            if (row.get("assignmentId") instanceof Number) {
                int submitted = toInt(row.get("submittedCount"));
                int reviewed = toInt(row.get("reviewedCount"));
                statMap.put(((Number) row.get("assignmentId")).longValue(),
                        new int[]{submitted + reviewed, reviewed});
            }
        }
        List<AiAssignmentVO> result = new ArrayList<>(list.size());
        for (AiAssignment a : list) {
            result.add(buildAssignmentVO(a, classMap.get(a.getClassId()),
                    memberCounts.getOrDefault(a.getClassId(), 0),
                    statMap.getOrDefault(a.getAssignmentId(), EMPTY_COUNTS)));
        }
        return result;
    }

    /**
     * 将作业实体装配为视图对象（纯内存转换，不访问数据库）。
     *
     * @param a            作业实体
     * @param cls          班级信息
     * @param totalMembers 班级活跃成员数，null 表示不填充统计
     * @param counts       [已提交数（含已批改）, 已批改数]，可为 null
     * @return 作业视图对象
     */
    private AiAssignmentVO buildAssignmentVO(AiAssignment a, AiClass cls, Integer totalMembers, int[] counts) {
        AiAssignmentVO vo = new AiAssignmentVO();
        vo.setAssignmentId(a.getAssignmentId());
        vo.setClassId(a.getClassId());
        vo.setClassName(cls == null ? null : cls.getClassName());
        vo.setTeacherUserId(a.getTeacherUserId());
        vo.setSourceType(a.getSourceType());
        vo.setSourceId(a.getSourceId());
        vo.setTitle(a.getTitle());
        vo.setDescription(a.getDescription());
        vo.setDeadline(a.getDeadline());
        vo.setStatus(a.getStatus());
        vo.setStatusName(ASSIGNMENT_STATUS_NAME.get(a.getStatus()));
        vo.setPublishTime(a.getPublishTime());
        if (totalMembers != null && counts != null) {
            vo.setTotalMembers(totalMembers);
            vo.setSubmittedCount(counts[0]);
            vo.setReviewedCount(counts[1]);
        }
        return vo;
    }

    /**
     * 将提交记录实体转换为视图对象
     *
     * @param s               提交记录实体
     * @param assignmentTitle 作业标题
     * @return 提交记录视图对象
     */
    private AiSubmissionVO toSubmissionVO(AiSubmission s, String assignmentTitle) {
        AiSubmissionVO vo = new AiSubmissionVO();
        vo.setSubmissionId(s.getSubmissionId());
        vo.setAssignmentId(s.getAssignmentId());
        vo.setAssignmentTitle(assignmentTitle);
        vo.setStudentUserId(s.getStudentUserId());
        vo.setAnswerContent(s.getAnswerContent());
        vo.setAttachUrl(s.getAttachUrl());
        vo.setSubmitTime(s.getSubmitTime());
        vo.setReviewStatus(s.getReviewStatus());
        vo.setReviewStatusName(SUBMISSION_STATUS_NAME.get(s.getReviewStatus()));
        vo.setAiScore(s.getAiScore());
        vo.setAiComment(s.getAiComment());
        vo.setFinalScore(s.getFinalScore());
        vo.setTeacherComment(s.getTeacherComment());
        vo.setReviewTime(s.getReviewTime());
        return vo;
    }

    /**
     * 将提交记录实体列表转换为视图对象列表
     *
     * @param list            提交记录实体列表
     * @param assignmentTitle 作业标题
     * @return 提交记录视图对象列表
     */
    private List<AiSubmissionVO> toSubmissionVOs(List<AiSubmission> list, String assignmentTitle) {
        List<AiSubmissionVO> result = new ArrayList<>(list.size());
        for (AiSubmission s : list) {
            result.add(toSubmissionVO(s, assignmentTitle));
        }
        return result;
    }
}
