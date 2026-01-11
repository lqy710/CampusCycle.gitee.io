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
            @RequestParam Long transactionId,
            @RequestParam Integer rating,
            @RequestParam String content,
            @AuthenticationPrincipal User user) {
        ReviewDTO review = reviewService.createReview(transactionId, user, rating, content);
        return ResponseResult.success(review);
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
        List<ReviewDTO> reviews = reviewService.getReviewsByProduct(productId);
        return ResponseResult.success(reviews);
    }
}