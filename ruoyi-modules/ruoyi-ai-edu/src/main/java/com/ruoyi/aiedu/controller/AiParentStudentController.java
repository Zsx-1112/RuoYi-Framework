package com.ruoyi.aiedu.controller;

import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.domain.dto.AiParentBindApplyDTO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiParentStudentService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/parent-student")
public class AiParentStudentController extends BaseController {

    private final IAiParentStudentService parentStudentService;
    private final AiRateLimiter aiRateLimiter;

    public AiParentStudentController(IAiParentStudentService parentStudentService,
                                     AiRateLimiter aiRateLimiter) {
        this.parentStudentService = parentStudentService;
        this.aiRateLimiter = aiRateLimiter;
    }

    @GetMapping("/by-parent/{parentUserId}")
    public AjaxResult byParent(@PathVariable Long parentUserId) {
        return success(parentStudentService.selectByParent(parentUserId));
    }

    @GetMapping("/by-student/{studentUserId}")
    public AjaxResult byStudent(@PathVariable Long studentUserId) {
        return success(parentStudentService.selectByStudent(studentUserId));
    }

    @GetMapping("/by-class/{classId}")
    public AjaxResult byClass(@PathVariable Long classId) {
        return success(parentStudentService.selectByClassId(classId));
    }

    @GetMapping("/parent-ids/{studentUserId}")
    public AjaxResult parentIds(@PathVariable Long studentUserId) {
        return success(parentStudentService.selectParentIdsByStudent(studentUserId));
    }

    /**
     * 家长提交绑定申请：提交后为「待确认」，学生本人或学生所在班级教师确认后生效。
     */
    @PostMapping("/apply")
    public AjaxResult apply(@Valid @RequestBody AiParentBindApplyDTO dto) {
        aiRateLimiter.enter("ai:parent:bind:apply");
        return toAjax(parentStudentService.apply(SecurityUtils.getUserId(), dto.getStudentPhone(), dto.getRelation()));
    }

    /**
     * 家长视角：我已确认生效的孩子列表。
     */
    @GetMapping("/children")
    public AjaxResult children() {
        return success(parentStudentService.selectMyChildren());
    }

    /**
     * 学生视角：等待我确认的绑定申请。
     */
    @GetMapping("/pending/my")
    public AjaxResult pendingMine() {
        return success(parentStudentService.selectMyPending());
    }

    /**
     * 教师视角：我班级学生待确认的绑定申请。
     */
    @GetMapping("/pending/teacher")
    public AjaxResult pendingForTeacher() {
        return success(parentStudentService.selectClassPending());
    }

    @PostMapping("/{id}/confirm")
    public AjaxResult confirm(@PathVariable Long id) {
        return toAjax(parentStudentService.confirm(SecurityUtils.getUserId(), SecurityUtils.getUsername(), id));
    }

    @PostMapping("/{id}/reject")
    public AjaxResult reject(@PathVariable Long id) {
        return toAjax(parentStudentService.reject(SecurityUtils.getUserId(), SecurityUtils.getUsername(), id));
    }

    /**
     * 教师/管理员直接绑定（视为已确认，直接生效）。
     */
    @PostMapping
    public AjaxResult bind(@RequestBody AiParentStudent record) {
        return toAjax(parentStudentService.bindRelation(record));
    }

    @DeleteMapping("/{id}")
    public AjaxResult unbind(@PathVariable Long id) {
        return toAjax(parentStudentService.unbindRelation(id));
    }
}
