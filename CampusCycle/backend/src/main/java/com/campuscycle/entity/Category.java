package com.campuscycle.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

/**
 * 商品分类实体类
 */
@Data
@Entity
@Table(name = "category")
public class Category {
    
    /**
     * 分类ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 分类名称
     */
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    
    /**
     * 分类描述
     */
    @Column(name = "description", length = 200)
    private String description;
    
    /**
     * 父分类ID
     */
    @Column(name = "parent_id")
    private Long parentId;
    
    /**
     * 排序
     */
    @Column(name = "sort")
    private Integer sort;
    
    /**
     * 状态：0-禁用 1-启用
     */
    @Column(name = "status", nullable = false)
    private Integer status;
    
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