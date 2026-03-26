package com.campuscycle.dto;

import lombok.Data;

import java.util.Date;

/**
 * 搜索历史DTO
 */
@Data
public class SearchHistoryDTO {
    
    private Long id;
    
    private Long userId;
    
    private String keyword;
    
    private Date searchTime;
    
    private Date createdAt;
    
    private Date updatedAt;
}