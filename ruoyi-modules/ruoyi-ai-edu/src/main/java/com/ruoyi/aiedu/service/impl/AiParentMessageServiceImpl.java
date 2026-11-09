package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiParentMessage;
import com.ruoyi.aiedu.domain.vo.AiParentMessageVO;
import com.ruoyi.aiedu.domain.vo.ContactVO;
import com.ruoyi.aiedu.mapper.AiParentMessageMapper;
import com.ruoyi.aiedu.service.IAiParentMessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AiParentMessageServiceImpl implements IAiParentMessageService {

    private final AiParentMessageMapper messageMapper;

    public AiParentMessageServiceImpl(AiParentMessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiParentMessageVO sendMessage(AiParentMessage message) {
        messageMapper.insertMessage(message);
        return messageMapper.selectMessageById(message.getMessageId());
    }

    @Override
    public List<AiParentMessageVO> selectConversation(Long userId1, Long userId2) {
        return messageMapper.selectConversation(userId1, userId2);
    }

    @Override
    public List<AiParentMessageVO> selectUnreadByReceiver(Long receiverId) {
        return messageMapper.selectUnreadByReceiver(receiverId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int markAsRead(Long messageId, Long receiverId) {
        return messageMapper.markAsRead(messageId, receiverId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int markAllAsRead(Long receiverId, Long senderId) {
        return messageMapper.markAllAsRead(receiverId, senderId);
    }

    @Override
    public int countUnread(Long receiverId) {
        return messageMapper.countUnread(receiverId);
    }

    @Override
    public List<ContactVO> selectContacts(Long userId) {
        return messageMapper.selectContacts(userId);
    }
}
