package com.campuscycle.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 购物车项DTO
 * 用于在前后端之间传递购物车项的数据
 */
@Data
public class CartItemDTO {
    
    /**
     * 购物车项ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品数量
     */
    private Integer quantity;
    
    /**
     * 商品信息
     */
    private ProductDTO product;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 商品总价
     */
    private Double totalPrice;
}
