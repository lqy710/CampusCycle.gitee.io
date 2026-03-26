package com.campuscycle.repository;

import com.campuscycle.entity.ActivityComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityCommentRepository extends JpaRepository<ActivityComment, Long> {
    
    // 根据活动ID查询评论
    List<ActivityComment> findByActivityIdOrderByCreateTimeDesc(Long activityId);
    
    // 根据用户ID查询评论
    List<ActivityComment> findByUserIdOrderByCreateTimeDesc(Long userId);
    
    // 根据用户ID查询评论
    List<ActivityComment> findByUserId(Long userId);
    
    // 统计活动评论数
    long countByActivityId(Long activityId);
    
    // 根据活动ID删除评论
    void deleteByActivityId(Long activityId);
}