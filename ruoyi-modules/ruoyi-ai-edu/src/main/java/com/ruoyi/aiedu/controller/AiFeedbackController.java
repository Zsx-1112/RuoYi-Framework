package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiFeedback;
import com.ruoyi.aiedu.domain.dto.AiFeedbackSubmitDTO;
import com.ruoyi.aiedu.domain.dto.AiFeedbackReplyDTO;
import com.ruoyi.aiedu.domain.vo.AiFeedbackVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.service.IAiFeedbackService;
import com.ruoyi.common.core.exception.ServiceException;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/feedback")
public class AiFeedbackController extends BaseController {

    private final IAiFeedbackService feedbackService;

    private final AiClassMapper classMapper;

    private final AiClassMemberMapper classMemberMapper;

    private final AiParentStudentMapper parentStudentMapper;

    public AiFeedbackController(IAiFeedbackService feedbackService, AiClassMapper classMapper,
                                AiClassMemberMapper classMemberMapper, AiParentStudentMapper parentStudentMapper) {
        this.feedbackService = feedbackService;
        this.classMapper = classMapper;
        this.classMemberMapper = classMemberMapper;
        this.parentStudentMapper = parentStudentMapper;
    }

    @GetMapping("/list")
    public TableDataInfo list(AiFeedback feedback) {
        // 非管理员限定为：自己提交的反馈，或自己所带班级的反馈
        if (!SecurityUtils.isAdmin()) {
            feedback.setScopeUserId(SecurityUtils.getUserId());
        }
        startPage();
        List<AiFeedbackVO> list = feedbackService.selectFeedbackList(feedback);
        return getDataTable(list);
    }

    /**
     * 班级反馈列表：仅管理员和该班教师可见。
     * <p>家长只能通过 {@code /feedback/parent/{本人ID}} 查看自己提交的反馈，
     * 不能再按 classId 读取同班其他家长的反馈。</p>
     */
    @GetMapping("/class/{classId}")
    public AjaxResult byClass(@PathVariable Long classId) {
        requireClassTeacherAccess(classId, SecurityUtils.getUserId());
        return success(feedbackService.selectByClassId(classId));
    }

    @GetMapping("/parent/{parentUserId}")
    public AjaxResult byParent(@PathVariable Long parentUserId) {
        if (!SecurityUtils.isAdmin() && !Objects.equals(parentUserId, SecurityUtils.getUserId())) {
            throw new ServiceException("无权访问该家长的反馈");
        }
        return success(feedbackService.selectByParent(parentUserId));
    }

    @GetMapping("/{feedbackId}")
    public AjaxResult getInfo(@PathVariable Long feedbackId) {
        AiFeedbackVO vo = feedbackService.selectFeedbackById(feedbackId);
        requireFeedbackAccess(vo, SecurityUtils.getUserId());
        return success(vo);
    }

    @PostMapping
    public AjaxResult submit(@Valid @RequestBody AiFeedbackSubmitDTO dto) {
        Long userId = SecurityUtils.getUserId();
        if (!SecurityUtils.isAdmin() && !isParentOfStudent(dto.getStudentUserId(), userId)) {
            throw new ServiceException("无权为该学生提交反馈");
        }
        AiClass cls = classMapper.selectByClassId(dto.getClassId());
        if (cls == null) {
            throw new ServiceException("班级不存在");
        }
        AiClassMember member = classMemberMapper.selectByClassAndStudent(dto.getClassId(), dto.getStudentUserId());
        if (member == null) {
            throw new ServiceException("该学生不在此班级中");
        }
        AiFeedback feedback = new AiFeedback();
        feedback.setClassId(dto.getClassId());
        feedback.setStudentUserId(dto.getStudentUserId());
        feedback.setParentUserId(userId);
        feedback.setContent(dto.getContent());
        feedback.setCategory(dto.getCategory());
        return toAjax(feedbackService.submitFeedback(feedback));
    }

    @PostMapping("/reply")
    public AjaxResult reply(@Valid @RequestBody AiFeedbackReplyDTO dto) {
        return toAjax(feedbackService.replyFeedback(dto.getFeedbackId(), SecurityUtils.getUserId(), dto.getReplyContent()));
    }

    @PostMapping("/{feedbackId}/close")
    public AjaxResult close(@PathVariable Long feedbackId) {
        return toAjax(feedbackService.closeFeedback(feedbackId, SecurityUtils.getUserId()));
    }

    @DeleteMapping("/{feedbackId}")
    public AjaxResult remove(@PathVariable Long feedbackId) {
        return toAjax(feedbackService.deleteFeedbackById(feedbackId, SecurityUtils.getUserId()));
    }

    /**
     * 校验用户可查看整个班级的反馈：仅管理员或该班教师。
     *
     * @param classId 班级ID
     * @param userId  当前用户ID
     * @throws ServiceException 无访问权限
     */
    private void requireClassTeacherAccess(Long classId, Long userId) {
        if (SecurityUtils.isAdmin() || isClassTeacher(classId, userId)) {
            return;
        }
        throw new ServiceException("无权查看该班级的反馈");
    }

    /**
     * 校验用户可查看单条反馈：管理员、该班教师或反馈提交人本人。
     *
     * @param vo     反馈详情
     * @param userId 当前用户ID
     * @throws ServiceException 反馈不存在或无访问权限
     */
    private void requireFeedbackAccess(AiFeedbackVO vo, Long userId) {
        if (vo == null) {
            throw new ServiceException("反馈不存在");
        }
        if (SecurityUtils.isAdmin()
                || Objects.equals(vo.getParentUserId(), userId)
                || isClassTeacher(vo.getClassId(), userId)) {
            return;
        }
        throw new ServiceException("无权访问该反馈");
    }

    /**
     * 判断用户是否为指定班级的教师。
     *
     * @param classId 班级ID
     * @param userId  用户ID
     * @return 是班级教师返回 true
     */
    private boolean isClassTeacher(Long classId, Long userId) {
        if (classId == null || userId == null) {
            return false;
        }
        AiClass cls = classMapper.selectByClassId(classId);
        return cls != null && Objects.equals(cls.getTeacherUserId(), userId);
    }

    /**
     * 判断用户是否为指定学生的家长。
     *
     * @param studentUserId 学生用户ID
     * @param userId        当前用户ID
     * @return 是该学生家长返回 true
     */
    private boolean isParentOfStudent(Long studentUserId, Long userId) {
        if (studentUserId == null || userId == null) {
            return false;
        }
        return parentStudentMapper.selectByParentAndStudent(userId, studentUserId) != null;
    }
}
