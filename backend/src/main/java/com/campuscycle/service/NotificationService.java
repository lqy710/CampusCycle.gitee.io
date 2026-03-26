package com.campuscycle.service;

import com.campuscycle.entity.Notification;

import java.util.List;

public interface NotificationService {

    /**
     * 创建通知
     */
    Notification createNotification(Long userId, String type, String title, String content, Long relatedId);

    /**
     * 获取用户的通知列表
     */
    List<Notification> getUserNotifications(Long userId, String type, Integer page, Integer limit);

    /**
     * 获取用户的未读通知数量
     */
    long getUnreadNotificationCount(Long userId);

    /**
     * 标记通知为已读
     */
    void markAsRead(Long notificationId);

    /**
     * 标记所有通知为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 标记指定类型的所有通知为已读
     */
    void markAllByTypeAsRead(Long userId, String type);

    /**
     * 删除通知
     */
    void deleteNotification(Long notificationId);

    /**
     * 发送新消息通知
     */
    Notification sendMessageNotification(Long userId, Long senderId, String senderName, String messageContent);

    /**
     * 发送系统通知
     */
    Notification sendSystemNotification(Long userId, String title, String content);

    /**
     * 发送交易通知
     */
    Notification sendTransactionNotification(Long userId, Long transactionId, String transactionStatus, String content);

    /**
     * 发送活动通知
     */
    Notification sendActivityNotification(Long userId, Long activityId, String activityTitle, String content);
}