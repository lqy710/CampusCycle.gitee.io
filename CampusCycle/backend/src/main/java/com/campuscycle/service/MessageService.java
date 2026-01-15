package com.campuscycle.service;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.MessageDTO;
import com.campuscycle.entity.Message;
import com.campuscycle.entity.User;

import java.util.List;

/**
 * 消息服务层接口
 */
public interface MessageService {
    
    /**
     * 发送消息
     * @param sender 发送者
     * @param receiverId 接收者ID
     * @param content 消息内容
     * @return 发送的消息
     * @throws BusinessException 业务异常
     */
    MessageDTO sendMessage(User sender, Long receiverId, String content) throws BusinessException;
    
    /**
     * 发送消息（包含交易ID）
     * @param sender 发送者
     * @param receiverId 接收者ID
     * @param content 消息内容
     * @param transactionId 交易ID
     * @return 发送的消息
     * @throws BusinessException 业务异常
     */
    MessageDTO sendMessage(User sender, Long receiverId, String content, Long transactionId) throws BusinessException;
    
    /**
     * 获取两个用户之间的消息列表
     * @param currentUser 当前用户
     * @param otherUserId 对方用户ID
     * @return 消息列表
     * @throws BusinessException 业务异常
     */
    List<MessageDTO> getMessagesBetweenUsers(User currentUser, Long otherUserId) throws BusinessException;
    
    /**
     * 获取用户的未读消息数量
     * @param user 用户
     * @return 未读消息数量
     */
    long getUnreadMessageCount(User user);
    
    /**
     * 将消息标记为已读
     * @param currentUser 当前用户
     * @param senderId 发送者ID
     * @return 更新的数量
     * @throws BusinessException 业务异常
     */
    int markMessagesAsRead(User currentUser, Long senderId) throws BusinessException;
    
    /**
     * 将Message实体转换为MessageDTO
     * @param message Message实体
     * @return MessageDTO
     */
    MessageDTO convertToDTO(Message message);
    
    /**
     * 获取用户的对话列表
     * @param user 用户
     * @return 对话列表
     */
    List<Object> getConversationList(User user);
}