package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.ReviewDTO;
import com.campuscycle.entity.User;
import com.campuscycle.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    /**
     * 创建评价
     */
    @PostMapping
    public ResponseResult<ReviewDTO> createReview(
            @RequestBody ReviewRequest request,
            @AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseResult.error(401, "用户未登录");
        }
        ReviewDTO review = reviewService.createReview(request.getTransactionId(), user, request.getRating(), request.getContent(), request.getImages());
        return ResponseResult.success(review);
    }
    
    /**
     * 评价请求DTO
     */
    static class ReviewRequest {
        private Long transactionId;
        private Integer rating;
        private String content;
        private String images;
        
        // Getters and setters
        public Long getTransactionId() {
            return transactionId;
        }
        
        public void setTransactionId(Long transactionId) {
            this.transactionId = transactionId;
        }
        
        public Integer getRating() {
            return rating;
        }
        
        public void setRating(Integer rating) {
            this.rating = rating;
        }
        
        public String getContent() {
            return content;
        }
        
        public void setContent(String content) {
            this.content = content;
        }
        
        public String getImages() {
            return images;
        }
        
        public void setImages(String images) {
            this.images = images;
        }
    }
    
    /**
     * 获取评价详情
     */
    @GetMapping("/{reviewId}")
    public ResponseResult<ReviewDTO> getReviewById(@PathVariable Long reviewId) {
        ReviewDTO review = reviewService.getReviewById(reviewId);
        return ResponseResult.success(review);
    }
    
    /**
     * 获取评价者的评价列表
     */
    @GetMapping("/reviewer/{reviewerId}")
    public ResponseResult<List<ReviewDTO>> getReviewsByReviewer(@PathVariable Long reviewerId) {
        List<ReviewDTO> reviews = reviewService.getReviewsByReviewer(reviewerId);
        return ResponseResult.success(reviews);
    }
    
    /**
     * 获取被评价者的评价列表
     */
    @GetMapping("/reviewee/{revieweeId}")
    public ResponseResult<List<ReviewDTO>> getReviewsByReviewee(@PathVariable Long revieweeId) {
        List<ReviewDTO> reviews = reviewService.getReviewsByReviewee(revieweeId);
        return ResponseResult.success(reviews);
    }
    
    /**
     * 获取用户的平均评分
     */
    @GetMapping("/average/{userId}")
    public ResponseResult<Double> getAverageRatingByUserId(@PathVariable Long userId) {
        Double averageRating = reviewService.getAverageRatingByUserId(userId);
        return ResponseResult.success(averageRating);
    }
    
    /**
     * 获取用户的评价数量
     */
    @GetMapping("/count/{userId}")
    public ResponseResult<Long> getReviewCountByUserId(@PathVariable Long userId) {
        long count = reviewService.getReviewCountByUserId(userId);
        return ResponseResult.success(count);
    }
    
    /**
     * 根据商品ID获取评价列表
     */
    @GetMapping("/product/{productId}")
    public ResponseResult<List<ReviewDTO>> getReviewsByProduct(@PathVariable Long productId) {
        try {
            List<ReviewDTO> reviews = reviewService.getReviewsByProduct(productId);
            return ResponseResult.success(reviews);
        } catch (Exception e) {
            return ResponseResult.error(500, "获取商品评价失败: " + e.getMessage());
        }
    }
    
    /**
     * 回复评价
     */
    @PutMapping("/{reviewId}/reply")
    public ResponseResult<ReviewDTO> replyToReview(
            @PathVariable Long reviewId,
            @RequestBody ReplyRequest request,
            @AuthenticationPrincipal User user) {
        ReviewDTO review = reviewService.replyToReview(reviewId, user, request.getReplyContent());
        return ResponseResult.success(review);
    }
    
    /**
     * 回复请求DTO
     */
    static class ReplyRequest {
        private String replyContent;
        
        public String getReplyContent() {
            return replyContent;
        }
        
        public void setReplyContent(String replyContent) {
            this.replyContent = replyContent;
        }
    }
    
    /**
     * 举报评价
     */
    @PostMapping("/{reviewId}/report")
    public ResponseResult<Void> reportReview(
            @PathVariable Long reviewId,
            @RequestBody ReportRequest request,
            @AuthenticationPrincipal User user) {
        reviewService.reportReview(reviewId, user, request.getReason());
        return ResponseResult.success();
    }
    
    /**
     * 根据交易ID获取评价
     */
    @GetMapping("/transaction/{transactionId}")
    public ResponseResult<ReviewDTO> getReviewByTransaction(
            @PathVariable Long transactionId) {
        ReviewDTO review = reviewService.getReviewByTransactionId(transactionId);
        if (review == null) {
            return ResponseResult.success(null);
        }
        return ResponseResult.success(review);
    }
    
    /**
     * 根据查询参数获取评价列表（支持productId和userId）
     */
    @GetMapping
    public ResponseResult<List<ReviewDTO>> getReviews(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long userId) {
        try {
            if (productId != null) {
                List<ReviewDTO> reviews = reviewService.getReviewsByProduct(productId);
                return ResponseResult.success(reviews);
            } else if (userId != null) {
                List<ReviewDTO> reviews = reviewService.getReviewsByReviewee(userId);
                return ResponseResult.success(reviews);
            } else {
                List<ReviewDTO> reviews = reviewService.getAllReviews();
                return ResponseResult.success(reviews);
            }
        } catch (Exception e) {
            return ResponseResult.error(500, "获取评价列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 举报请求DTO
     */
    static class ReportRequest {
        private String reason;
        
        public String getReason() {
            return reason;
        }
        
        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}