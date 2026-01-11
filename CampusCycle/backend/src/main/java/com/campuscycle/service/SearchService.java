package com.campuscycle.service;

import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.dto.SearchHistoryDTO;
import com.campuscycle.entity.User;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * 搜索服务层接口
 */
public interface SearchService {
    
    /**
     * 搜索商品
     * @param keyword 关键词
     * @param pageable 分页参数
     * @param user 用户（可选，用于记录搜索历史）
     * @return 商品分页列表
     */
    PageResult<ProductDTO> searchProducts(String keyword, Pageable pageable, User user);
    
    /**
     * 根据分类搜索商品
     * @param categoryId 分类ID
     * @param keyword 关键词
     * @param pageable 分页参数
     * @param user 用户（可选，用于记录搜索历史）
     * @return 商品分页列表
     */
    PageResult<ProductDTO> searchProductsByCategory(Long categoryId, String keyword, Pageable pageable, User user);
    
    /**
     * 获取用户的搜索历史
     * @param user 用户
     * @return 搜索历史列表
     */
    List<SearchHistoryDTO> getUserSearchHistory(User user);
    
    /**
     * 删除用户的搜索历史
     * @param user 用户
     */
    void deleteUserSearchHistory(User user);
    
    /**
     * 删除单个搜索历史记录
     * @param id 搜索历史记录ID
     * @param user 用户
     */
    void deleteUserSearchHistoryById(Long id, User user);
    
    /**
     * 获取热门搜索关键词
     * @param limit 数量限制
     * @return 热门关键词列表（关键词 -> 搜索次数）
     */
    List<Map<String, Object>> getHotKeywords(int limit);
    
    /**
     * 将SearchHistory实体转换为SearchHistoryDTO
     * @param searchHistory SearchHistory实体
     * @return SearchHistoryDTO
     */
    SearchHistoryDTO convertToDTO(com.campuscycle.entity.SearchHistory searchHistory);
}