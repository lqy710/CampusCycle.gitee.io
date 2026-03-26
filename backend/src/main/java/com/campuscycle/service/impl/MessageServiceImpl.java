package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.MessageDTO;
import com.campuscycle.entity.Message;
import com.campuscycle.entity.User;
import com.campuscycle.repository.MessageRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 消息服务层实现类
 */
@Service
@Transactional
public class MessageServiceImpl implements MessageService {
    private static final Logger log = LoggerFactory.getLogger(MessageServiceImpl.class);
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 发送消息
     */
    @Override
    public MessageDTO sendMessage(User sender, Long receiverId, String content) throws BusinessException {
        return sendMessage(sender, receiverId, content, null);
    }
    
    /**
     * 发送消息（包含交易ID）
     */
    @Override
    public MessageDTO sendMessage(User sender, Long receiverId, String content, Long transactionId) throws BusinessException {
        // 获取接收者
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new BusinessException("接收者不存在"));
        
        // 检查是否是给自己发送消息
        if (sender.getId().equals(receiverId)) {
            throw new BusinessException("不能给自己发送消息");
        }
        
        // 创建消息
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        message.setTransactionId(transactionId);
        message.setIsRead(0); // 未读
        
        // 保存消息
        Message savedMessage = messageRepository.save(message);
        
