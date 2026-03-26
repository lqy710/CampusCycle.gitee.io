package com.campuscycle.controller;

import com.campuscycle.dto.MessageDTO;
import com.campuscycle.entity.User;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class WebSocketController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserRepository userRepository;

    /**
     * 处理客户端发送的消息
     */
    @MessageMapping("/chat/send")
    public void handleChatMessage(@Payload Map<String, Object> messageData) {
        try {
            Long senderId = Long.valueOf(messageData.get("senderId").toString());
            Long receiverId = Long.valueOf(messageData.get("receiverId").toString());
            String content = messageData.get("content").toString();

            User sender = userRepository.findById(senderId)
                    .orElseThrow(() -> new RuntimeException("发送者不存在"));

            MessageDTO messageDTO = messageService.sendMessage(sender, receiverId, content);

            messagingTemplate.convertAndSendToUser(
                    receiverId.toString(),
                    "/queue/messages",
                    messageDTO
            );

            messagingTemplate.convertAndSendToUser(
                    String.valueOf(senderId),
                    "/queue/messages",
                    messageDTO
            );
        } catch (Exception e) {
            System.err.println("WebSocket消息处理异常:");
            e.printStackTrace();
        }
    }

    /**
     * 处理心跳消息
     */
    @MessageMapping("/chat/ping")
    public void handlePing(org.springframework.messaging.simp.SimpMessageHeaderAccessor headerAccessor) {
        // 从消息头获取用户信息
        java.security.Principal principal = headerAccessor.getUser();
        if (principal == null) {
            System.err.println("WebSocket心跳失败：用户未认证");
            return;
        }
        
        // 从principal获取User对象
        com.campuscycle.config.UserHandshakeHandler.UserPrincipal userPrincipal = null;
        if (principal instanceof com.campuscycle.config.UserHandshakeHandler.UserPrincipal) {
            userPrincipal = (com.campuscycle.config.UserHandshakeHandler.UserPrincipal) principal;
        } else {
            System.err.println("WebSocket心跳失败：用户认证类型错误");
            return;
        }
        
        User user = userPrincipal.getUser();
        if (user == null || user.getId() == null) {
            System.err.println("WebSocket心跳失败：用户信息不完整");
            return;
        }
        
        messagingTemplate.convertAndSendToUser(
                user.getId().toString(),
                "/queue/ping",
                Map.of("type", "pong", "timestamp", System.currentTimeMillis())
        );
    }
}
