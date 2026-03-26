package com.campuscycle.dto;

import lombok.Data;

import java.util.Date;

/**
 * 评价DTO
 */
@Data
public class ReviewDTO {
    
    private Long id;
    
    private Long transactionId;
    
    private Long productId;
    
    private String productTitle;
    
    private String productImage;
    
    private Long reviewerId;
    
    private String reviewerName;
    
    private String reviewerAvatar;
    
    private Long revieweeId;
    
    private String revieweeName;
    
    private String revieweeAvatar;
    
    private Integer rating;
    
    private String content;
    
    private String images;
    
    private String replyContent;
    
    private Date replyTime;
    
    private String status;
    
    private Date createdAt;
    
    private Date updatedAt;
}