        return convertToDTO(savedMessage);
    }
    
    /**
     * 获取两个用户之间的消息列表
     */
    @Override
    public List<MessageDTO> getMessagesBetweenUsers(User currentUser, Long otherUserId) throws BusinessException {
        // 获取对方用户
        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new BusinessException(400, "用户不存在"));
        
        // 获取消息列表
        List<Message> messages = messageRepository.findBySenderAndReceiverOrSenderAndReceiverOrderByCreatedAtAsc(
                currentUser, otherUser, otherUser, currentUser);
        
        // 将对方发送的未读消息标记为已读
        messageRepository.updateByReceiverAndSenderAndIsRead(currentUser, otherUser, 1);
        
        // 转换为DTO
        List<MessageDTO> messageDTOs = new ArrayList<>();
        for (Message message : messages) {
            messageDTOs.add(convertToDTO(message));
        }
        
        return messageDTOs;
    }
    
    /**
     * 获取用户的未读消息数量
     */
    @Override
    public long getUnreadMessageCount(User user) {
        return messageRepository.countByReceiverAndIsRead(user, 0);
    }
    
    /**
     * 将消息标记为已读
     */
    @Override
    public int markMessagesAsRead(User currentUser, Long senderId) throws BusinessException {
        // 获取发送者
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new BusinessException("发送者不存在"));
        
        // 标记为已读，第三个参数是消息的当前状态（0-未读），表示只更新未读消息
        return messageRepository.updateByReceiverAndSenderAndIsRead(currentUser, sender, 0);
    }
    
    /**
     * 获取用户的对话列表
     */
    @Override
    public List<Object> getConversationList(User user) {
        // 获取每个对话的最后一条消息
        List<Message> lastMessages = messageRepository.findLastMessagesForConversations(user.getId());
        
        List<Object> conversationList = new ArrayList<>();
        
        // 遍历最后一条消息，构建对话列表
        for (Message message : lastMessages) {
            try {
                // 确定对话的另一方用户
                User otherUser = null;
                
                // 检查消息的发送者和接收者是否存在
                if (message.getSender() == null || message.getReceiver() == null) {
                    // 如果发送者或接收者为null，跳过这条消息
                    continue;
                }
                
                if (message.getSender().getId().equals(user.getId())) {
                    // 消息是当前用户发送的，对方是接收者
                    otherUser = message.getReceiver();
                } else {
                    // 消息是对方发送的，对方是发送者
                    otherUser = message.getSender();
                }
                
                // 如果对方用户为null，跳过这条消息
                if (otherUser == null) {
                    continue;
                }
                
                // 获取当前用户与对方用户之间的未读消息数量
                long unreadCount = messageRepository.countByReceiverAndSenderAndIsRead(user, otherUser, 0);
                
                // 构建对话对象
                java.util.Map<String, Object> conversation = new java.util.HashMap<>();
                conversation.put("id", otherUser.getId());
                // 只返回必要的用户信息，避免Hibernate代理对象序列化问题
                java.util.Map<String, Object> userInfo = new java.util.HashMap<>();
                userInfo.put("id", otherUser.getId());
                userInfo.put("username", otherUser.getUsername());
                userInfo.put("avatar", otherUser.getAvatar());
                conversation.put("user", userInfo);
                conversation.put("lastMessage", convertToDTO(message));
                conversation.put("lastMessageTime", message.getCreatedAt());
                conversation.put("unreadCount", unreadCount);
                
                conversationList.add(conversation);
            } catch (Exception e) {
                // 处理单个消息的异常，避免影响整个列表的获取
                log.error("处理消息时发生异常，消息ID: {}", message.getId(), e);
                continue;
            }
        }
        
        return conversationList;
    }
    
    /**
     * 将Message实体转换为MessageDTO
     * @param message Message实体
     * @return MessageDTO
     */
    @Override
    public MessageDTO convertToDTO(Message message) {
        MessageDTO messageDTO = new MessageDTO();
        BeanUtils.copyProperties(message, messageDTO);
        
        // 设置发送者信息
        if (message.getSender() != null) {
            messageDTO.setSenderId(message.getSender().getId());
            messageDTO.setSenderName(message.getSender().getUsername());
        }
        
        // 设置接收者信息
        if (message.getReceiver() != null) {
            messageDTO.setReceiverId(message.getReceiver().getId());
            messageDTO.setReceiverName(message.getReceiver().getUsername());
        }
        
        return messageDTO;
    }
    
    /**
     * 删除与指定用户的对话
     */
    @Override
    public int deleteConversation(User currentUser, Long otherUserId) throws BusinessException {
        // 获取对方用户
        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 删除两个用户之间的所有消息
        List<Message> messagesToDelete = messageRepository.findBySenderAndReceiverOrSenderAndReceiverOrderByCreatedAtAsc(
                currentUser, otherUser, otherUser, currentUser);
        
        messageRepository.deleteAll(messagesToDelete);
        
        return messagesToDelete.size();
    }
    
    /**
     * 撤回消息
     */
    @Override
    public boolean recallMessage(User currentUser, Long messageId) throws BusinessException {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new BusinessException("消息不存在"));
        
        if (!message.getSender().getId().equals(currentUser.getId())) {
            throw new BusinessException("无权限撤回此消息");
        }
        
        if (message.getStatus() == 1) {
            throw new BusinessException("消息已被撤回");
        }
        
        long timeDiff = System.currentTimeMillis() - message.getCreatedAt().getTime();
        long twoMinutesInMillis = 2 * 60 * 1000;
        
        if (timeDiff > twoMinutesInMillis) {
            throw new BusinessException("消息发送超过2分钟，无法撤回");
        }
        
        int updatedCount = messageRepository.recallMessage(messageId, currentUser.getId());
        
        if (updatedCount == 0) {
            throw new BusinessException("撤回失败，消息不存在或无权限撤回");
        }
        
        return true;
    }
    
    @Override
    public void deleteMessage(Long messageId) throws BusinessException {
        messageRepository.findById(messageId)
                .orElseThrow(() -> new BusinessException("消息不存在"));
        
        messageRepository.deleteMessage(messageId);
    }
    
    @Override
    public java.util.Map<String, Object> getMessageStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        long totalMessages = messageRepository.count();
        
        stats.put("totalMessages", totalMessages);
        stats.put("reportedMessages", 0);
        stats.put("blockedMessages", 0);
        stats.put("growthRate", 0);
        
        return stats;
    }
    
    @Override
    public java.util.Map<String, Object> getAllMessages(int page, int size, String search) {
        java.util.List<Message> allMessages;
        
        if (search != null && !search.trim().isEmpty()) {
            allMessages = messageRepository.searchByContent(search);
        } else {
            allMessages = messageRepository.findAllOrderByCreatedAtDesc();
        }
        
        int total = allMessages.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        java.util.List<Message> pageMessages = new java.util.ArrayList<>();
        if (start < total) {
            pageMessages = allMessages.subList(start, end);
        }
        
        java.util.List<java.util.Map<String, Object>> messageList = new java.util.ArrayList<>();
        for (Message message : pageMessages) {
            java.util.Map<String, Object> messageMap = new java.util.HashMap<>();
            messageMap.put("id", message.getId());
            messageMap.put("content", message.getContent());
            messageMap.put("isRead", message.getIsRead());
            messageMap.put("status", message.getStatus());
            messageMap.put("createdAt", message.getCreatedAt());
            messageMap.put("transactionId", message.getTransactionId());
            
            if (message.getSender() != null) {
                messageMap.put("senderId", message.getSender().getId());
                messageMap.put("senderName", message.getSender().getUsername());
                messageMap.put("senderAvatar", message.getSender().getAvatar());
            }
            
            if (message.getReceiver() != null) {
                messageMap.put("receiverId", message.getReceiver().getId());
                messageMap.put("receiverName", message.getReceiver().getUsername());
                messageMap.put("receiverAvatar", message.getReceiver().getAvatar());
            }
            
            messageList.add(messageMap);
        }
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", messageList);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return result;
    }
}