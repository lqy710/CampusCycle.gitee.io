package com.campuscycle.config;

import com.campuscycle.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

public class UserHandshakeHandler extends DefaultHandshakeHandler {

    private static final Logger log = LoggerFactory.getLogger(UserHandshakeHandler.class);

    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {
        User user = (User) attributes.get("user");
        if (user != null) {
            log.info("确定WebSocket用户: {}", user.getUsername());
            // 返回一个包含完整User对象的Principal实现
            return new UserPrincipal(user);
        }
        log.warn("WebSocket连接没有用户信息，使用匿名用户");
        return new Principal() {
            @Override
            public String getName() {
                return "anonymous";
            }
        };
    }
    
    // 自定义Principal实现，包含完整的User对象
    public static class UserPrincipal implements Principal {
        private final User user;
        
        public UserPrincipal(User user) {
            this.user = user;
        }
        
        @Override
        public String getName() {
            return user.getId().toString();
        }
        
        public User getUser() {
            return user;
        }
    }
}
