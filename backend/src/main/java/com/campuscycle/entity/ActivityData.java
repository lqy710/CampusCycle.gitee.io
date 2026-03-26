package com.campuscycle.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "activity_data")
public class ActivityData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "activity_id")
    private Long activityId;
    
    @Column(name = "date")
    private LocalDate date;
    
    @Column(name = "participate_count")
    private Integer participateCount = 0;
    
    @Column(name = "view_count")
    private Integer viewCount = 0;
    
    @Column(name = "share_count")
    private Integer shareCount = 0;
    
    @Column(name = "transaction_count")
    private Integer transactionCount = 0;
    
    @Column(name = "transaction_amount")
    private Double transactionAmount = 0.0;
    
    // 关联关系
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "activity_id", insertable = false, updatable = false)
    private Activity activity;
}