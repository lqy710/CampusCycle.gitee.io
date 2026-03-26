package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.User;
import com.campuscycle.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 收藏控制器
 * 处理收藏相关的HTTP请求
 */
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    /**
     * 添加收藏
     * @param productId 商品ID
     * @param user 当前登录用户
     * @return 响应结果
     */
    @PostMapping("/products/{productId}")
    public ResponseResult<?> addFavorite(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseResult.error(401, "未认证");
        }
        
        try {
            favoriteService.addFavorite(productId, user.getId());
            return ResponseResult.success("收藏成功");
        } catch (Exception e) {
            return ResponseResult.error(400, e.getMessage());
        }
    }
    
    /**
     * 取消收藏
     * @param productId 商品ID
     * @param user 当前登录用户
     * @return 响应结果
     */
    @DeleteMapping("/products/{productId}")
    public ResponseResult<?> removeFavorite(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseResult.error(401, "未认证");
        }
        
        try {
            favoriteService.removeFavorite(productId, user.getId());
            return ResponseResult.success("取消收藏成功");
        } catch (Exception e) {
            return ResponseResult.error(400, e.getMessage());
        }
    }
    
    /**
     * 检查是否已收藏
     * @param productId 商品ID
     * @param user 当前登录用户
     * @return 响应结果
     */
    @GetMapping("/check/{productId}")
    public ResponseResult<Boolean> checkFavorite(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseResult.success(false);
        }
        
        boolean isFavorited = favoriteService.isFavorited(productId, user.getId());
        return ResponseResult.success(isFavorited);
    }
    
    /**
     * 获取收藏列表
     * @param user 当前登录用户
     * @return 响应结果
     */
    @GetMapping
    public ResponseResult<List<ProductDTO>> getFavorites(
            @AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseResult.error(401, "未认证");
        }
        
        List<ProductDTO> favorites = favoriteService.getFavorites(user.getId());
        return ResponseResult.success(favorites);
    }
    
    /**
     * 获取用户收藏的商品ID列表
     * @param user 当前登录用户
     * @return 响应结果
     */
    @GetMapping("/product-ids")
    public ResponseResult<List<Long>> getFavoriteProductIds(
            @AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseResult.success(List.of());
        }
        
        List<Long> productIds = favoriteService.getFavoriteProductIds(user.getId());
        return ResponseResult.success(productIds);
    }
}
