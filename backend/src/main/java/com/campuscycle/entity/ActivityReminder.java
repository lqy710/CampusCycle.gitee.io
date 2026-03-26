package com.campuscycle.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "activity_reminder", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"activity_id", "user_id", "reminder_type"})
})
public class ActivityReminder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "activity_id", nullable = false)
    private Long activityId;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "reminder_type", nullable = false)
    private String reminderType;
    
    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;
    
    @ManyToOne
    @JoinColumn(name = "activity_id", insertable = false, updatable = false)
    private Activity activity;
    
    @ManyToOne
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
}
