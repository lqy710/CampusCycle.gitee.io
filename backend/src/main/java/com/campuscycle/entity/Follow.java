package com.campuscycle.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

/**
 * 关注关系实体类
 */
@Data
@Entity
@Table(name = "follow")
public class Follow {
    
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 关注者ID
     */
    @ManyToOne
    @JoinColumn(name = "follower_id", nullable = false)
    private User follower;
    
    /**
     * 被关注者ID
     */
    @ManyToOne
    @JoinColumn(name = "followed_id", nullable = false)
    private User followed;
    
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
     * 自动设置创建和更新时间
     */
    @PrePersist
    protected void onCreate() {
        createdAt = new Date();
        updatedAt = new Date();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = new Date();
    }
}