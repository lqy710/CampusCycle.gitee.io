package com.campuscycle.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

/**
 * 商品实体类
 */
@Data
@Entity
@Table(name = "product")
public class Product {
    
    /**
     * 商品ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 商品名称
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    /**
     * 商品描述
     */
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 商品价格
     */
    @Column(name = "price", nullable = false)
    private Double price;
    
    @Column(name = "original_price")
    private Double originalPrice;
    
    /**
     * 商品主图（第一张图，保持兼容性）
     */
    @Column(name = "image", length = 200)
    private String image;
    
    /**
     * 商品多张图片（JSON格式存储）
     */
    @Column(name = "images", columnDefinition = "TEXT")
    private String images;
    
    /**
     * 分类ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
    
    /**
     * 发布者ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    /**
     * 状态：0-待审核 1-在售中 2-已预订 3-交易中 4-已售出 5-已下架 -1-审核拒绝
     */
    @Column(name = "status", nullable = false)
    private Integer status;
    
    /**
     * 预订用户ID
     */
    @Column(name = "reserved_by")
    private Long reservedBy;
    
    /**
     * 预订时间
     */
    @Column(name = "reserved_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date reservedAt;
    
    /**
     * 预订过期时间
     */
    @Column(name = "reserved_until")
    @Temporal(TemporalType.TIMESTAMP)
    private Date reservedUntil;
    
    /**
     * 售给用户ID
     */
    @Column(name = "sold_to")
    private Long soldTo;
    
    /**
     * 售出时间
     */
    @Column(name = "sold_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date soldAt;
    
    /**
     * 新旧程度：全新/九成新/八成新/七成新/六成新/五成新及以下
     */
    @Column(name = "new_degree", length = 20)
    private String newDegree;
    
    /**
     * 校区ID
     */
    @Column(name = "campus_id")
    private Long campusId;
    
    /**
     * 交易方式：当面交易/快递配送
     */
    @Column(name = "transaction_method", length = 20)
    private String transactionMethod;
    
    /**
     * 品牌
     */
    @Column(name = "brand", length = 50)
    private String brand;
    
    /**
     * 卖家类型：个人卖家/商家卖家
     */
    @Column(name = "seller_type", length = 20)
    private String sellerType;
    
    /**
     * 是否推荐：0-否 1-是
     */
    @Column(name = "is_featured")
    private Integer isFeatured;
    
    /**
     * 浏览量
     */
    @Column(name = "view_count")
    private Integer viewCount = 0;
    
    /**
     * 库存数量（默认为1，二手商品通常只有一件）
     */
    @Column(name = "stock", nullable = false)
    private Integer stock = 1;
    
    /**
     * 锁定状态：0-未锁定 1-已锁定（交易中）
     */
    @Column(name = "locked", nullable = false)
    private Integer locked = 0;
    
    /**
     * 锁定时间（用于超时自动解锁）
     */
    @Column(name = "locked_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date lockedAt;
    
    /**
     * 锁定用户ID（当前锁定商品的用户）
     */
    @Column(name = "locked_by")
    private Long lockedBy;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;
    
    /**
     * 设置创建时间和更新时间
     */
    @PrePersist
    public void prePersist() {
        Date now = new Date();
        createdAt = now;
        updatedAt = now;
    }
    
    /**
     * 更新更新时间
     */
    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }
}