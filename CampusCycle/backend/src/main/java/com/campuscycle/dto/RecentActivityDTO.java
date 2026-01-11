package com.campuscycle.dto;

import lombok.Data;

import java.util.Date;

/**
 * 最近活动DTO
 */
@Data
public class RecentActivityDTO {
    
    /**
     * 活动ID
     */
    private Long id;
    
    /**
     * 活动类型：user, product, transaction, system
     */
    private String type;
    
    /**
     * 活动标题
     */
    private String title;
    
    /**
     * 活动描述
     */
    private String description;
    
    /**
     * 相关用户ID
     */
    private Long userId;
    
    /**
     * 相关用户名称
     */
    private String userName;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 格式化的时间字符串
     */
    private String formattedTime;
}