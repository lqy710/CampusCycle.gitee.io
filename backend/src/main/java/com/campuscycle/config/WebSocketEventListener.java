package com.campuscycle.config;

import com.campuscycle.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketEventListener {

    private static final Logger log = LoggerFactory.getLogger(WebSocketEventListener.class);

    private static final Map<Long, User> onlineUsers = new ConcurrentHashMap<>();
    private static final Map<Long, Long> userLastHeartbeat = new ConcurrentHashMap<>();
    private static final long HEARTBEAT_TIMEOUT = 60000; // 60秒超时

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketEventListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public static Map<Long, User> getOnlineUsers() {
        return onlineUsers;
    }

    public static boolean isUserOnline(Long userId) {
                Long lastHeartbeat = userLastHeartbeat.get(userId);
        if (lastHeartbeat == null) {
            return false;
        }
                if (System.currentTimeMillis() - lastHeartbeat > HEARTBEAT_TIMEOUT) {
            removeUser(userId);
            return false;
        }
        return onlineUsers.containsKey(userId);
    }

    private static void removeUser(Long userId) {
        onlineUsers.remove(userId);
        userLastHeartbeat.remove(userId);
        log.info("用户超时离线: userId={}", userId);
    }

    public static void updateUserHeartbeat(Long userId) {
        userLastHeartbeat.put(userId, System.currentTimeMillis());
    }

    @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        User user = (User) headerAccessor.getSessionAttributes().get("user");
        if (user != null) {
            onlineUsers.put(user.getId(), user);
            userLastHeartbeat.put(user.getId(), System.currentTimeMillis());
            log.info("用户上线: {}, 当前在线用户数: {}", user.getUsername(), onlineUsers.size());
            
            broadcastOnlineStatus(user.getId(), true);
        }
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        User user = (User) headerAccessor.getSessionAttributes().get("user");
        if (user != null) {
            removeUser(user.getId());
            log.info("用户下线: {}, 当前在线用户数: {}", user.getUsername(), onlineUsers.size());
            
            broadcastOnlineStatus(user.getId(), false);
        }
    }

    @EventListener
    public void handleSessionSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        User user = (User) headerAccessor.getSessionAttributes().get("user");
        if (user != null) {
                updateUserHeartbeat(user.getId());
            log.info("用户订阅: {}, 订阅目的地: {}", user.getUsername(), headerAccessor.getDestination());
        }
    }

    @EventListener
    public void handleSessionUnsubscribe(SessionUnsubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        User user = (User) headerAccessor.getSessionAttributes().get("user");
        if (user != null) {
            log.info("用户取消订阅: {}", user.getUsername());
        }
    }

    private void broadcastOnlineStatus(Long userId, boolean isOnline) {
        Map<String, Object> statusUpdate = new java.util.HashMap<>();
        statusUpdate.put("userId", userId);
        statusUpdate.put("isOnline", isOnline);
        statusUpdate.put("timestamp", System.currentTimeMillis());
        
        messagingTemplate.convertAndSend("/topic/online-status", statusUpdate);
        log.info("广播在线状态: userId={}, isOnline={}", userId, isOnline);
    }
}
