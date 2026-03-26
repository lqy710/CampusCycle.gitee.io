package com.campuscycle.repository;

import com.campuscycle.entity.ActivityParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityParticipationRepository extends JpaRepository<ActivityParticipation, Long> {
    
    // 根据活动ID查询参与记录
    List<ActivityParticipation> findByActivityId(Long activityId);
    
    // 根据用户ID查询参与记录
    List<ActivityParticipation> findByUserId(Long userId);
    
    // 根据活动ID和用户ID查询参与记录
    ActivityParticipation findByActivityIdAndUserId(Long activityId, Long userId);
    
    // 统计活动参与人数
    long countByActivityId(Long activityId);
    
    // 根据活动ID删除参与记录
    void deleteByActivityId(Long activityId);
}