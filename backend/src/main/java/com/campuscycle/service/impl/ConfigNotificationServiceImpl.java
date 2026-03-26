package com.campuscycle.service.impl;

import com.campuscycle.service.ConfigNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ConfigNotificationServiceImpl implements ConfigNotificationService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public void notifyConfigChanged(String configKey, String configValue) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "config_update");
        message.put("key", configKey);
        message.put("value", configValue);
        message.put("timestamp", System.currentTimeMillis());
        
        messagingTemplate.convertAndSend("/topic/config/update", message);
    }
}
