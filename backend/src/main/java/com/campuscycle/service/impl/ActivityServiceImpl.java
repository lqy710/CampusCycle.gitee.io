package com.campuscycle.service.impl;

import com.campuscycle.dto.*;
import com.campuscycle.entity.*;
import com.campuscycle.repository.*;
import com.campuscycle.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {
    
    private final ActivityRepository activityRepository;
    private final ActivityProductRepository activityProductRepository;
    private final ActivityParticipationRepository activityParticipationRepository;
    private final ActivityCommentRepository activityCommentRepository;
    private final ActivityDataRepository activityDataRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    
    @Override
    @Transactional
    public Activity createActivity(ActivityDTO activityDTO) {
        Activity activity = new Activity();
        mapActivityDTOToEntity(activityDTO, activity);
        activity.setStatus("draft");
        activity.setParticipantCount(0);
        activity.setViewCount(0);
        activity.setShareCount(0);
        activity.setLikeCount(0);
        activity.setCreateTime(LocalDateTime.now());
        activity.setUpdateTime(LocalDateTime.now());
        return activityRepository.save(activity);
    }
    
    @Override
    @Transactional
    public Activity updateActivity(Long id, ActivityDTO activityDTO) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        mapActivityDTOToEntity(activityDTO, activity);
        activity.setUpdateTime(LocalDateTime.now());
        return activityRepository.save(activity);
    }
    
    @Override
    @Transactional
    public void deleteActivity(Long id) {
        activityRepository.deleteById(id);
    }
    
    @Override
    public Activity getActivityById(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        return activity;
    }
    
    @Override
    public Page<Activity> getActivities(Pageable pageable, String status, String type, String keyword) {
        return activityRepository.findActivitiesWithFilters(status, type, keyword, pageable);
    }
    
    @Override
    @Transactional
    public void updateActivityStatus(Long id, String status) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        activity.setStatus(status);
        activity.setUpdateTime(LocalDateTime.now());
        activityRepository.save(activity);
    }
    
    @Override
    public List<Activity> getUpcomingActivities() {
        return activityRepository.findUpcomingActivities(LocalDateTime.now());
    }
    
    @Override
    public List<Activity> getOngoingActivities() {
        return activityRepository.findOngoingActivities(LocalDateTime.now());
    }
    
    @Override
    public List<Activity> getEndedActivities() {
        return activityRepository.findEndedActivities(LocalDateTime.now());
    }
    
    @Override
    public List<Activity> getPopularActivities(int limit) {
        LocalDateTime now = LocalDateTime.now();
        List<Activity> activities = activityRepository.findPopularActivities(now);
        System.out.println("=== getPopularActivities ===");
        System.out.println("当前时间: " + now);
        System.out.println("查询到的活动数量: " + activities.size());
        activities.forEach(a -> System.out.println("活动: " + a.getName() + ", status=" + a.getStatus() + ", endTime=" + a.getEndTime()));
        return activities.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Activity> getLatestActivities(int limit) {
        return activityRepository.findByStatusOrderByCreateTimeDesc("published").stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Activity> searchActivities(String keyword) {
        return activityRepository.searchActivities(keyword);
    }
    
    @Override
    @Transactional
    public boolean participateActivity(Long activityId, Long userId) {
        if (hasParticipated(activityId, userId)) {
            throw new RuntimeException("您已经参与过此活动");
        }
        
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        if (!"published".equals(activity.getStatus())) {
            throw new RuntimeException("活动未发布，无法参与");
        }
        
        if (activity.getEndTime() != null && LocalDateTime.now().isAfter(activity.getEndTime())) {
            throw new RuntimeException("活动已结束，无法参与");
        }
        
        ActivityParticipation participation = new ActivityParticipation();
        participation.setActivityId(activityId);
        participation.setUserId(userId);
        participation.setParticipateTime(LocalDateTime.now());
        participation.setStatus("participated");
        activityParticipationRepository.save(participation);
        
        activity.setParticipantCount(activity.getParticipantCount() + 1);
        activityRepository.save(activity);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean cancelParticipation(Long activityId, Long userId) {
        ActivityParticipation participation = activityParticipationRepository.findByActivityIdAndUserId(activityId, userId);
        if (participation == null) {
            return false;
        }
        
        activityParticipationRepository.delete(participation);
        
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        activity.setParticipantCount(Math.max(0, activity.getParticipantCount() - 1));
        activityRepository.save(activity);
        
        return true;
    }
    
    @Override
    public boolean hasParticipated(Long activityId, Long userId) {
        return activityParticipationRepository.findByActivityIdAndUserId(activityId, userId) != null;
    }
    
    @Override
    public List<Activity> getUserParticipatedActivities(Long userId) {
        List<ActivityParticipation> participations = activityParticipationRepository.findByUserId(userId);
        return participations.stream()
                .map(p -> activityRepository.findById(p.getActivityId()).orElse(null))
                .filter(a -> a != null)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void addActivityProduct(Long activityId, ActivityProductDTO productDTO) {
        activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        productRepository.findById(productDTO.getProductId())
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        
        if (activityProductRepository.findByActivityIdAndProductId(activityId, productDTO.getProductId()) != null) {
            throw new RuntimeException("商品已添加到活动");
        }
        
        ActivityProduct activityProduct = new ActivityProduct();
        activityProduct.setActivityId(activityId);
        activityProduct.setProductId(productDTO.getProductId());
        activityProduct.setDiscount(productDTO.getDiscount());
        activityProduct.setOriginalPrice(productDTO.getOriginalPrice());
        activityProduct.setActivityPrice(productDTO.getActivityPrice());
        activityProduct.setStock(productDTO.getStock());
        activityProduct.setSortOrder(productDTO.getSortOrder());
        
        activityProductRepository.save(activityProduct);
    }
    
    @Override
    @Transactional
    public void updateActivityProduct(Long activityId, Long productId, ActivityProductDTO productDTO) {
        ActivityProduct activityProduct = activityProductRepository.findByActivityIdAndProductId(activityId, productId);
        if (activityProduct == null) {
            throw new RuntimeException("活动商品不存在");
        }
        
        activityProduct.setDiscount(productDTO.getDiscount());
        activityProduct.setOriginalPrice(productDTO.getOriginalPrice());
        activityProduct.setActivityPrice(productDTO.getActivityPrice());
        activityProduct.setStock(productDTO.getStock());
        activityProduct.setSortOrder(productDTO.getSortOrder());
        
        activityProductRepository.save(activityProduct);
    }
    
    @Override
    @Transactional
    public void removeActivityProduct(Long activityId, Long productId) {
        ActivityProduct activityProduct = activityProductRepository.findByActivityIdAndProductId(activityId, productId);
        if (activityProduct != null) {
            activityProductRepository.delete(activityProduct);
        }
    }
    
    @Override
    public List<ActivityProductDTO> getActivityProducts(Long activityId) {
        List<ActivityProduct> products = activityProductRepository.findByActivityId(activityId);
        return products.stream()
                .map(this::mapActivityProductToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public ActivityCommentDTO addComment(Long activityId, Long userId, String content) {
        activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        ActivityComment comment = new ActivityComment();
        comment.setActivityId(activityId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setLikeCount(0);
        comment.setCreateTime(LocalDateTime.now());
        
        ActivityComment savedComment = activityCommentRepository.save(comment);
        
        ActivityCommentDTO commentDTO = new ActivityCommentDTO();
        commentDTO.setId(savedComment.getId());
        commentDTO.setActivityId(savedComment.getActivityId());
        commentDTO.setUserId(savedComment.getUserId());
        commentDTO.setUsername(user.getUsername());
        commentDTO.setUserAvatar(user.getAvatar());
        commentDTO.setContent(savedComment.getContent());
        commentDTO.setLikeCount(savedComment.getLikeCount());
        commentDTO.setIsLiked(false);
        commentDTO.setCreateTime(savedComment.getCreateTime());
        
        return commentDTO;
    }
    
    @Override
    @Transactional
    public void deleteComment(Long commentId) {
        activityCommentRepository.deleteById(commentId);
    }
    
    @Override
    @Transactional
    public void likeComment(Long commentId) {
        ActivityComment comment = activityCommentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        comment.setLikeCount(comment.getLikeCount() + 1);
        activityCommentRepository.save(comment);
    }
    
    @Override
    public List<ActivityCommentDTO> getActivityComments(Long activityId, Long userId, Pageable pageable) {
        List<ActivityComment> comments = activityCommentRepository.findByActivityIdOrderByCreateTimeDesc(activityId);
        return comments.stream()
                .map(comment -> {
                    ActivityCommentDTO dto = new ActivityCommentDTO();
                    dto.setId(comment.getId());
                    dto.setActivityId(comment.getActivityId());
                    dto.setUserId(comment.getUserId());
                    
                    User user = userRepository.findById(comment.getUserId()).orElse(null);
                    if (user != null) {
                        dto.setUsername(user.getUsername());
                        dto.setUserAvatar(user.getAvatar());
                    }
                    
                    dto.setContent(comment.getContent());
                    dto.setLikeCount(comment.getLikeCount());
                    dto.setIsLiked(false);
                    dto.setCreateTime(comment.getCreateTime());
                    
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void likeActivity(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        activity.setLikeCount(activity.getLikeCount() + 1);
        activityRepository.save(activity);
    }
    
    @Override
    @Transactional
    public void shareActivity(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        activity.setShareCount(activity.getShareCount() + 1);
        activityRepository.save(activity);
    }
    
    @Override
    @Transactional
    public void viewActivity(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        activity.setViewCount(activity.getViewCount() + 1);
        activityRepository.save(activity);
    }
    
    @Override
    public ActivityDataDTO getActivityDataOverview(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        ActivityDataDTO dto = new ActivityDataDTO();
        dto.setActivityId(activityId);
        dto.setParticipateCount(activity.getParticipantCount());
        dto.setViewCount(activity.getViewCount());
        dto.setShareCount(activity.getShareCount());
        
        return dto;
    }
    
    @Override
    public List<ActivityDataDTO> getActivityDataTrend(Long activityId, LocalDate startDate, LocalDate endDate) {
        List<ActivityData> dataList = activityDataRepository.findByActivityIdAndDateBetween(activityId, startDate, endDate);
        return dataList.stream()
                .map(data -> {
                    ActivityDataDTO dto = new ActivityDataDTO();
                    dto.setId(data.getId());
                    dto.setActivityId(data.getActivityId());
                    dto.setDate(data.getDate());
                    dto.setParticipateCount(data.getParticipateCount());
                    dto.setViewCount(data.getViewCount());
                    dto.setShareCount(data.getShareCount());
                    dto.setTransactionCount(data.getTransactionCount());
                    dto.setTransactionAmount(data.getTransactionAmount());
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void recordActivityData(Long activityId, LocalDateTime dateTime) {
        LocalDate date = dateTime.toLocalDate();
        ActivityData activityData = activityDataRepository.findByActivityIdAndDate(activityId, date);
        
        if (activityData == null) {
            activityData = new ActivityData();
            activityData.setActivityId(activityId);
            activityData.setDate(date);
            activityData.setParticipateCount(1);
            activityData.setViewCount(0);
            activityData.setShareCount(0);
            activityData.setTransactionCount(0);
            activityData.setTransactionAmount(0.0);
        } else {
            activityData.setParticipateCount(activityData.getParticipateCount() + 1);
        }
        
        activityDataRepository.save(activityData);
    }
    
    @Override
    public ActivityStatisticsDTO getActivityStatistics() {
        ActivityStatisticsDTO stats = new ActivityStatisticsDTO();
        
        long totalActivities = activityRepository.count();
        stats.setTotalActivities((int) totalActivities);
        
        List<Activity> ongoing = activityRepository.findOngoingActivities(LocalDateTime.now());
        stats.setOngoingActivities(ongoing != null ? ongoing.size() : 0);
        
        List<Activity> upcoming = activityRepository.findUpcomingActivities(LocalDateTime.now());
        stats.setUpcomingActivities(upcoming != null ? upcoming.size() : 0);
        
        List<Activity> ended = activityRepository.findEndedActivities(LocalDateTime.now());
        stats.setEndedActivities(ended != null ? ended.size() : 0);
        
        stats.setTotalParticipants(0);
        stats.setTotalViews(0);
        stats.setTotalShares(0);
        stats.setTotalComments(0);
        stats.setTotalTransactionAmount(0.0);
        
        stats.setGrowthRate(0.0);
        
        return stats;
    }
    
    private void mapActivityDTOToEntity(ActivityDTO dto, Activity entity) {
        entity.setName(dto.getName());
        entity.setType(dto.getType());
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (dto.getStartTime() != null && !dto.getStartTime().isEmpty()) {
            entity.setStartTime(LocalDateTime.parse(dto.getStartTime(), formatter));
        }
        if (dto.getEndTime() != null && !dto.getEndTime().isEmpty()) {
            entity.setEndTime(LocalDateTime.parse(dto.getEndTime(), formatter));
        }
        
        entity.setDescription(dto.getDescription());
        entity.setPosterUrl(dto.getPosterUrl());
        entity.setRules(dto.getRules());
        entity.setLocation(dto.getLocation());
        entity.setCreatorId(dto.getCreatorId());
    }
    
    private ActivityProductDTO mapActivityProductToDTO(ActivityProduct product) {
        ActivityProductDTO dto = new ActivityProductDTO();
        dto.setId(product.getId());
        dto.setActivityId(product.getActivityId());
        dto.setProductId(product.getProductId());
        dto.setDiscount(product.getDiscount());
        dto.setOriginalPrice(product.getOriginalPrice());
        dto.setActivityPrice(product.getActivityPrice());
        dto.setStock(product.getStock());
        dto.setSortOrder(product.getSortOrder());
        
        Product productEntity = productRepository.findById(product.getProductId()).orElse(null);
        if (productEntity != null) {
            dto.setProductName(productEntity.getName());
            dto.setProductImage(productEntity.getImage());
        }
        
        return dto;
    }
}
