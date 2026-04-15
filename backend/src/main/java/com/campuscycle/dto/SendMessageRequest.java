package com.campuscycle.dto;

import lombok.Data;

/**
 * 发送消息请求DTO
 */
@Data
public class SendMessageRequest {
    
    private Long receiverId;
    
    private String content;
    
    private Long transactionId;
}
