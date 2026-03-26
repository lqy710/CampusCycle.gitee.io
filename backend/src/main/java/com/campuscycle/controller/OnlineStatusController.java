package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.config.WebSocketEventListener;
import com.campuscycle.entity.User;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/online")
public class OnlineStatusController {

    @GetMapping("/check/{userId}")
    public ResponseResult<Boolean> checkUserOnline(@PathVariable Long userId) {
        boolean isOnline = WebSocketEventListener.isUserOnline(userId);
        return ResponseResult.success(isOnline);
    }

    @PostMapping("/batch-check")
    public ResponseResult<Map<Long, Boolean>> batchCheckOnline(@RequestBody List<Long> userIds) {
        Map<Long, Boolean> result = new java.util.HashMap<>();
        for (Long userId : userIds) {
            result.put(userId, WebSocketEventListener.isUserOnline(userId));
        }
        return ResponseResult.success(result);
    }

    @GetMapping("/users")
    public ResponseResult<List<Map<String, Object>>> getOnlineUsers() {
        List<Map<String, Object>> onlineUserList = new ArrayList<>();
        for (Map.Entry<Long, User> entry : WebSocketEventListener.getOnlineUsers().entrySet()) {
            Map<String, Object> userInfo = new java.util.HashMap<>();
            userInfo.put("id", entry.getValue().getId());
            userInfo.put("username", entry.getValue().getUsername());
            userInfo.put("avatar", entry.getValue().getAvatar());
            onlineUserList.add(userInfo);
        }
        return ResponseResult.success(onlineUserList);
    }

    @GetMapping("/count")
    public ResponseResult<Integer> getOnlineUserCount() {
        return ResponseResult.success(WebSocketEventListener.getOnlineUsers().size());
    }
}
