package com.campuscycle.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "activity_participation")
public class ActivityParticipation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "activity_id")
    private Long activityId;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "participate_time")
    private LocalDateTime participateTime;
    
    @Column(name = "status")
    private String status; // participated, cancelled
    
    @Column(name = "reward")
    private String reward;
    
    // 关联关系
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "activity_id", insertable = false, updatable = false)
    private Activity activity;
    
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
}