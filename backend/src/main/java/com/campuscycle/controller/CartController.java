package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.CartItemDTO;
import com.campuscycle.entity.User;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElse(null);
        return user != null ? user.getId() : null;
    }
    
    /**
     * 获取购物车列表
     */
    @GetMapping("/list")
    public ResponseResult<List<CartItemDTO>> getCart(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            if (userId == null) {
                return ResponseResult.error(401, "用户未登录");
            }
            List<CartItemDTO> cartItems = cartService.getCart(userId);
            return ResponseResult.success(cartItems);
        } catch (Exception e) {
            return ResponseResult.error(500, "获取购物车失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public ResponseResult<Void> addToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CartItemDTO cartItemDTO) {
        try {
            Long userId = getCurrentUserId(userDetails);
            if (userId == null) {
                return ResponseResult.error(401, "用户未登录");
            }
            cartService.addToCart(cartItemDTO, userId);
            return ResponseResult.success(null);
        } catch (Exception e) {
            return ResponseResult.error(500, "添加到购物车失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新购物车商品数量
     */
    @PutMapping("/update/{itemId}")
    public ResponseResult<Void> updateQuantity(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {
        try {
            Long userId = getCurrentUserId(userDetails);
            if (userId == null) {
                return ResponseResult.error(401, "用户未登录");
            }
            cartService.updateCartItemQuantity(itemId, quantity, userId);
            return ResponseResult.success(null);
        } catch (Exception e) {
            return ResponseResult.error(500, "更新数量失败: " + e.getMessage());
        }
    }
    
    /**
     * 从购物车移除商品
     */
    @DeleteMapping("/remove/{itemId}")
    public ResponseResult<Void> removeFromCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId) {
        try {
            Long userId = getCurrentUserId(userDetails);
            if (userId == null) {
                return ResponseResult.error(401, "用户未登录");
            }
            cartService.removeFromCart(itemId, userId);
            return ResponseResult.success(null);
        } catch (Exception e) {
            return ResponseResult.error(500, "移除商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量移除购物车商品
     */
    @DeleteMapping("/batch-remove")
    public ResponseResult<Void> batchRemoveFromCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody List<Long> itemIds) {
        try {
            Long userId = getCurrentUserId(userDetails);
            if (userId == null) {
                return ResponseResult.error(401, "用户未登录");
            }
            for (Long itemId : itemIds) {
                cartService.removeFromCart(itemId, userId);
            }
            return ResponseResult.success(null);
        } catch (Exception e) {
            return ResponseResult.error(500, "批量移除失败: " + e.getMessage());
        }
    }
    
    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public ResponseResult<Void> clearCart(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            if (userId == null) {
                return ResponseResult.error(401, "用户未登录");
            }
            cartService.clearCart(userId);
            return ResponseResult.success(null);
        } catch (Exception e) {
            return ResponseResult.error(500, "清空购物车失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取购物车商品数量
     */
    @GetMapping("/count")
    public ResponseResult<Integer> getCartCount(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            if (userId == null) {
                return ResponseResult.success(0);
            }
            Integer count = cartService.getCartItemCount(userId);
            return ResponseResult.success(count);
        } catch (Exception e) {
            return ResponseResult.error(500, "获取购物车数量失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取购物车总价
     */
    @GetMapping("/total")
    public ResponseResult<Double> getCartTotal(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            if (userId == null) {
                return ResponseResult.success(0.0);
            }
            Double total = cartService.getCartTotalPrice(userId);
            return ResponseResult.success(total);
        } catch (Exception e) {
            return ResponseResult.error(500, "获取总价失败: " + e.getMessage());
        }
    }
}
