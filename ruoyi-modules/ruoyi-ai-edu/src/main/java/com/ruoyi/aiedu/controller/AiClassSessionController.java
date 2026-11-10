package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.aiedu.domain.AiClassSession;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.aiedu.domain.dto.AiClassSessionStartDTO;
import com.ruoyi.aiedu.service.IAiClassSessionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.security.utils.SecurityUtils;
import jakarta.validation.Valid;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/session")
public class AiClassSessionController extends BaseController {

    private final IAiClassSessionService sessionService;

    public AiClassSessionController(IAiClassSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @RequiresPermissions("aiedu:session:list")
    @GetMapping("/list")
    public TableDataInfo list(AiClassSession session) {
        startPage();
        List<com.ruoyi.aiedu.domain.vo.AiClassSessionVO> list = sessionService.selectSessionList(session);
        return getDataTable(list);
    }

    @RequiresPermissions("aiedu:session:list")
    @GetMapping("/today/{teacherUserId}")
    public AjaxResult today(@PathVariable Long teacherUserId) {
        return success(sessionService.selectTodaySessions(teacherUserId));
    }

    @RequiresPermissions("aiedu:session:list")
    @GetMapping("/{sessionId}")
    public AjaxResult getInfo(@PathVariable Long sessionId) {
        return success(sessionService.selectSessionById(sessionId));
    }

    @RequiresPermissions("aiedu:session:start")
    @PostMapping("/start")
    public AjaxResult start(@Valid @RequestBody AiClassSessionStartDTO dto) {
        return success(sessionService.startSession(dto.getSessionId(), dto.getTopic()));
    }

    @RequiresPermissions("aiedu:session:end")
    @PostMapping("/{sessionId}/end")
    public AjaxResult end(@PathVariable Long sessionId) {
        return success(sessionService.endSession(sessionId));
    }

    @RequiresPermissions("aiedu:session:end")
    @PostMapping("/{sessionId}/cancel")
    public AjaxResult cancel(@PathVariable Long sessionId) {
        return toAjax(sessionService.cancelSession(sessionId));
    }

    /**
     * 学生/家长课表。
     */
    @GetMapping("/student/list")
    public AjaxResult studentList(@RequestParam(required = false) Long classId,
                                  @RequestParam(required = false)
                                  @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        return success(sessionService.selectStudentSessionList(SecurityUtils.getUserId(), classId, date));
    }

    /**
     * 学生/家长课时详情。
     */
    @GetMapping("/student/{sessionId}")
    public AjaxResult studentDetail(@PathVariable Long sessionId) {
        return success(sessionService.selectStudentSessionById(sessionId, SecurityUtils.getUserId()));
    }

    /**
     * 管理员/教师手动触发滚动生成（便于验证，不必等到定时任务）。
     *
     * <p>管理员生成全部排课；教师只生成本人所带班级的课时。</p>
     */
    @RequiresPermissions("aiedu:schedule:generate")
    @PostMapping("/generate-all")
    public AjaxResult generateAll() {
        return success(sessionService.generateRollingSessions(SecurityUtils.getUserId()));
    }
}
