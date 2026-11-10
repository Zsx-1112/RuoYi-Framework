package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiParentMessage;
import com.ruoyi.aiedu.domain.vo.AiParentMessageVO;
import com.ruoyi.aiedu.domain.vo.ContactVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiParentMessageMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.service.IAiParentMessageService;
import com.ruoyi.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class AiParentMessageServiceImpl implements IAiParentMessageService {

    private final AiParentMessageMapper messageMapper;
    private final AiClassMapper classMapper;
    private final AiClassMemberMapper classMemberMapper;
    private final AiParentStudentMapper parentStudentMapper;

    public AiParentMessageServiceImpl(AiParentMessageMapper messageMapper, AiClassMapper classMapper,
                                      AiClassMemberMapper classMemberMapper,
                                      AiParentStudentMapper parentStudentMapper) {
        this.messageMapper = messageMapper;
        this.classMapper = classMapper;
        this.classMemberMapper = classMemberMapper;
        this.parentStudentMapper = parentStudentMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiParentMessageVO sendMessage(AiParentMessage message) {
        validateSend(message);
        messageMapper.insertMessage(message);
        return messageMapper.selectMessageById(message.getMessageId());
    }

    /**
     * 家校消息发送校验：双方都必须是该班级的教师、在班学生或学生家长。
     */
    private void validateSend(AiParentMessage message) {
        if (message.getClassId() == null) {
            throw new ServiceException("班级不能为空");
        }
        if (message.getSenderId() == null || message.getReceiverId() == null) {
            throw new ServiceException("发送人和接收人不能为空");
        }
        if (Objects.equals(message.getSenderId(), message.getReceiverId())) {
            throw new ServiceException("不能给自己发送消息");
        }
        if (message.getContent() == null || message.getContent().trim().isEmpty()) {
            throw new ServiceException("消息内容不能为空");
        }
        if (message.getContent().length() > 1000) {
            throw new ServiceException("消息内容不能超过 1000 字");
        }
        AiClass clazz = classMapper.selectByClassId(message.getClassId());
        if (clazz == null) {
            throw new ServiceException("班级不存在");
        }
        if (!isClassParticipant(message.getSenderId(), message.getClassId())) {
            throw new ServiceException("无权向该班级发送消息");
        }
        if (!isClassParticipant(message.getReceiverId(), message.getClassId())) {
            throw new ServiceException("接收人不在该班级中");
        }
    }

    /**
     * 判断用户是否为班级教师、在班学生或该班学生家长。
     */
    private boolean isClassParticipant(Long userId, Long classId) {
        AiClass clazz = classMapper.selectByClassId(classId);
        if (clazz != null && Objects.equals(clazz.getTeacherUserId(), userId)) {
            return true;
        }
        AiClassMember member = classMemberMapper.selectByClassAndStudent(classId, userId);
        if (member != null && member.getStatus() != null && member.getStatus().intValue() == 1) {
            return true;
        }
        return parentStudentMapper.countByParentAndClass(userId, classId) > 0;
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
