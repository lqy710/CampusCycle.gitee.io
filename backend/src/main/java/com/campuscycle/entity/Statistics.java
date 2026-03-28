package com.campuscycle.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Date;

/**
 * 统计数据实体
 */
@Data
@Entity
@Table(name = "statistics")
public class Statistics {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 统计类型：transaction/user/product/activity
     */
    @Column(name = "type", nullable = false, length = 20)
    private String type;
    
    /**
     * 统计日期
     */
    @Column(name = "stat_date", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date statDate;
    
    /**
     * 统计指标名称
     */
    @Column(name = "metric_name", nullable = false, length = 50)
    private String metricName;
    
    /**
     * 统计值
     */
    @Column(name = "metric_value", nullable = false)
    private Double metricValue;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    
    @PrePersist
    public void prePersist() {
        createdAt = new Date();
    }
}
