package com.campuscycle.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * 用户信用实体
 */
@Entity
@Table(name = "t_user_credit")
@Data
public class UserCredit {
    
    @Id
    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
    private User user;
    
    /**
     * 当前信用分
     */
    @Column(name = "current_score", nullable = false)
    private Integer currentScore;
    
    /**
     * 当前信用等级
     */
    @Column(name = "current_level", nullable = false, length = 20)
    private String currentLevel;
    
    /**
     * 最后更新时间
     */
    @Column(name = "last_update_time", nullable = false)
    private Date lastUpdateTime;
    
    /**
     * 总评价数
     */
    @Column(name = "total_evaluations", nullable = false)
    private Integer totalEvaluations;
    
    /**
     * 正面评价数
     */
    @Column(name = "positive_evaluations", nullable = false)
    private Integer positiveEvaluations;
    
    /**
     * 负面评价数
     */
    @Column(name = "negative_evaluations", nullable = false)
    private Integer negativeEvaluations;
    
    @PrePersist
    public void prePersist() {
        Date now = new Date();
        lastUpdateTime = now;
        if (currentScore == null) {
            currentScore = 80; // 默认初始信用分
        }
        if (currentLevel == null) {
            currentLevel = "良好"; // 默认初始信用等级
        }
        if (totalEvaluations == null) {
            totalEvaluations = 0;
        }
        if (positiveEvaluations == null) {
            positiveEvaluations = 0;
        }
        if (negativeEvaluations == null) {
            negativeEvaluations = 0;
        }
    }
    
    @PreUpdate
    public void preUpdate() {
        lastUpdateTime = new Date();
    }
}