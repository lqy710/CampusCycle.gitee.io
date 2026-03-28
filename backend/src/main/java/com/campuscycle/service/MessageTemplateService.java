package com.campuscycle.service;

import com.campuscycle.entity.MessageTemplate;
import com.campuscycle.repository.MessageTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 消息模板服务
 */
@Service
public class MessageTemplateService {
    
    @Autowired
    private MessageTemplateRepository templateRepository;
    
    /**
     * 根据模板编码和参数生成消息内容
     */
    public String generateMessage(String code, Map<String, String> params) {
        MessageTemplate template = templateRepository.findByCode(code);
        
        if (template == null) {
            return null;
        }
        
        String content = template.getContent();
        
        // 替换占位符 ${xxx}
        Pattern pattern = Pattern.compile("\\$\\{(\\w+)\\}");
        Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = params.getOrDefault(key, "");
            content = content.replace("${" + key + "}", value);
        }
        
        return content;
    }
    
    /**
     * 获取模板标题
     */
    public String getTemplateTitle(String code) {
        MessageTemplate template = templateRepository.findByCode(code);
        return template != null ? template.getTitle() : null;
    }
    
    /**
     * 获取模板类型
     */
    public String getTemplateType(String code) {
        MessageTemplate template = templateRepository.findByCode(code);
        return template != null ? template.getType() : null;
    }
    
    /**
     * 根据编码获取模板
     */
    public MessageTemplate getTemplateByCode(String code) {
        return templateRepository.findByCode(code);
    }
    
    /**
     * 创建模板消息参数Map
     */
    public static Map<String, String> createParams(Object... keyValues) {
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            if (i + 1 < keyValues.length) {
                params.put(String.valueOf(keyValues[i]), String.valueOf(keyValues[i + 1]));
            }
        }
        return params;
    }
}
