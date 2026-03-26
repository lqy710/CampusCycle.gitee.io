package com.campuscycle.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

/**
 * AI聊天历史实体类
 */
@Data
@Entity
@Table(name = "ai_chat_history")
public class AiChatHistory {
    
    /**
     * 聊天记录ID
     */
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
     * 聊天内容（JSON格式存储对话历史）
     */
    @Column(name = "chat_content", columnDefinition = "TEXT")
    private String chatContent;
    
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