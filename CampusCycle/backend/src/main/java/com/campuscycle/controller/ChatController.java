package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.AiChatHistory;
import com.campuscycle.entity.User;
import com.campuscycle.repository.AiChatHistoryRepository;
import com.campuscycle.service.AiCustomerService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private AiCustomerService aiCustomerService;

    @Autowired
    private AiChatHistoryRepository aiChatHistoryRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Data
    public static class ChatRequest {
        private String message;
        private List<AiCustomerService.ChatMessage> history;
    }

    @Data
    public static class ChatResponse {
        private String reply;
    }

    @PostMapping
    public ResponseResult<ChatResponse> chat(@RequestBody ChatRequest request, @AuthenticationPrincipal User user) {
        try {
            if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
                return ResponseResult.error(400, "消息不能为空");
            }

            String reply = aiCustomerService.chat(request.getMessage(), request.getHistory());

            ChatResponse response = new ChatResponse();
            response.setReply(reply);

            if (user != null) {
                try {
                    AiChatHistory chatHistory = new AiChatHistory();
                    chatHistory.setUser(user);

                    List<AiCustomerService.ChatMessage> fullHistory = request.getHistory();
                    if (fullHistory == null) {
                        fullHistory = new java.util.ArrayList<>();
                    }

                    AiCustomerService.ChatMessage userMsg = new AiCustomerService.ChatMessage();
                    userMsg.setRole("user");
                    userMsg.setContent(request.getMessage());
                    fullHistory.add(userMsg);

                    AiCustomerService.ChatMessage assistantMsg = new AiCustomerService.ChatMessage();
                    assistantMsg.setRole("assistant");
                    assistantMsg.setContent(reply);
                    fullHistory.add(assistantMsg);

                    String chatContentJson = objectMapper.writeValueAsString(fullHistory);
                    chatHistory.setChatContent(chatContentJson);

                    aiChatHistoryRepository.save(chatHistory);
                    log.info("保存AI聊天记录成功，用户ID: {}", user.getId());
                } catch (JsonProcessingException e) {
                    log.error("保存AI聊天记录失败，JSON序列化错误: {}", e.getMessage());
                }
            }

            return ResponseResult.success(response);
        } catch (IllegalStateException e) {
            log.error("AI客服功能未启用: {}", e.getMessage());
            return ResponseResult.error(503, "AI客服功能未启用");
        } catch (Exception e) {
            log.error("AI客服响应失败: {}", e.getMessage(), e);
            return ResponseResult.error(500, "AI客服响应失败：" + e.getMessage());
        }
    }
}
