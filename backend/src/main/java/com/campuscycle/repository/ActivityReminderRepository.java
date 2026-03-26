package com.campuscycle.repository;

import com.campuscycle.entity.ActivityReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityReminderRepository extends JpaRepository<ActivityReminder, Long> {
    
    boolean existsByActivityIdAndUserIdAndReminderType(Long activityId, Long userId, String reminderType);
    
    java.util.List<ActivityReminder> findByUserId(Long userId);
}
