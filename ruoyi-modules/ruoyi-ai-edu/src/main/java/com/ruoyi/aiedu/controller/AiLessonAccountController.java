package com.ruoyi.aiedu.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.dto.AiLessonAdjustDTO;
import com.ruoyi.aiedu.service.IAiLessonAccountService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;

import jakarta.validation.Valid;

/**
 * 班级课时账户接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/lesson/account")
public class AiLessonAccountController extends BaseController {

    private final IAiLessonAccountService lessonAccountService;

    public AiLessonAccountController(IAiLessonAccountService lessonAccountService) {
        this.lessonAccountService = lessonAccountService;
    }

    /**
     * 教师/管理员为学生充值或扣减课时。
     */
    @RequiresPermissions("aiedu:lesson:adjust")
    @Log(title = "课时管理", businessType = BusinessType.UPDATE)
    @PostMapping("/adjust")
    public AjaxResult adjust(@Valid @RequestBody AiLessonAdjustDTO dto) {
        return toAjax(lessonAccountService.adjustLesson(dto.getClassId(), dto.getStudentUserId(),
                dto.getChangeLessons(), dto.getRemark(), SecurityUtils.getUserId()));
    }

    /**
     * 课时调整流水。
     */
    @RequiresPermissions("aiedu:lesson:adjust")
    @GetMapping("/logs")
    public TableDataInfo logs(@RequestParam Long classId, @RequestParam Long studentUserId) {
        startPage();
        return getDataTable(lessonAccountService.selectLogs(classId, studentUserId, SecurityUtils.getUserId()));
    }
}
