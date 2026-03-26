package com.campuscycle.service;

import com.campuscycle.dto.ProductDTO;
import java.util.List;

/**
 * 收藏服务接口
 * 定义收藏相关的业务逻辑
 */
public interface FavoriteService {
    
    /**
     * 添加收藏
     * @param productId 商品ID
     * @param userId 用户ID
     */
    void addFavorite(Long productId, Long userId);
    
    /**
     * 取消收藏
     * @param productId 商品ID
     * @param userId 用户ID
     */
    void removeFavorite(Long productId, Long userId);
    
    /**
     * 检查用户是否已收藏指定商品
     * @param productId 商品ID
     * @param userId 用户ID
     * @return 是否已收藏
     */
    boolean isFavorited(Long productId, Long userId);
    
    /**
     * 获取用户的所有收藏商品
     * @param userId 用户ID
     * @return 收藏的商品列表
     */
    List<ProductDTO> getFavorites(Long userId);
    
    /**
     * 获取用户收藏的商品ID列表
     * @param userId 用户ID
     * @return 商品ID列表
     */
    List<Long> getFavoriteProductIds(Long userId);
}
