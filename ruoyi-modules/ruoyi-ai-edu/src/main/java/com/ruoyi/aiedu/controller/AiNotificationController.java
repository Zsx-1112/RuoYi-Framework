package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.aiedu.domain.AiNotification;
import com.ruoyi.aiedu.domain.dto.AiNotificationCreateDTO;
import com.ruoyi.aiedu.service.IAiNotificationService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/notification")
public class AiNotificationController extends BaseController {

    private final IAiNotificationService notificationService;

    public AiNotificationController(IAiNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/list")
    public TableDataInfo list(AiNotification notification) {
        startPage();
        List<com.ruoyi.aiedu.domain.vo.AiNotificationVO> list = notificationService.selectNotificationList(notification);
        return getDataTable(list);
    }

    @GetMapping("/class/{classId}")
    public AjaxResult byClass(@PathVariable Long classId) {
        return success(notificationService.selectByClassId(classId));
    }

    @GetMapping("/{notificationId}")
    public AjaxResult getInfo(@PathVariable Long notificationId) {
        return success(notificationService.selectNotificationById(notificationId));
    }

    @PostMapping("/draft")
    public AjaxResult saveDraft(@Valid @RequestBody AiNotificationCreateDTO dto) {
        AiNotification notification = new AiNotification();
        notification.setTeacherUserId(SecurityUtils.getUserId());
        notification.setClassId(dto.getClassId());
        notification.setTitle(dto.getTitle());
        notification.setContent(dto.getContent());
        notification.setPriority(dto.getPriority());
        return toAjax(notificationService.insertDraft(notification));
    }

    @PostMapping("/{notificationId}/publish")
    public AjaxResult publish(@PathVariable Long notificationId) {
        return toAjax(notificationService.publish(notificationId));
    }

    @PutMapping
    public AjaxResult edit(@RequestBody AiNotification notification) {
        return toAjax(notificationService.updateNotification(notification));
    }

    @PostMapping("/{notificationId}/archive")
    public AjaxResult archive(@PathVariable Long notificationId) {
        return toAjax(notificationService.archive(notificationId));
    }

    @DeleteMapping("/{notificationId}")
    public AjaxResult remove(@PathVariable Long notificationId) {
        return toAjax(notificationService.deleteNotificationById(notificationId));
    }
}
