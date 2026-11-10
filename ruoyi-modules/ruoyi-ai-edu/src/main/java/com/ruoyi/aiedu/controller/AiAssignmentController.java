package com.ruoyi.aiedu.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.dto.AiAssignmentPublishDTO;
import com.ruoyi.aiedu.domain.dto.AiAssignmentUpdateDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionRejectDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionReviewDTO;
import com.ruoyi.aiedu.domain.dto.AiSubmissionSubmitDTO;
import com.ruoyi.aiedu.domain.vo.AiAssignmentVO;
import com.ruoyi.aiedu.domain.vo.AiSubmissionVO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiAssignmentService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * 教师协同 - 作业接口。
 *
 * <p>路径规划：
 * <ul>
 *   <li>/teacher/assignment - 教师侧（布置、查询、撤回、批改）</li>
 *   <li>/student/assignment - 学生侧（待办、提交、查看）</li>
 * </ul>
 *
 * @author ruoyi
 */
@RestController
public class AiAssignmentController extends BaseController {

    @Autowired
    private IAiAssignmentService aiAssignmentService;

    @Autowired
    private AiRateLimiter aiRateLimiter;

    // -------------------- 教师侧 --------------------

    @Log(title = "作业管理", businessType = BusinessType.INSERT)
    @PostMapping("/teacher/assignment")
    public AjaxResult publish(@Validated @RequestBody AiAssignmentPublishDTO dto) {
        aiRateLimiter.enter("ai:teacher:assignment:publish");
        return success(aiAssignmentService.publish(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @GetMapping("/teacher/assignment/list")
    public AjaxResult teacherList(@RequestParam(required = false) Long classId) {
        return success(aiAssignmentService.teacherAssignments(SecurityUtils.getUserId(), classId));
    }

    @GetMapping("/teacher/assignment/{assignmentId}")
    public AjaxResult detail(@PathVariable Long assignmentId) {
        return success(aiAssignmentService.assignmentDetail(SecurityUtils.getUserId(), assignmentId));
    }

    @Log(title = "作业管理", businessType = BusinessType.UPDATE)
    @PostMapping("/teacher/assignment/{assignmentId}/withdraw")
    public AjaxResult withdraw(@PathVariable Long assignmentId) {
        aiRateLimiter.enter("ai:teacher:assignment:withdraw");
        return success(aiAssignmentService.withdraw(SecurityUtils.getUserId(), SecurityUtils.getUsername(), assignmentId));
    }

    @PostMapping("/teacher/assignment/update")
    public AjaxResult updateAssignment(@Validated @RequestBody AiAssignmentUpdateDTO dto) {
        return success(aiAssignmentService.updateAssignment(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @GetMapping("/teacher/assignment/{assignmentId}/submissions")
    public AjaxResult submissions(@PathVariable Long assignmentId) {
        return success(aiAssignmentService.assignmentSubmissions(SecurityUtils.getUserId(), assignmentId));
    }

    @PostMapping("/teacher/assignment/review")
    public AjaxResult review(@Validated @RequestBody AiSubmissionReviewDTO dto) {
        return success(aiAssignmentService.review(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    /**
     * 打回提交：学生可修改后重新提交，上一轮评分作废。
     */
    @Log(title = "作业打回", businessType = BusinessType.UPDATE)
    @PostMapping("/teacher/assignment/submission/reject")
    public AjaxResult reject(@Validated @RequestBody AiSubmissionRejectDTO dto) {
        return success(aiAssignmentService.reject(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    /**
     * 手动触发截止扫描（管理员/运维用，正常由定时任务执行）。
     */
    @Log(title = "作业自动截止", businessType = BusinessType.UPDATE)
    @PostMapping("/teacher/assignment/close-expired")
    public AjaxResult closeExpired() {
        if (!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
            return error("仅管理员可手动触发");
        }
        return success(aiAssignmentService.closeExpiredAssignments());
    }

    // -------------------- 学生侧 --------------------

    @GetMapping("/student/assignment/activeList")
    public AjaxResult studentActiveAssignments() {
        return success(aiAssignmentService.studentActiveAssignments(SecurityUtils.getUserId()));
    }

    @GetMapping("/student/assignment/myList")
    public AjaxResult studentAllAssignments() {
        return success(aiAssignmentService.studentAllAssignments(SecurityUtils.getUserId()));
    }

    @PostMapping("/student/assignment/submit")
    public AjaxResult submit(@Validated @RequestBody AiSubmissionSubmitDTO dto) {
        return success(aiAssignmentService.submit(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    /**
     * 学生查看作业详情（含题目等内容），需为该班在班成员。
     */
    @GetMapping("/student/assignment/{assignmentId}")
    public AjaxResult studentDetail(@PathVariable Long assignmentId) {
        return success(aiAssignmentService.studentAssignmentDetail(SecurityUtils.getUserId(), assignmentId));
    }

    @GetMapping("/student/assignment/{assignmentId}/mine")
    public AjaxResult mySubmission(@PathVariable Long assignmentId) {
        return success(aiAssignmentService.mySubmission(SecurityUtils.getUserId(), assignmentId));
    }
}
