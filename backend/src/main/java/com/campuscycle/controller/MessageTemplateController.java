package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.MessageTemplate;
import com.campuscycle.entity.Notification;
import com.campuscycle.repository.MessageTemplateRepository;
import com.campuscycle.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 消息模板测试控制器
 */
@RestController
@RequestMapping("/api/message-templates")
public class MessageTemplateController {

    @Autowired
    private MessageTemplateRepository templateRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * 获取所有消息模板
     */
    @GetMapping
    public ResponseResult<List<MessageTemplate>> getAllTemplates() {
        List<MessageTemplate> templates = templateRepository.findAll();
        return ResponseResult.success(templates);
    }

    /**
     * 初始化消息模板数据
     */
    @PostMapping("/init")
    public ResponseResult<String> initTemplates() {
        if (templateRepository.count() > 0) {
            return ResponseResult.success("模板数据已存在");
        }

        // 交易通知
        createTemplate("TRANSACTION_STATUS_PENDING", "交易创建通知", "您的交易已创建，商品：${productName}，请尽快完成付款。", "transaction");
        createTemplate("TRANSACTION_STATUS_PAID", "付款成功通知", "买家已付款，商品：${productName}，请尽快发货。", "transaction");
        createTemplate("TRANSACTION_STATUS_SHIPPED", "发货通知", "卖家已发货，商品：${productName}，请注意查收。", "transaction");
        createTemplate("TRANSACTION_STATUS_COMPLETED", "交易完成通知", "交易已完成，商品：${productName}，请及时评价。", "transaction");
        createTemplate("TRANSACTION_STATUS_CANCELLED", "交易取消通知", "交易已取消，商品：${productName}。", "transaction");

        // 互动通知
        createTemplate("PRODUCT_FAVORITED", "商品被收藏通知", "用户 ${username} 收藏了您的商品：${productName}", "interaction");
        createTemplate("PRODUCT_VIEWED", "商品被浏览通知", "您的商品 ${productName} 被浏览了 ${viewCount} 次", "interaction");
        createTemplate("USER_FOLLOWED", "被关注通知", "用户 ${username} 关注了您", "interaction");

        // 活动通知
        createTemplate("ACTIVITY_REMINDER", "活动提醒", "活动 ${activityName} 将在 ${time} 开始，请准时参加。", "activity");
        createTemplate("ACTIVITY_STARTED", "活动开始通知", "活动 ${activityName} 已开始，快去参与吧！", "activity");
        createTemplate("ACTIVITY_ENDED", "活动结束通知", "活动 ${activityName} 已结束，感谢您的参与！", "activity");

        // 系统通知
        createTemplate("SYSTEM_ANNOUNCEMENT", "系统公告", "${content}", "system");
        createTemplate("ACCOUNT_SECURITY", "账户安全通知", "${content}", "system");

        return ResponseResult.success("消息模板初始化成功");
    }

    private void createTemplate(String code, String title, String content, String type) {
        MessageTemplate template = new MessageTemplate();
        template.setCode(code);
        template.setTitle(title);
        template.setContent(content);
        template.setType(type);
        template.setCreatedAt(new Date());
        templateRepository.save(template);
    }

    /**
     * 测试发送模板消息
     */
    @PostMapping("/test")
    public ResponseResult<Notification> testTemplateMessage(
            @RequestParam String templateCode,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String time,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String viewCount,
            @AuthenticationPrincipal com.campuscycle.entity.User user) {
        
        Map<String, String> params = new java.util.HashMap<>();
        if (productName != null) params.put("productName", productName);
        if (username != null) params.put("username", username);
        if (activityName != null) params.put("activityName", activityName);
        if (time != null) params.put("time", time);
        if (content != null) params.put("content", content);
        if (viewCount != null) params.put("viewCount", viewCount);
        
        Notification notification = notificationService.sendTemplateMessage(
                user.getId(), templateCode, params, null, null);
        return ResponseResult.success(notification);
    }
}
