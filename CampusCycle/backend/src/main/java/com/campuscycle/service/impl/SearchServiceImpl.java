package com.campuscycle.service.impl;

import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.dto.SearchHistoryDTO;
import com.campuscycle.entity.SearchHistory;
import com.campuscycle.entity.User;
import com.campuscycle.repository.SearchHistoryRepository;
import com.campuscycle.service.ProductService;
import com.campuscycle.service.SearchService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 搜索服务层实现类
 */
@Service
public class SearchServiceImpl implements SearchService {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private SearchHistoryRepository searchHistoryRepository;
    
    /**
     * 搜索商品
     */
    @Override
    public PageResult<ProductDTO> searchProducts(String keyword, Pageable pageable, User user) {
        // 记录搜索历史
        if (user != null) {
            // 检查用户是否已经搜索过该关键词
            SearchHistory existingHistory = searchHistoryRepository.findByUserAndKeyword(user, keyword);
            if (existingHistory != null) {
                // 如果已经存在，更新搜索时间
                existingHistory.setSearchTime(new Date());
                existingHistory.setUpdatedAt(new Date());
                searchHistoryRepository.save(existingHistory);
            } else {
                // 如果不存在，创建新的搜索历史
                SearchHistory searchHistory = new SearchHistory();
                searchHistory.setUser(user);
                searchHistory.setKeyword(keyword);
                searchHistory.setSearchTime(new Date());
                searchHistory.setCreatedAt(new Date());
                searchHistory.setUpdatedAt(new Date());
                searchHistoryRepository.save(searchHistory);
            }
        }
        
        // 搜索商品
        return productService.searchProducts(keyword, pageable);
    }
    
    /**
     * 根据分类搜索商品
     */
    @Override
    public PageResult<ProductDTO> searchProductsByCategory(Long categoryId, String keyword, Pageable pageable, User user) {
        // 记录搜索历史
        if (user != null && keyword != null && !keyword.isEmpty()) {
            // 检查用户是否已经搜索过该关键词
            SearchHistory existingHistory = searchHistoryRepository.findByUserAndKeyword(user, keyword);
            if (existingHistory != null) {
                // 如果已经存在，更新搜索时间
                existingHistory.setSearchTime(new Date());
                existingHistory.setUpdatedAt(new Date());
                searchHistoryRepository.save(existingHistory);
            } else {
                // 如果不存在，创建新的搜索历史
                SearchHistory searchHistory = new SearchHistory();
                searchHistory.setUser(user);
                searchHistory.setKeyword(keyword);
                searchHistory.setSearchTime(new Date());
                searchHistory.setCreatedAt(new Date());
                searchHistory.setUpdatedAt(new Date());
                searchHistoryRepository.save(searchHistory);
            }
        }
        
        // 搜索商品
        return productService.searchProductsByCategory(categoryId, keyword, pageable);
    }
    
    /**
     * 获取用户的搜索历史
     */
    @Override
    public List<SearchHistoryDTO> getUserSearchHistory(User user) {
        List<SearchHistory> searchHistories = searchHistoryRepository.findByUserOrderBySearchTimeDesc(user);
        List<SearchHistoryDTO> searchHistoryDTOs = new ArrayList<>();
        
        for (SearchHistory searchHistory : searchHistories) {
            searchHistoryDTOs.add(convertToDTO(searchHistory));
        }
        
        return searchHistoryDTOs;
    }
    
    /**
     * 删除用户的搜索历史
     */
    @Override
    public void deleteUserSearchHistory(User user) {
        searchHistoryRepository.deleteByUser(user);
    }
    
    /**
     * 删除单个搜索历史记录
     */
    @Override
    public void deleteUserSearchHistoryById(Long id, User user) {
        // 先检查该搜索历史是否属于该用户
        SearchHistory searchHistory = searchHistoryRepository.findById(id).orElse(null);
        if (searchHistory != null && searchHistory.getUser().equals(user)) {
            searchHistoryRepository.delete(searchHistory);
        }
    }
    
    /**
     * 获取热门搜索关键词
     */
    @Override
    public List<Map<String, Object>> getHotKeywords(int limit) {
        List<Object[]> hotKeywords = searchHistoryRepository.findHotKeywords(limit);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Object[] keyword : hotKeywords) {
            Map<String, Object> map = new HashMap<>();
            map.put("keyword", keyword[0]);
            map.put("count", keyword[1]);
            result.add(map);
        }
        
        // 如果没有热门搜索关键词，添加默认关键词
        if (result.isEmpty()) {
            List<String> defaultKeywords = Arrays.asList("手机", "电脑", "自行车", "图书", "耳机", "运动鞋", "充电器", "书包", "键盘", "鼠标");
            for (int i = 0; i < Math.min(limit, defaultKeywords.size()); i++) {
                Map<String, Object> map = new HashMap<>();
                map.put("keyword", defaultKeywords.get(i));
                map.put("count", 0);
                result.add(map);
            }
        }
        
        return result;
    }
    
    /**
     * 将SearchHistory实体转换为SearchHistoryDTO
     */
    @Override
    public SearchHistoryDTO convertToDTO(SearchHistory searchHistory) {
        SearchHistoryDTO searchHistoryDTO = new SearchHistoryDTO();
        BeanUtils.copyProperties(searchHistory, searchHistoryDTO);
        
        if (searchHistory.getUser() != null) {
            searchHistoryDTO.setUserId(searchHistory.getUser().getId());
        }
        
        return searchHistoryDTO;
    }
}