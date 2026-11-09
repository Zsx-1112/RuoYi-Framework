package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiParentMessage;
import com.ruoyi.aiedu.domain.vo.AiParentMessageVO;
import com.ruoyi.aiedu.domain.vo.ContactVO;

import java.util.List;

public interface IAiParentMessageService {
    AiParentMessageVO sendMessage(AiParentMessage message);

    List<AiParentMessageVO> selectConversation(Long userId1, Long userId2);

    List<AiParentMessageVO> selectUnreadByReceiver(Long receiverId);

    int markAsRead(Long messageId, Long receiverId);

    int markAllAsRead(Long receiverId, Long senderId);

    int countUnread(Long receiverId);

    List<ContactVO> selectContacts(Long userId);
}
