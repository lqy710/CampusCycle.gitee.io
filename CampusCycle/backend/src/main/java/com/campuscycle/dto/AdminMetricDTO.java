package com.campuscycle.dto;

import lombok.Data;

/**
 * 管理员关键指标DTO
 */
@Data
public class AdminMetricDTO {
    
    /**
     * 指标名称
     */
    private String name;
    
    /**
     * 今日值
     */
    private String todayValue;
    
    /**
     * 昨日值
     */
    private String yesterdayValue;
    
    /**
     * 本月值
     */
    private String thisMonthValue;
    
    /**
     * 上月值
     */
    private String lastMonthValue;
    
    /**
     * 趋势百分比
     */
    private String trendPercentage;
    
    /**
     * 趋势类型：positive, negative, neutral
     */
    private String trendType;
}