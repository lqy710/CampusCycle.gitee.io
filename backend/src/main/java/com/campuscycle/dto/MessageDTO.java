package com.campuscycle.dto;

import lombok.Data;

import java.util.Date;

/**
 * 消息DTO
 */
@Data
public class MessageDTO {
    
    private Long id;
    
    private Long senderId;
    
    private String senderName;
    
    private Long receiverId;
    
    private String receiverName;
    
    private String content;
    
    private Long transactionId;
    
    private Integer isRead;
    
    private Date createdAt;
    
    private Date updatedAt;
    
    // 群聊相关字段
    private Long groupId;
    
    private String type;
    
    private Integer status;
}