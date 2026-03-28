package com.campuscycle.service.impl;

import com.campuscycle.entity.Notification;
import com.campuscycle.repository.NotificationRepository;
import com.campuscycle.service.MessageTemplateService;
import com.campuscycle.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private MessageTemplateService messageTemplateService;

    @Override
    @Transactional
    public Notification createNotification(Long userId, String type, String title, String content, Long relatedId) {
        return createNotification(userId, type, title, content, relatedId, null);
    }

    @Override
    @Transactional
    public Notification createNotification(Long userId, String type, String title, String content, Long relatedId, String relatedType) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setRelatedType(relatedType);
        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> getUserNotifications(Long userId, String type, Integer page, Integer limit) {
        if (page == null) {
            page = 1;
        }
        if (limit == null) {
            limit = 20;
        }

        List<Notification> notifications;
        if (type != null) {
            notifications = notificationRepository.findByUserIdAndTypeOrderByCreatedAtDesc(userId, type);
        } else {
            notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        }

        int start = (page - 1) * limit;
        int end = Math.min(start + limit, notifications.size());
        if (start >= notifications.size()) {
            return List.of();
        }
        return notifications.subList(start, end);
    }

    @Override
    public long getUnreadNotificationCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Override
    public long getUnreadNotificationCount(Long userId, String type) {
        return notificationRepository.countByUserIdAndTypeAndIsReadFalse(userId, type);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("通知不存在"));
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }

    @Override
    @Transactional
    public void markAllByTypeAsRead(Long userId, String type) {
        notificationRepository.markAllAsReadByUserIdAndType(userId, type);
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    @Override
    @Transactional
    public void deleteReadNotifications(Long userId) {
        notificationRepository.deleteByUserIdAndIsReadTrue(userId);
    }

    @Override
    @Transactional
    public Notification sendMessageNotification(Long userId, Long senderId, String senderName, String messageContent) {
        String title = "新消息通知";
        String content = senderName + "：" + (messageContent.length() > 20 ? messageContent.substring(0, 20) + "..." : messageContent);
        return createNotification(userId, "message", title, content, senderId, "user");
    }

    @Override
    @Transactional
    public Notification sendSystemNotification(Long userId, String title, String content) {
        return createNotification(userId, "system", title, content, null, null);
    }

    @Override
    @Transactional
    public Notification sendTransactionNotification(Long userId, Long transactionId, String transactionStatus, String content) {
        String title = "交易状态通知";
        return createNotification(userId, "transaction", title, content, transactionId, "transaction");
    }

    @Override
    @Transactional
    public Notification sendActivityNotification(Long userId, Long activityId, String activityTitle, String content) {
        String title = "活动通知";
        return createNotification(userId, "activity", title, content, activityId, "activity");
    }

    @Override
    @Transactional
    public Notification sendTemplateMessage(Long userId, String templateCode, Map<String, String> params, Long relatedId, String relatedType) {
        String content = messageTemplateService.generateMessage(templateCode, params);
        String title = messageTemplateService.getTemplateTitle(templateCode);
        String type = messageTemplateService.getTemplateType(templateCode);

        if (content == null || title == null) {
            throw new RuntimeException("消息模板不存在: " + templateCode);
        }

        return createNotification(userId, type, title, content, relatedId, relatedType);
    }

    @Override
    @Transactional
    public Notification sendTransactionStatusNotification(Long userId, Long transactionId, String status, String productName) {
        Map<String, String> params = MessageTemplateService.createParams(
                "transactionId", transactionId.toString(),
                "status", status,
                "productName", productName
        );

        String templateCode = "TRANSACTION_STATUS_" + status.toUpperCase();
        return sendTemplateMessage(userId, templateCode, params, transactionId, "transaction");
    }

    @Override
    @Transactional
    public Notification sendProductFavoritedNotification(Long userId, Long productId, String productName, String username) {
        Map<String, String> params = MessageTemplateService.createParams(
                "productName", productName,
                "username", username
        );

        return sendTemplateMessage(userId, "PRODUCT_FAVORITED", params, productId, "product");
    }

    @Override
    @Transactional
    public Notification sendActivityReminderNotification(Long userId, Long activityId, String activityName, String time) {
        Map<String, String> params = MessageTemplateService.createParams(
                "activityName", activityName,
                "time", time
        );

        return sendTemplateMessage(userId, "ACTIVITY_REMINDER", params, activityId, "activity");
    }
}
