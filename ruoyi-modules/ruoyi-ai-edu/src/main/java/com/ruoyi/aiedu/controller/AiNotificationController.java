package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.aiedu.domain.AiNotification;
import com.ruoyi.aiedu.domain.dto.AiNotificationCreateDTO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiNotificationService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/notification")
public class AiNotificationController extends BaseController {

    private final IAiNotificationService notificationService;
    private final AiRateLimiter aiRateLimiter;

    public AiNotificationController(IAiNotificationService notificationService, AiRateLimiter aiRateLimiter) {
        this.notificationService = notificationService;
        this.aiRateLimiter = aiRateLimiter;
    }

    @GetMapping("/list")
    public TableDataInfo list(AiNotification notification) {
        startPage();
        List<com.ruoyi.aiedu.domain.vo.AiNotificationVO> list = notificationService.selectNotificationList(notification);
        return getDataTable(list);
    }

    @GetMapping("/class/{classId}")
    public AjaxResult byClass(@PathVariable Long classId) {
        return success(notificationService.selectByClassId(classId, null));
    }

    @GetMapping("/{notificationId}")
    public AjaxResult getInfo(@PathVariable Long notificationId) {
        return success(notificationService.selectNotificationById(notificationId));
    }

    // ========== 学生/家长视角：我的通知 ==========

    @GetMapping("/my")
    public TableDataInfo myList(@RequestParam(required = false) Boolean unreadOnly) {
        startPage();
        List<com.ruoyi.aiedu.domain.vo.AiNotificationVO> list = notificationService.selectMyNotifications(
                SecurityUtils.getUserId(), Boolean.TRUE.equals(unreadOnly));
        return getDataTable(list);
    }

    @GetMapping("/my/unreadCount")
    public AjaxResult myUnreadCount() {
        return success(notificationService.countMyUnread(SecurityUtils.getUserId()));
    }

    @GetMapping("/my/{notificationId}")
    public AjaxResult myDetail(@PathVariable Long notificationId) {
        return success(notificationService.selectMyNotificationDetail(
                SecurityUtils.getUserId(), notificationId));
    }

    @PostMapping("/my/{notificationId}/read")
    public AjaxResult myRead(@PathVariable Long notificationId) {
        return toAjax(notificationService.markRead(SecurityUtils.getUserId(), notificationId));
    }

    @PostMapping("/my/read-all")
    public AjaxResult myReadAll() {
        notificationService.markAllRead(SecurityUtils.getUserId());
        return success();
    }

    @RequiresPermissions("aiedu:communication:publish")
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

    @RequiresPermissions("aiedu:communication:publish")
    @PostMapping("/{notificationId}/publish")
    public AjaxResult publish(@PathVariable Long notificationId) {
        aiRateLimiter.enter("ai:teacher:notification:publish");
        return toAjax(notificationService.publish(notificationId));
    }

    @RequiresPermissions("aiedu:communication:publish")
    @PutMapping
    public AjaxResult edit(@RequestBody AiNotification notification) {
        return toAjax(notificationService.updateNotification(notification));
    }

    @RequiresPermissions("aiedu:communication:publish")
    @PostMapping("/{notificationId}/archive")
    public AjaxResult archive(@PathVariable Long notificationId) {
        return toAjax(notificationService.archive(notificationId));
    }

    @RequiresPermissions("aiedu:communication:publish")
    @DeleteMapping("/{notificationId}")
    public AjaxResult remove(@PathVariable Long notificationId) {
        return toAjax(notificationService.deleteNotificationById(notificationId));
    }
}
