package com.campuscycle.service;

import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.User;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 推荐系统服务层接口
 */
public interface RecommendationService {
    
    /**
     * 获取首页推荐商品
     * @param pageable 分页参数
     * @param user 用户（可选，用于个性化推荐）
     * @return 推荐商品分页列表
     */
    PageResult<ProductDTO> getHomeRecommendations(Pageable pageable, User user);
    
    /**
     * 获取相关商品推荐
     * @param productId 商品ID
     * @param limit 数量限制
     * @param user 用户（可选，用于个性化推荐）
     * @return 相关商品列表
     */
    List<ProductDTO> getRelatedRecommendations(Long productId, int limit, User user);
    
    /**
     * 获取猜你喜欢商品
     * @param pageable 分页参数
     * @param user 用户（用于个性化推荐）
     * @return 推荐商品分页列表
     */
    PageResult<ProductDTO> getRecommendedForYou(Pageable pageable, User user);
    
    /**
     * 获取个性化推荐（综合推荐）
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐商品列表
     */
    List<ProductDTO> getPersonalizedRecommendations(Long userId, int limit);
    
    /**
     * 基于浏览历史的推荐
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐商品列表
     */
    List<ProductDTO> getRecommendationsByViewHistory(Long userId, int limit);
    
    /**
     * 基于收藏历史的推荐
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐商品列表
     */
    List<ProductDTO> getRecommendationsByFavoriteHistory(Long userId, int limit);
    
    /**
     * 基于购买历史的推荐
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐商品列表
     */
    List<ProductDTO> getRecommendationsByPurchaseHistory(Long userId, int limit);
    
    /**
     * 获取热门商品推荐
     * @param limit 数量限制
     * @return 热门商品列表
     */
    List<ProductDTO> getHotRecommendations(int limit);
    
    /**
     * 获取新品推荐
     * @param limit 数量限制
     * @return 新品列表
     */
    List<ProductDTO> getNewArrivals(int limit);
    
    /**
     * 获取相似商品推荐
     * @param productId 商品ID
     * @param limit 数量限制
     * @return 相似商品列表
     */
    List<ProductDTO> getSimilarProducts(Long productId, int limit);
    
    /**
     * 获取降价商品推荐
     * @param limit 数量限制
     * @return 降价商品列表
     */
    List<ProductDTO> getPriceDropRecommendations(int limit);
    
    /**
     * 协同过滤推荐（用户协同过滤）
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐商品列表
     */
    List<ProductDTO> getUserCollaborativeFiltering(Long userId, int limit);
}
