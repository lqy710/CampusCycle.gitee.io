package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.Notification;
import com.campuscycle.entity.User;
import com.campuscycle.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * 获取用户的通知列表
     */
    @GetMapping
    public ResponseResult<?> getUserNotifications(
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer limit,
            @AuthenticationPrincipal User user) {
        try {
            List<Notification> notifications = notificationService.getUserNotifications(user.getId(), type, page, limit);
            long unreadCount = notificationService.getUnreadNotificationCount(user.getId());
            java.util.Map<String, Object> resultData = new java.util.HashMap<>();
            resultData.put("notifications", notifications);
            resultData.put("unreadCount", unreadCount);
            return ResponseResult.success(resultData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error(500, "获取通知列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户的未读通知数量
     */
    @GetMapping("/unread-count")
    public ResponseResult<?> getUnreadNotificationCount(
            @RequestParam(required = false) String type,
            @AuthenticationPrincipal User user) {
        try {
            long count;
            if (type != null) {
                count = notificationService.getUnreadNotificationCount(user.getId(), type);
            } else {
                count = notificationService.getUnreadNotificationCount(user.getId());
            }
            java.util.Map<String, Object> resultData = new java.util.HashMap<>();
            resultData.put("count", count);
            return ResponseResult.success(resultData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error(500, "获取未读通知数量失败：" + e.getMessage());
        }
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/{notificationId}/read")
    public ResponseResult<?> markAsRead(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal User user) {
        try {
            notificationService.markAsRead(notificationId);
            return ResponseResult.success("标记已读成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error(500, "标记已读失败：" + e.getMessage());
        }
    }

    /**
     * 标记所有通知为已读
     */
    @PutMapping("/read-all")
    public ResponseResult<?> markAllAsRead(
            @AuthenticationPrincipal User user) {
        try {
            notificationService.markAllAsRead(user.getId());
            return ResponseResult.success("标记所有已读成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error(500, "标记所有已读失败：" + e.getMessage());
        }
    }

    /**
     * 标记指定类型的所有通知为已读
     */
    @PutMapping("/read-all/{type}")
    public ResponseResult<?> markAllByTypeAsRead(
            @PathVariable String type,
            @AuthenticationPrincipal User user) {
        try {
            notificationService.markAllByTypeAsRead(user.getId(), type);
            return ResponseResult.success("标记所有已读成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error(500, "标记所有已读失败：" + e.getMessage());
        }
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/{notificationId}")
    public ResponseResult<?> deleteNotification(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal User user) {
        try {
            notificationService.deleteNotification(notificationId);
            return ResponseResult.success("删除通知成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error(500, "删除通知失败：" + e.getMessage());
        }
    }

    /**
     * 删除所有已读通知
     */
    @DeleteMapping("/read")
    public ResponseResult<?> deleteReadNotifications(
            @AuthenticationPrincipal User user) {
        try {
            notificationService.deleteReadNotifications(user.getId());
            return ResponseResult.success("删除已读通知成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error(500, "删除已读通知失败：" + e.getMessage());
        }
    }
}