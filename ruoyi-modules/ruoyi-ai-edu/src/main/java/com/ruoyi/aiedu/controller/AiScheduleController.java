package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.aiedu.domain.AiSchedule;
import com.ruoyi.aiedu.domain.dto.AiScheduleBatchCreateDTO;
import com.ruoyi.aiedu.service.IAiScheduleService;
import com.ruoyi.aiedu.service.IAiClassSessionService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/schedule")
public class AiScheduleController extends BaseController {

    private final IAiScheduleService scheduleService;
    private final IAiClassSessionService sessionService;

    public AiScheduleController(IAiScheduleService scheduleService, IAiClassSessionService sessionService) {
        this.scheduleService = scheduleService;
        this.sessionService = sessionService;
    }

    @RequiresPermissions("aiedu:schedule:list")
    @GetMapping("/list")
    public TableDataInfo list(AiSchedule schedule) {
        startPage();
        List<com.ruoyi.aiedu.domain.vo.AiScheduleVO> list = scheduleService.selectScheduleList(schedule);
        return getDataTable(list);
    }

    @RequiresPermissions("aiedu:schedule:list")
    @GetMapping("/timetable/class/{classId}")
    public AjaxResult timetableByClass(@PathVariable Long classId) {
        return success(scheduleService.selectTimetableByClass(classId));
    }

    @RequiresPermissions("aiedu:schedule:list")
    @GetMapping("/timetable/teacher/{teacherUserId}")
    public AjaxResult timetableByTeacher(@PathVariable Long teacherUserId) {
        return success(scheduleService.selectTimetableByTeacher(teacherUserId));
    }

    @RequiresPermissions("aiedu:schedule:list")
    @GetMapping("/{scheduleId}")
    public AjaxResult getInfo(@PathVariable Long scheduleId) {
        return success(scheduleService.selectScheduleById(scheduleId));
    }

    @RequiresPermissions("aiedu:schedule:add")
    @PostMapping
    public AjaxResult add(@Valid @RequestBody AiSchedule schedule) {
        return toAjax(scheduleService.insertSchedule(schedule));
    }

    @RequiresPermissions("aiedu:schedule:add")
    @PostMapping("/batch")
    public AjaxResult batchAdd(@Valid @RequestBody AiScheduleBatchCreateDTO dto) {
        List<AiSchedule> schedules = dto.getSchedules().stream().map(s -> {
            AiSchedule entity = new AiSchedule();
            entity.setClassId(s.getClassId());
            entity.setSemesterId(s.getSemesterId());
            entity.setTeacherUserId(s.getTeacherUserId());
            entity.setSubject(s.getSubject());
            entity.setWeekday(s.getWeekday());
            entity.setLessonSlot(s.getLessonSlot());
            entity.setStartTime(s.getStartTime());
            entity.setEndTime(s.getEndTime());
            entity.setLocation(s.getLocation());
            entity.setRepeatType(s.getRepeatType());
            return entity;
        }).toList();
        return toAjax(scheduleService.batchInsertSchedules(schedules));
    }

    @RequiresPermissions("aiedu:schedule:edit")
    @PutMapping
    public AjaxResult edit(@RequestBody AiSchedule schedule) {
        return toAjax(scheduleService.updateSchedule(schedule));
    }

    @RequiresPermissions("aiedu:schedule:remove")
    @DeleteMapping("/{scheduleId}")
    public AjaxResult remove(@PathVariable Long scheduleId) {
        return toAjax(scheduleService.deleteScheduleById(scheduleId));
    }

    @RequiresPermissions("aiedu:schedule:generate")
    @PostMapping("/{scheduleId}/generate")
    public AjaxResult generateSessions(@PathVariable Long scheduleId) {
        return toAjax(sessionService.generateSessionsFromSchedule(scheduleId));
    }
}
