package com.campuscycle.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * 信用记录实体
 */
@Entity
@Table(name = "t_credit_record")
@Data
public class CreditRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /**
     * 信用分数
     */
    @Column(name = "credit_score", nullable = false)
    private Integer creditScore;
    
    /**
     * 信用等级
     */
    @Column(name = "credit_level", nullable = false, length = 20)
    private String creditLevel;
    
    /**
     * 分数变化原因
     */
    @Column(name = "change_reason", nullable = false, length = 200)
    private String changeReason;
    
    /**
     * 分数变化量
     */
    @Column(name = "change_amount", nullable = false)
    private Integer changeAmount;
    
    /**
     * 创建时间
     */
    @Column(name = "create_time", nullable = false, updatable = false)
    private Date createTime;
    
    @PrePersist
    public void prePersist() {
        createTime = new Date();
    }
}