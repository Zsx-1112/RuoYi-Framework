package com.ruoyi.aiedu.controller;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.aiedu.domain.AiParentMessage;
import com.ruoyi.aiedu.domain.dto.AiParentMessageSendDTO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiParentMessageService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.Objects;

@RestController
@RequestMapping("/message")
public class AiParentMessageController extends BaseController {

    private final IAiParentMessageService messageService;
    private final AiRateLimiter aiRateLimiter;

    public AiParentMessageController(IAiParentMessageService messageService, AiRateLimiter aiRateLimiter) {
        this.messageService = messageService;
        this.aiRateLimiter = aiRateLimiter;
    }

    @GetMapping("/contacts/{userId}")
    public AjaxResult contacts(@PathVariable Long userId) {
        requireSelfOrAdmin(userId);
        return success(messageService.selectContacts(userId));
    }

    @GetMapping("/conversation")
    public AjaxResult conversation(@RequestParam Long userId1, @RequestParam Long userId2) {
        requireParticipant(userId1, userId2);
        return success(messageService.selectConversation(userId1, userId2));
    }

    @GetMapping("/unread/{receiverId}")
    public AjaxResult unread(@PathVariable Long receiverId) {
        requireSelfOrAdmin(receiverId);
        return success(messageService.selectUnreadByReceiver(receiverId));
    }

    @GetMapping("/count/{receiverId}")
    public AjaxResult count(@PathVariable Long receiverId) {
        requireSelfOrAdmin(receiverId);
        return success(messageService.countUnread(receiverId));
    }

    @PostMapping
    public AjaxResult send(@Valid @RequestBody AiParentMessageSendDTO dto) {
        aiRateLimiter.enter("ai:message:send");
        AiParentMessage message = new AiParentMessage();
        message.setClassId(dto.getClassId());
        // 发送方强制取当前登录用户，禁止客户端伪造 senderId
        message.setSenderId(SecurityUtils.getUserId());
        message.setReceiverId(dto.getReceiverId());
        message.setContent(dto.getContent());
        message.setMsgType(dto.getMsgType());
        if (dto.getReceiverId() == null) {
            throw new ServiceException("接收人不能为空");
        }
        return success(messageService.sendMessage(message));
    }

    @PostMapping("/{messageId}/read")
    public AjaxResult markRead(@PathVariable Long messageId) {
        // 仅接收方可标记已读，SQL 侧同样按 receiver_id 过滤
        return toAjax(messageService.markAsRead(messageId, SecurityUtils.getUserId()));
    }

    @PostMapping("/read-all")
    public AjaxResult markAllRead(@RequestParam Long receiverId, @RequestParam Long senderId) {
        requireSelfOrAdmin(receiverId);
        messageService.markAllAsRead(receiverId, senderId);
        return success();
    }

    /**
     * 校验当前用户即为该用户本人（管理员放行）。
     *
     * @param userId 目标用户ID
     * @throws ServiceException 无权限
     */
    private void requireSelfOrAdmin(Long userId) {
        if (SecurityUtils.isAdmin()) {
            return;
        }
        if (!Objects.equals(userId, SecurityUtils.getUserId())) {
            throw new ServiceException("无权访问他人的家校消息");
        }
    }

    /**
     * 校验当前用户是会话双方之一（管理员放行），防止读取第三方私信。
     *
     * @param userId1 会话一方
     * @param userId2 会话另一方
     * @throws ServiceException 无权限
     */
    private void requireParticipant(Long userId1, Long userId2) {
        if (SecurityUtils.isAdmin()) {
            return;
        }
        Long currentUserId = SecurityUtils.getUserId();
        if (!Objects.equals(currentUserId, userId1) && !Objects.equals(currentUserId, userId2)) {
            throw new ServiceException("无权访问他人的家校消息");
        }
    }
}
