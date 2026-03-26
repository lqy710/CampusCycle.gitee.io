package com.campuscycle.controller;

import com.campuscycle.common.PageResult;
import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.User;
import com.campuscycle.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 推荐系统控制器
 */
@RestController
@RequestMapping("/api/recommend")
public class RecommendationController {
    
    @Autowired
    private RecommendationService recommendationService;
    
    /**
     * 获取首页推荐商品
     */
    @GetMapping("/home")
    public ResponseResult<PageResult<ProductDTO>> getHomeRecommendations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PageResult<ProductDTO> recommendations = recommendationService.getHomeRecommendations(pageable, user);
        return ResponseResult.success(recommendations);
    }
    
    /**
     * 获取相关商品推荐（路径参数方式）
     */
    @GetMapping("/related/{productId}")
    public ResponseResult<List<ProductDTO>> getRelatedRecommendations(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "5") int limit,
            @AuthenticationPrincipal User user) {
        List<ProductDTO> recommendations = recommendationService.getRelatedRecommendations(productId, limit, user);
        return ResponseResult.success(recommendations);
    }
    
    /**
     * 获取相关商品推荐（查询参数方式，兼容前端）
     */
    @GetMapping("/related")
    public ResponseResult<List<ProductDTO>> getRelatedRecommendationsByQuery(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "5") int limit,
            @AuthenticationPrincipal User user) {
        List<ProductDTO> recommendations = recommendationService.getRelatedRecommendations(productId, limit, user);
        return ResponseResult.success(recommendations);
    }
    
    /**
     * 获取猜你喜欢商品
     */
    @GetMapping("/like")
    public ResponseResult<PageResult<ProductDTO>> getRecommendedForYou(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PageResult<ProductDTO> recommendations = recommendationService.getRecommendedForYou(pageable, user);
        return ResponseResult.success(recommendations);
    }
}
