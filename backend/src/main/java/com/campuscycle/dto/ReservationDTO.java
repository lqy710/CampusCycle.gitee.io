package com.campuscycle.dto;

import lombok.Data;
import java.util.Date;

/**
 * 商品预订DTO
 */
@Data
public class ReservationDTO {
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 预订用户ID
     */
    private Long userId;
    
    /**
     * 预订用户名
     */
    private String username;
    
    /**
     * 预订时间
     */
    private Date reservedAt;
    
    /**
     * 预订过期时间
     */
    private Date reservedUntil;
    
    /**
     * 预订状态
     */
    private String status;
    
    /**
     * 剩余时间（秒）
     */
    private Long remainingSeconds;
}
