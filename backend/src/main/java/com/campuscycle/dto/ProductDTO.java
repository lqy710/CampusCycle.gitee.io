package com.campuscycle.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 商品DTO类
 */
@Data
public class ProductDTO {
    
    /**
     * 商品ID
     */
    private Long id;
    
    /**
     * 商品名称
     */
    private String name;
    
    /**
     * 商品描述
     */
    private String description;
    
    private Double price;
    
    private Double originalPrice;
    
    /**
     * 商品主图（第一张图，保持兼容性）
     */
    private String image;
    
    /**
     * 商品多张图片
     */
    private List<String> images;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 发布者ID
     */
    private Long userId;
    
    /**
     * 发布者名称
     */
    private String userName;
    
    /**
     * 发布者头像
     */
    private String userAvatar;
    
    /**
     * 状态
     */
    private Integer status;
    
    /**
     * 预订用户ID
     */
    private Long reservedBy;
    
    /**
     * 预订时间
     */
    private Date reservedAt;
    
    /**
     * 预订过期时间
     */
    private Date reservedUntil;
    
    /**
     * 预订用户名
     */
    private String reservedByUsername;
    
    /**
     * 售给用户ID
     */
    private Long soldTo;
    
    /**
     * 售出时间
     */
    private Date soldAt;
    
    /**
     * 新旧程度
     */
    private String newDegree;
    
    /**
     * 校区ID
     */
    private Long campusId;
    
    /**
     * 校区名称
     */
    private String campusName;
    
    /**
     * 交易方式
     */
    private String transactionMethod;
    
    /**
     * 品牌
     */
    private String brand;
    
    /**
     * 卖家类型
     */
    private String sellerType;
    
    /**
     * 是否推荐
     */
    private Integer isFeatured;
    
    /**
     * 浏览量
     */
    private Integer viewCount;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
}