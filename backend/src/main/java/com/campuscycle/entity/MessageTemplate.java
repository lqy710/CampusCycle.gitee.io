package com.campuscycle.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Date;

/**
 * 消息模板实体
 */
@Data
@Entity
@Table(name = "message_template")
public class MessageTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 模板编码
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;
    
    /**
     * 模板标题
     */
    @Column(name = "title", nullable = false, length = 100)
    private String title;
    
    /**
     * 模板内容
     */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;
    
    /**
     * 消息类型：system/transaction/activity/interaction
     */
    @Column(name = "type", nullable = false, length = 20)
    private String type;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    
    @PrePersist
    public void prePersist() {
        createdAt = new Date();
    }
}
