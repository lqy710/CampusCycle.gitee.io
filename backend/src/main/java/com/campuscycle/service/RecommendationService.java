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
}
