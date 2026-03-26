package com.campuscycle.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * 评价实体
 */
@Entity
@Table(name = "t_review")
@Data
public class Review {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 交易
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false, unique = true)
    private Transaction transaction;
    
    /**
     * 评价者
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;
    
    /**
     * 被评价者
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewee_id", nullable = false)
    private User reviewee;
    
    /**
     * 评分：1-5星
     */
    @Column(name = "rating", nullable = false, columnDefinition = "tinyint")
    private Integer rating;
    
    /**
     * 评价内容
     */
    @Column(name = "content", nullable = false, length = 500)
    private String content;
    
    /**
     * 评价图片（JSON格式存储）
     */
    @Column(name = "images", length = 1000)
    private String images;
    
    /**
     * 回复内容
     */
    @Column(name = "reply_content", length = 500)
    private String replyContent;
    
    /**
     * 回复时间
     */
    @Column(name = "reply_time")
    private Date replyTime;
    
    /**
     * 评价状态：正常、已举报、已删除
     */
    @Column(name = "status", nullable = false, length = 20, columnDefinition = "varchar(20) default '正常'")
    private String status;
    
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
        if (status == null) {
            status = "正常";
        }
    }
    
    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }
}