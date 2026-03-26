package com.campuscycle.dto;

import lombok.Data;

import java.util.Date;

/**
 * 交易记录DTO
 */
@Data
public class TransactionDTO {
    
    private Long id;
    
    private Long productId;
    
    private String productName;
    
    private String productImage;
    
    private String categoryName;
    
    private Long buyerId;
    
    private String buyerName;
    
    private String buyerAvatar;
    
    private Long sellerId;
    
    private String sellerName;
    
    private String sellerAvatar;
    
    private Integer status;
    
    private Double price;
    
    private Integer deliveryMethod;
    
    private String deliveryAddress;
    
    private String remark;
    
    private Date transactionTime;
    
    private Date createdAt;
    
    private Date updatedAt;
}