package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.aiedu.domain.AiAttendance;
import com.ruoyi.aiedu.domain.dto.AiAttendanceCheckinDTO;
import com.ruoyi.aiedu.domain.dto.AiAttendanceManualDTO;
import com.ruoyi.aiedu.service.IAiAttendanceService;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/attendance")
public class AiAttendanceController extends BaseController {

    private final IAiAttendanceService attendanceService;

    public AiAttendanceController(IAiAttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/session/{sessionId}")
    public AjaxResult sessionAttendance(@PathVariable Long sessionId) {
        return success(attendanceService.selectSessionAttendance(sessionId, SecurityUtils.getUserId()));
    }

    @GetMapping("/list")
    public TableDataInfo list(AiAttendance attendance) {
        // 非管理员限定为：自己的考勤，或自己所带班级的考勤
        if (!SecurityUtils.isAdmin()) {
            attendance.setScopeUserId(SecurityUtils.getUserId());
        }
        startPage();
        List<com.ruoyi.aiedu.domain.vo.AiAttendanceVO> list = attendanceService.selectAttendanceList(attendance);
        return getDataTable(list);
    }

    @Log(title = "考勤管理", businessType = BusinessType.INSERT)
    @PostMapping("/checkin")
    public AjaxResult checkin(@Valid @RequestBody AiAttendanceCheckinDTO dto) {
        return success(attendanceService.checkinWithDeduct(dto.getSessionId(), dto.getStudentUserId(),
                dto.getSource(), SecurityUtils.getUserId()));
    }

    @Log(title = "考勤管理", businessType = BusinessType.UPDATE)
    @PostMapping("/manual")
    public AjaxResult manualBatch(@Valid @RequestBody AiAttendanceManualDTO dto) {
        return toAjax(attendanceService.batchManualAttendance(dto.getSessionId(), dto.getClassId(), dto.getItems(),
                SecurityUtils.getUserId()));
    }
}
