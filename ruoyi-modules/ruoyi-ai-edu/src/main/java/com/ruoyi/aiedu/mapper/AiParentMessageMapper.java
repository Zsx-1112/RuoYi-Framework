package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiParentMessage;
import com.ruoyi.aiedu.domain.vo.AiParentMessageVO;
import com.ruoyi.aiedu.domain.vo.ContactVO;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AiParentMessageMapper {
    AiParentMessageVO selectMessageById(Long messageId);

    List<AiParentMessageVO> selectConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    List<AiParentMessageVO> selectUnreadByReceiver(Long receiverId);

    int insertMessage(AiParentMessage message);

    int markAsRead(@Param("messageId") Long messageId, @Param("receiverId") Long receiverId);

    int markAllAsRead(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);

    int countUnread(Long receiverId);

    List<ContactVO> selectContacts(Long userId);
}
