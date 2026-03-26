package com.campuscycle.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * 搜索历史实体
 */
@Entity
@Table(name = "t_search_history")
@Data
public class SearchHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用户ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    /**
     * 搜索关键词
     */
    @Column(name = "keyword", nullable = false, length = 100)
    private String keyword;
    
    /**
     * 搜索时间
     */
    @Column(name = "search_time", nullable = false)
    private Date searchTime;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;
    
    @PrePersist
    public void prePersist() {
        Date now = new Date();
        createdAt = now;
        updatedAt = now;
        searchTime = now;
    }
    
    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }
}