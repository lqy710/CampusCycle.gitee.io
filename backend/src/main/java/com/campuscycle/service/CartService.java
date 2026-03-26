package com.campuscycle.service;

import com.campuscycle.dto.CartItemDTO;
import java.util.List;

/**
 * 购物车服务接口
 * 定义购物车相关的业务逻辑
 */
public interface CartService {
    
    /**
     * 添加商品到购物车
     * @param cartItemDTO 购物车项DTO
     * @param userId 用户ID
     */
    void addToCart(CartItemDTO cartItemDTO, Long userId);
    
    /**
     * 从购物车移除商品
     * @param itemId 购物车项ID
     * @param userId 用户ID
     */
    void removeFromCart(Long itemId, Long userId);
    
    /**
     * 从购物车移除指定商品
     * @param productId 商品ID
     * @param userId 用户ID
     */
    void removeProductFromCart(Long productId, Long userId);
    
    /**
     * 更新购物车项数量
     * @param itemId 购物车项ID
     * @param quantity 新数量
     * @param userId 用户ID
     */
    void updateCartItemQuantity(Long itemId, Integer quantity, Long userId);
    
    /**
     * 获取用户的购物车
     * @param userId 用户ID
     * @return 购物车项列表
     */
    List<CartItemDTO> getCart(Long userId);
    
    /**
     * 清空购物车
     * @param userId 用户ID
     */
    void clearCart(Long userId);
    
    /**
     * 获取购物车商品总数
     * @param userId 用户ID
     * @return 商品总数
     */
    Integer getCartItemCount(Long userId);
    
    /**
     * 获取购物车总价
     * @param userId 用户ID
     * @return 购物车总价
     */
    Double getCartTotalPrice(Long userId);
}
