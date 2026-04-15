package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.MessageDTO;
import com.campuscycle.dto.SendMessageRequest;
import com.campuscycle.entity.User;
import com.campuscycle.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    /**
     * 发送消息
     */
    @PostMapping
    public ResponseResult<MessageDTO> sendMessage(
            @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal User user) {
        MessageDTO message = messageService.sendMessage(user, request.getReceiverId(), request.getContent());
        return ResponseResult.success(message);
    }
    
    /**
     * 获取两个用户之间的消息列表
     */
    @GetMapping("/conversation/{otherUserId}")
    public ResponseResult<List<MessageDTO>> getMessagesBetweenUsers(
            @PathVariable Long otherUserId,
            @AuthenticationPrincipal User user) {
        List<MessageDTO> messages = messageService.getMessagesBetweenUsers(user, otherUserId);
        return ResponseResult.success(messages);
    }
    
    /**
     * 获取用户的未读消息数量
     */
    @GetMapping("/unread/count")
    public ResponseResult<Long> getUnreadMessageCount(@AuthenticationPrincipal User user) {
        long count = messageService.getUnreadMessageCount(user);
        return ResponseResult.success(count);
    }
    
    /**
     * 将消息标记为已读
     */
    @PutMapping("/read")
    public ResponseResult<Integer> markMessagesAsRead(
            @RequestParam Long senderId,
            @AuthenticationPrincipal User user) {
        int count = messageService.markMessagesAsRead(user, senderId);
        return ResponseResult.success(count);
    }
    
    /**
     * 获取用户的对话列表
     */
    @GetMapping("/conversations")
    public ResponseResult<List<Object>> getConversationList(@AuthenticationPrincipal User user) {
        List<Object> conversationList = messageService.getConversationList(user);
        return ResponseResult.success(conversationList);
    }
    
    /**
     * 删除对话
     */
    @DeleteMapping("/conversation/{otherUserId}")
    public ResponseResult<Integer> deleteConversation(
            @PathVariable Long otherUserId,
            @AuthenticationPrincipal User user) {
        int deletedCount = messageService.deleteConversation(user, otherUserId);
        return ResponseResult.success(deletedCount);
    }
    
    /**
     * 撤回消息
     */
    @PutMapping("/recall/{messageId}")
    public ResponseResult<Boolean> recallMessage(
            @PathVariable Long messageId,
            @AuthenticationPrincipal User user) {
        boolean success = messageService.recallMessage(user, messageId);
        return ResponseResult.success(success);
    }
}