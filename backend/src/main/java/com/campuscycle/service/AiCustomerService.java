package com.campuscycle.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.util.*;

@Slf4j
@Service
public class AiCustomerService {

    @Value("${ai.zhipuai.enabled:false}")
    private boolean zhipuaiEnabled;

    @Value("${ai.zhipuai.api-key:}")
    private String zhipuaiApiKey;

    @Value("${ai.zhipuai.api-url:https://open.bigmodel.cn/api/paas/v4/chat/completions}")
    private String zhipuaiApiUrl;

    @Value("${ai.zhipuai.text-model:glm-4}")
    private String zhipuaiTextModel;

    private RestTemplate restTemplate;
    private ObjectMapper objectMapper;

    @Data
    public static class ChatMessage {
        private String role;
        private String content;
        private List<Map<String, Object>> products;
    }

    @Data
    private static class ChatRequest {
        private String model;
        private List<ChatMessage> messages;
        private double temperature = 0.7;
        private int max_tokens = 1000;
        
        public void setMaxTokens(int maxTokens) {
            this.max_tokens = maxTokens;
        }
    }

    @Data
    private static class ChatChoice {
        private ChatMessage message;
        private String finish_reason;
    }

    @Data
    private static class ChatResponse {
        private String id;
        private String object;
        private long created;
        private String model;
        private List<ChatChoice> choices;
        private ChatUsage usage;
    }

    @Data
    private static class ChatUsage {
        private int prompt_tokens;
        private int completion_tokens;
        private int total_tokens;
    }

    @jakarta.annotation.PostConstruct
    public void init() {
        this.restTemplate = new RestTemplate(getClientHttpRequestFactory());
        this.objectMapper = new ObjectMapper();
    }

    private ClientHttpRequestFactory getClientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(60000);
        return factory;
    }

    public String chat(String userMessage, List<ChatMessage> history) throws Exception {
        if (!zhipuaiEnabled || zhipuaiApiKey.isEmpty()) {
            throw new IllegalStateException("智谱AI未启用或API Key未配置");
        }

        ChatRequest request = new ChatRequest();
        request.setModel(zhipuaiTextModel);
        request.setTemperature(0.8); // 增加温度，提高回复多样性
        request.setMaxTokens(1000);

        List<ChatMessage> messages = new ArrayList<>();
        
        ChatMessage systemMessage = new ChatMessage();
        systemMessage.setRole("system");
        systemMessage.setContent("你是一个校园二手交易平台的智能客服助手，名字叫'小智'。你的任务是帮助用户解决关于商品买卖、平台使用、交易安全等问题。回答要友好、自然、个性化，避免机械感。\n\n对于不同场景的回复要求：\n1. 当用户询问商品信息时：提供具体的查看方式，语气亲切自然\n2. 当用户询问交易安全时：提醒用户注意保护个人信息和资金安全，给出具体建议\n3. 当用户询问平台功能时：提供详细的使用说明，步骤清晰\n4. 当用户发送日常问候时：友好回应，适当表达关心\n5. 当生成回复建议时：提供3-4个不同角度的简短回复，每个回复一行，语气自然，符合对话场景\n\n请确保回复符合校园环境的语境，使用口语化的表达，避免过于正式的语言。");
        messages.add(systemMessage);

        if (history != null && !history.isEmpty()) {
            messages.addAll(history);
        }

        ChatMessage userMsg = new ChatMessage();
        userMsg.setRole("user");
        userMsg.setContent(userMessage);
        messages.add(userMsg);

        request.setMessages(messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + zhipuaiApiKey);

        HttpEntity<ChatRequest> httpEntity = new HttpEntity<>(request, headers);

        ResponseEntity<ChatResponse> responseEntity = restTemplate.postForEntity(zhipuaiApiUrl, httpEntity, ChatResponse.class);

        if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
            ChatResponse chatResponse = responseEntity.getBody();
            log.info("智谱AI客服响应: {}", objectMapper.writeValueAsString(chatResponse));

            if (chatResponse.getChoices() != null && !chatResponse.getChoices().isEmpty()) {
                String content = chatResponse.getChoices().get(0).getMessage().getContent();
                return content.trim();
            }
        }

        throw new Exception("智谱AI客服响应失败");
    }
}
