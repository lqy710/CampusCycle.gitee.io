package com.campuscycle.dto;

import lombok.Data;
import java.util.Date;

/**
 * 商品预订DTO
 */
@Data
public class ReservationDTO {
    
    /**
     * 预定ID（使用商品ID）
     */
    private Long id;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品信息
     */
    private ProductInfo product;
    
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
     * 创建时间（与reservedAt相同）
     */
    private Date createdAt;
    
    /**
     * 预订过期时间
     */
    private Date reservedUntil;
    
    /**
     * 预订状态
     * 0: 待确认（商品状态为2）
     * 1: 交易中（商品状态为3）
     * 2: 已完成（商品状态为4）
     * 3: 已取消
     */
    private Integer status;
    
    /**
     * 剩余时间（秒）
     */
    private Long remainingSeconds;
    
    /**
     * 商品信息内部类
     */
    @Data
    public static class ProductInfo {
        private Long id;
        private String title;
        private String name;
        private Double price;
        private String image;
        private String[] images;
        private Integer status;
    }
}
