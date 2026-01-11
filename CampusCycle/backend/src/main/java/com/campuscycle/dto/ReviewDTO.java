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
    
    private Long reviewerId;
    
    private String reviewerName;
    
    private Long revieweeId;
    
    private String revieweeName;
    
    private Integer rating;
    
    private String content;
    
    private Date createdAt;
    
    private Date updatedAt;
}