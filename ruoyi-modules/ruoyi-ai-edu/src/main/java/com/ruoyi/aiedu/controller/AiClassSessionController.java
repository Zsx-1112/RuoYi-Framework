package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.aiedu.domain.AiClassSession;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.aiedu.domain.dto.AiClassSessionStartDTO;
import com.ruoyi.aiedu.service.IAiClassSessionService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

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
}
