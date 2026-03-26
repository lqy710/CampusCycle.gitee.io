package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.config.JwtConfig;
import com.campuscycle.entity.AiChatHistory;
import com.campuscycle.entity.User;
import com.campuscycle.repository.AiChatHistoryRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.AiCustomerService;
import com.campuscycle.utils.JwtUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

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

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    /**
     * 从请求头中获取当前登录用户
     * 由于/api/chat/**被配置为permitAll，@AuthenticationPrincipal可能为null
     * 需要手动从请求头解析JWT获取用户信息
     */
    private User getCurrentUser(HttpServletRequest request, User authUser) {
        // 如果@AuthenticationPrincipal已经注入了用户，直接返回
        if (authUser != null) {
            return authUser;
        }
        
        // 否则手动从请求头解析JWT
        String authorizationHeader = request.getHeader(JwtConfig.getHeaderName());
        if (authorizationHeader != null && authorizationHeader.startsWith(JwtConfig.getTokenPrefix())) {
            try {
                String token = authorizationHeader.substring(JwtConfig.getTokenPrefix().length());
                Long userId = jwtUtils.getUserIdFromToken(token);
                return userRepository.findById(userId).orElse(null);
            } catch (Exception e) {
                log.warn("解析JWT令牌失败: {}", e.getMessage());
            }
        }
        return null;
    }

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
    public ResponseResult<ChatResponse> chat(@RequestBody ChatRequest chatRequest, @AuthenticationPrincipal User authUser, HttpServletRequest httpRequest) {
        try {
            if (chatRequest.getMessage() == null || chatRequest.getMessage().trim().isEmpty()) {
                return ResponseResult.error(400, "消息不能为空");
            }

            // 获取当前登录用户（手动解析JWT，因为该接口允许匿名访问）
            User user = getCurrentUser(httpRequest, authUser);

            String reply = aiCustomerService.chat(chatRequest.getMessage(), chatRequest.getHistory());

            ChatResponse response = new ChatResponse();
            response.setReply(reply);

            if (user != null) {
                try {
                    AiChatHistory chatHistory = new AiChatHistory();
                    chatHistory.setUser(user);

                    List<AiCustomerService.ChatMessage> fullHistory = chatRequest.getHistory();
                    if (fullHistory == null) {
                        fullHistory = new java.util.ArrayList<>();
                    }

                    AiCustomerService.ChatMessage userMsg = new AiCustomerService.ChatMessage();
                    userMsg.setRole("user");
                    userMsg.setContent(chatRequest.getMessage());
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
            } else {
                log.warn("用户未登录，跳过保存AI聊天记录");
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

    @Data
    public static class SaveChatHistoryRequest {
        private String userMessage;
        private String assistantMessage;
        private List<AiCustomerService.ChatMessage> history;
    }

    @PostMapping("/save-history")
    public ResponseResult<Void> saveChatHistory(@RequestBody SaveChatHistoryRequest saveRequest, @AuthenticationPrincipal User authUser, HttpServletRequest httpRequest) {
        try {
            // 获取当前登录用户（手动解析JWT，因为该接口允许匿名访问）
            User user = getCurrentUser(httpRequest, authUser);
            
            if (user == null) {
                return ResponseResult.error(401, "用户未登录");
            }

            if (saveRequest.getUserMessage() == null || saveRequest.getUserMessage().trim().isEmpty()) {
                return ResponseResult.error(400, "用户消息不能为空");
            }

            if (saveRequest.getAssistantMessage() == null || saveRequest.getAssistantMessage().trim().isEmpty()) {
                return ResponseResult.error(400, "助手消息不能为空");
            }

            AiChatHistory chatHistory = new AiChatHistory();
            chatHistory.setUser(user);

            List<AiCustomerService.ChatMessage> fullHistory = saveRequest.getHistory();
            if (fullHistory == null) {
                fullHistory = new java.util.ArrayList<>();
            }

            String chatContentJson = objectMapper.writeValueAsString(fullHistory);
            chatHistory.setChatContent(chatContentJson);

            aiChatHistoryRepository.save(chatHistory);
            log.info("保存聊天记录成功，用户ID: {}", user.getId());

            return ResponseResult.success();
        } catch (JsonProcessingException e) {
            log.error("保存聊天记录失败，JSON序列化错误: {}", e.getMessage());
            return ResponseResult.error(500, "保存聊天记录失败");
        } catch (Exception e) {
            log.error("保存聊天记录失败: {}", e.getMessage(), e);
            return ResponseResult.error(500, "保存聊天记录失败");
        }
    }

    /**
     * 获取用户的聊天历史
     * 由于每次保存的是完整对话历史，只需获取最新的一条记录即可
     */
    @GetMapping("/history")
    public ResponseResult<List<AiCustomerService.ChatMessage>> getChatHistory(
            @AuthenticationPrincipal User authUser,
            HttpServletRequest httpRequest,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            // 获取当前登录用户（手动解析JWT，因为该接口允许匿名访问）
            User user = getCurrentUser(httpRequest, authUser);
            
            if (user == null) {
                return ResponseResult.error(401, "用户未登录");
            }

            // 获取最新的聊天记录（每次保存的是完整历史，所以只需取最新一条）
            List<AiChatHistory> chatHistories = aiChatHistoryRepository.findByUserOrderByCreatedAtDesc(user);
            
            if (chatHistories.isEmpty()) {
                return ResponseResult.success(new ArrayList<>());
            }

            // 只取最新的一条记录，它包含了完整的对话历史
            AiChatHistory latestHistory = chatHistories.get(0);
            
            try {
                List<AiCustomerService.ChatMessage> allMessages = objectMapper.readValue(
                        latestHistory.getChatContent(),
                        new TypeReference<List<AiCustomerService.ChatMessage>>() {}
                );
                
                // 分页处理
                int offset = (page - 1) * size;
                int start = Math.min(offset, allMessages.size());
                int end = Math.min(offset + size, allMessages.size());
                
                // 返回最新的消息（从后往前取）
                List<AiCustomerService.ChatMessage> result = new ArrayList<>();
                if (start < allMessages.size()) {
                    result = allMessages.subList(start, end);
                }

                return ResponseResult.success(result);
            } catch (JsonProcessingException e) {
                log.error("解析聊天记录失败: {}", e.getMessage());
                return ResponseResult.error(500, "解析聊天记录失败");
            }
        } catch (Exception e) {
            log.error("获取聊天历史失败: {}", e.getMessage(), e);
            return ResponseResult.error(500, "获取聊天历史失败");
        }
    }
}
