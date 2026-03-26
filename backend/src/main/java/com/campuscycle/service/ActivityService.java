package com.campuscycle.service;

import com.campuscycle.dto.*;
import com.campuscycle.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ActivityService {
    // 活动管理
    Activity createActivity(ActivityDTO activityDTO);
    Activity updateActivity(Long id, ActivityDTO activityDTO);
    void deleteActivity(Long id);
    Activity getActivityById(Long id);
    Page<Activity> getActivities(Pageable pageable, String status, String type, String keyword);
    
    // 活动状态管理
    void updateActivityStatus(Long id, String status);
    
    // 活动展示
    List<Activity> getUpcomingActivities();
    List<Activity> getOngoingActivities();
    List<Activity> getEndedActivities();
    List<Activity> getPopularActivities(int limit);
    List<Activity> getLatestActivities(int limit);
    List<Activity> searchActivities(String keyword);
    
    // 活动参与
    boolean participateActivity(Long activityId, Long userId);
    boolean cancelParticipation(Long activityId, Long userId);
    boolean hasParticipated(Long activityId, Long userId);
    List<Activity> getUserParticipatedActivities(Long userId);
    
    // 活动商品
    void addActivityProduct(Long activityId, ActivityProductDTO productDTO);
    void updateActivityProduct(Long activityId, Long productId, ActivityProductDTO productDTO);
    void removeActivityProduct(Long activityId, Long productId);
    List<ActivityProductDTO> getActivityProducts(Long activityId);
    
    // 活动评论
    ActivityCommentDTO addComment(Long activityId, Long userId, String content);
    void deleteComment(Long commentId);
    void likeComment(Long commentId);
    List<ActivityCommentDTO> getActivityComments(Long activityId, Long userId, Pageable pageable);
    
    // 活动互动
    void likeActivity(Long activityId);
    void shareActivity(Long activityId);
    void viewActivity(Long activityId);
    
    // 活动数据
    ActivityDataDTO getActivityDataOverview(Long activityId);
    List<ActivityDataDTO> getActivityDataTrend(Long activityId, LocalDate startDate, LocalDate endDate);
    void recordActivityData(Long activityId, LocalDateTime dateTime);
    
    // 活动统计
    ActivityStatisticsDTO getActivityStatistics();
}