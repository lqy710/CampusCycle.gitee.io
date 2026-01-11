package com.campuscycle.dto;

import lombok.Data;

/**
 * 用户DTO类，用于封装用户信息
 */
@Data
public class UserDTO {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 学号/用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 头像
     */
    private String avatar;
    
    /**
     * 角色
     */
    private String role;
    
    /**
     * 状态
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private java.util.Date createdAt;
    
    /**
     * 更新时间
     */
    private java.util.Date updatedAt;
    
    /**
     * 商品数量
     */
    private Long productCount;
    
    /**
     * 平均评分（好评率）
     */
    private Double averageRating;
    
    /**
     * 粉丝数量
     */
    private Long fanCount;
}