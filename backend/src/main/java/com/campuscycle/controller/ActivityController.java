package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.*;
import com.campuscycle.entity.Activity;
import com.campuscycle.scheduled.ActivityReminderScheduler;
import com.campuscycle.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {
    
    private final ActivityService activityService;
    private final ActivityReminderScheduler activityReminderScheduler;
    
    // 活动管理API
    @PostMapping
    public ResponseEntity<ResponseResult<Activity>> createActivity(@RequestBody ActivityDTO activityDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        activityDTO.setCreatorId(userId);
        Activity activity = activityService.createActivity(activityDTO);
        return ResponseEntity.ok(ResponseResult.success(activity));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ResponseResult<Activity>> updateActivity(@PathVariable Long id, @RequestBody ActivityDTO activityDTO) {
        Activity activity = activityService.updateActivity(id, activityDTO);
        return ResponseEntity.ok(ResponseResult.success(activity));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseResult<String>> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return ResponseEntity.ok(ResponseResult.success("活动删除成功"));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ResponseResult<Activity>> getActivityById(@PathVariable Long id) {
        Activity activity = activityService.getActivityById(id);
        return ResponseEntity.ok(ResponseResult.success(activity));
    }
    
    @GetMapping
    public ResponseEntity<ResponseResult<Map<String, Object>>> getActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Activity> activities = activityService.getActivities(pageable, status, type, keyword);
        
        return ResponseEntity.ok(ResponseResult.success(Map.of(
                "list", activities.getContent(),
                "total", activities.getTotalElements()
        )));
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<ResponseResult<String>> updateActivityStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        activityService.updateActivityStatus(id, status);
        return ResponseEntity.ok(ResponseResult.success("活动状态更新成功"));
    }
    
    // 活动展示API
    @GetMapping("/upcoming/list")
    public ResponseEntity<ResponseResult<List<Activity>>> getUpcomingActivities() {
        List<Activity> activities = activityService.getUpcomingActivities();
        return ResponseEntity.ok(ResponseResult.success(activities));
    }
    
    @GetMapping("/ongoing/list")
    public ResponseEntity<ResponseResult<List<Activity>>> getOngoingActivities() {
        List<Activity> activities = activityService.getOngoingActivities();
        return ResponseEntity.ok(ResponseResult.success(activities));
    }
    
    @GetMapping("/ended/list")
    public ResponseEntity<ResponseResult<List<Activity>>> getEndedActivities() {
        List<Activity> activities = activityService.getEndedActivities();
        return ResponseEntity.ok(ResponseResult.success(activities));
    }
    
    @GetMapping("/popular/list")
    public ResponseEntity<ResponseResult<List<Activity>>> getPopularActivities(@RequestParam(defaultValue = "10") int limit) {
        List<Activity> activities = activityService.getPopularActivities(limit);
        return ResponseEntity.ok(ResponseResult.success(activities));
    }
    
    @GetMapping("/latest/list")
    public ResponseEntity<ResponseResult<List<Activity>>> getLatestActivities(@RequestParam(defaultValue = "10") int limit) {
        List<Activity> activities = activityService.getLatestActivities(limit);
        return ResponseEntity.ok(ResponseResult.success(activities));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ResponseResult<List<Activity>>> searchActivities(@RequestParam String keyword) {
        List<Activity> activities = activityService.searchActivities(keyword);
        return ResponseEntity.ok(ResponseResult.success(activities));
    }
    
    // 活动参与API
    @PostMapping("/{id}/participate")
    public ResponseEntity<ResponseResult<?>> participateActivity(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        try {
            boolean success = activityService.participateActivity(id, userId);
            if (success) {
                return ResponseEntity.ok(ResponseResult.success(Map.of("success", true)));
            } else {
                return ResponseEntity.ok(ResponseResult.error(400, "无法参与活动，请检查活动状态或是否已参与"));
            }
        } catch (RuntimeException e) {
            return ResponseEntity.ok(ResponseResult.error(400, e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/cancel-participation")
    public ResponseEntity<ResponseResult<Map<String, Boolean>>> cancelParticipation(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        boolean success = activityService.cancelParticipation(id, userId);
        return ResponseEntity.ok(ResponseResult.success(Map.of("success", success)));
    }
    
    @GetMapping("/{id}/check-participation")
    public ResponseEntity<ResponseResult<Map<String, Boolean>>> checkParticipation(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        boolean hasParticipated = activityService.hasParticipated(id, userId);
        return ResponseEntity.ok(ResponseResult.success(Map.of("participated", hasParticipated)));
    }
    
    @GetMapping("/user/participated")
    public ResponseEntity<ResponseResult<List<Activity>>> getUserParticipatedActivities() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        List<Activity> activities = activityService.getUserParticipatedActivities(userId);
        return ResponseEntity.ok(ResponseResult.success(activities));
    }
    
    // 活动商品API
    @PostMapping("/{id}/products")
    public ResponseEntity<ResponseResult<String>> addActivityProduct(@PathVariable Long id, @RequestBody ActivityProductDTO productDTO) {
        activityService.addActivityProduct(id, productDTO);
        return ResponseEntity.ok(ResponseResult.success("活动商品添加成功"));
    }
    
    @PutMapping("/{id}/products/{productId}")
    public ResponseEntity<ResponseResult<String>> updateActivityProduct(
            @PathVariable Long id, 
            @PathVariable Long productId, 
            @RequestBody ActivityProductDTO productDTO) {
        activityService.updateActivityProduct(id, productId, productDTO);
        return ResponseEntity.ok(ResponseResult.success("活动商品更新成功"));
    }
    
    @DeleteMapping("/{id}/products/{productId}")
    public ResponseEntity<ResponseResult<String>> removeActivityProduct(@PathVariable Long id, @PathVariable Long productId) {
        activityService.removeActivityProduct(id, productId);
        return ResponseEntity.ok(ResponseResult.success("活动商品删除成功"));
    }
    
    @GetMapping("/{id}/products")
    public ResponseEntity<ResponseResult<Map<String, Object>>> getActivityProducts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<ActivityProductDTO> products = activityService.getActivityProducts(id);
        return ResponseEntity.ok(ResponseResult.success(Map.of(
                "list", products,
                "total", products.size()
        )));
    }
    
    // 活动评论API
    @PostMapping("/{id}/comments")
    public ResponseEntity<ResponseResult<ActivityCommentDTO>> addComment(
            @PathVariable Long id, 
            @RequestBody Map<String, String> request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        String content = request.get("content");
        ActivityCommentDTO commentDTO = activityService.addComment(id, userId, content);
        return ResponseEntity.ok(ResponseResult.success(commentDTO));
    }
    
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ResponseResult<String>> deleteComment(@PathVariable Long commentId) {
        activityService.deleteComment(commentId);
        return ResponseEntity.ok(ResponseResult.success("评论删除成功"));
    }
    
    @PostMapping("/comments/{commentId}/like")
    public ResponseEntity<ResponseResult<Map<String, Boolean>>> likeComment(@PathVariable Long commentId) {
        activityService.likeComment(commentId);
        return ResponseEntity.ok(ResponseResult.success(Map.of("success", true)));
    }
    
    @GetMapping("/{id}/comments")
    public ResponseEntity<ResponseResult<Map<String, Object>>> getActivityComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        List<ActivityCommentDTO> comments = activityService.getActivityComments(id, userId, pageable);
        return ResponseEntity.ok(ResponseResult.success(Map.of(
                "list", comments,
                "total", comments.size()
        )));
    }
    
    // 活动互动API
    @PostMapping("/{id}/like")
    public ResponseEntity<ResponseResult<Map<String, Boolean>>> likeActivity(@PathVariable Long id) {
        activityService.likeActivity(id);
        return ResponseEntity.ok(ResponseResult.success(Map.of("success", true)));
    }
    
    @PostMapping("/{id}/share")
    public ResponseEntity<ResponseResult<Map<String, Boolean>>> shareActivity(@PathVariable Long id) {
        activityService.shareActivity(id);
        return ResponseEntity.ok(ResponseResult.success(Map.of("success", true)));
    }
    
    @PostMapping("/{id}/view")
    public ResponseEntity<ResponseResult<Map<String, Boolean>>> viewActivity(@PathVariable Long id) {
        activityService.viewActivity(id);
        return ResponseEntity.ok(ResponseResult.success(Map.of("success", true)));
    }
    
    // 活动数据API
    @GetMapping("/{id}/analytics/overview")
    public ResponseEntity<ActivityDataDTO> getActivityDataOverview(@PathVariable Long id) {
        ActivityDataDTO overview = activityService.getActivityDataOverview(id);
        return new ResponseEntity<>(overview, HttpStatus.OK);
    }
    
    @GetMapping("/{id}/analytics/trend")
    public ResponseEntity<List<ActivityDataDTO>> getActivityDataTrend(
            @PathVariable Long id,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        List<ActivityDataDTO> trend = activityService.getActivityDataTrend(id, start, end);
        return new ResponseEntity<>(trend, HttpStatus.OK);
    }
    
    @GetMapping("/analytics/statistics")
    public ResponseEntity<ActivityStatisticsDTO> getActivityStatistics() {
        ActivityStatisticsDTO statistics = activityService.getActivityStatistics();
        return new ResponseEntity<>(statistics, HttpStatus.OK);
    }
    
    // 辅助方法
    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("用户未登录");
        }
        // 这里假设用户ID存储在authentication的principal中
        // 实际实现需要根据项目的认证方式调整
        return 1L; // 临时返回固定值，实际应该从认证信息中获取
    }
    
    // 测试接口：手动触发活动提醒
    @PostMapping("/test/send-reminders")
    public ResponseEntity<ResponseResult<String>> testSendReminders() {
        activityReminderScheduler.sendTestReminders();
        return ResponseEntity.ok(ResponseResult.success("活动提醒已发送"));
    }
}
