package com.campuscycle.dto;

import java.util.Date;

/**
 * 用户信用DTO
 */
public class UserCreditDTO {
    private Long userId;
    private String username;
    private Integer currentScore;
    private String currentLevel;
    private Date lastUpdateTime;
    private Integer totalEvaluations;
    private Integer positiveEvaluations;
    private Integer negativeEvaluations;
    private Double positiveRate;
    
    // Getters and setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public Integer getCurrentScore() {
        return currentScore;
    }
    
    public void setCurrentScore(Integer currentScore) {
        this.currentScore = currentScore;
    }
    
    public String getCurrentLevel() {
        return currentLevel;
    }
    
    public void setCurrentLevel(String currentLevel) {
        this.currentLevel = currentLevel;
    }
    
    public Date getLastUpdateTime() {
        return lastUpdateTime;
    }
    
    public void setLastUpdateTime(Date lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }
    
    public Integer getTotalEvaluations() {
        return totalEvaluations;
    }
    
    public void setTotalEvaluations(Integer totalEvaluations) {
        this.totalEvaluations = totalEvaluations;
    }
    
    public Integer getPositiveEvaluations() {
        return positiveEvaluations;
    }
    
    public void setPositiveEvaluations(Integer positiveEvaluations) {
        this.positiveEvaluations = positiveEvaluations;
    }
    
    public Integer getNegativeEvaluations() {
        return negativeEvaluations;
    }
    
    public void setNegativeEvaluations(Integer negativeEvaluations) {
        this.negativeEvaluations = negativeEvaluations;
    }
    
    public Double getPositiveRate() {
        return positiveRate;
    }
    
    public void setPositiveRate(Double positiveRate) {
        this.positiveRate = positiveRate;
    }
}