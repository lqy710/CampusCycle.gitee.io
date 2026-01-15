package com.campuscycle.service.impl;

import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.dto.SearchHistoryDTO;
import com.campuscycle.entity.SearchHistory;
import com.campuscycle.entity.User;
import com.campuscycle.repository.SearchHistoryRepository;
import com.campuscycle.service.AiCustomerService;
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
    
    @Autowired
    private AiCustomerService aiCustomerService;
    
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
        
        // 如果热门搜索关键词不足，使用AI生成补充关键词
        if (result.size() < Math.min(5, limit)) {
            // 首先使用默认关键词补充
            List<String> defaultKeywords = Arrays.asList("手机", "电脑", "自行车", "图书", "耳机", "运动鞋", "充电器", "书包", "键盘", "鼠标");
            for (int i = 0; i < Math.min(limit, defaultKeywords.size()); i++) {
                boolean exists = false;
                for (Map<String, Object> existing : result) {
                    if (existing.get("keyword").equals(defaultKeywords.get(i))) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("keyword", defaultKeywords.get(i));
                    map.put("count", 0);
                    result.add(map);
                }
            }
            
            // 如果仍然不足，尝试使用AI生成
            if (result.size() < limit) {
                try {
                    // 调用AI生成热门搜索关键词
                    String aiKeywords = generateHotKeywordsWithAI(limit - result.size());
                    if (aiKeywords != null && !aiKeywords.isEmpty()) {
                        // 解析AI返回的关键词列表
                        List<String> generatedKeywords = parseAIKeywords(aiKeywords);
                        for (String keyword : generatedKeywords) {
                            boolean exists = false;
                            for (Map<String, Object> existing : result) {
                                if (existing.get("keyword").equals(keyword)) {
                                    exists = true;
                                    break;
                                }
                            }
                            if (!exists) {
                                Map<String, Object> map = new HashMap<>();
                                map.put("keyword", keyword);
                                map.put("count", 0);
                                result.add(map);
                                if (result.size() >= limit) {
                                    break;
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    // AI调用失败，忽略并继续使用现有结果
                    e.printStackTrace();
                }
            }
        }
        
        return result;
    }
    
    /**
     * 使用AI生成热门搜索关键词
     * @param count 需要生成的关键词数量
     * @return AI生成的关键词列表字符串
     */
    private String generateHotKeywordsWithAI(int count) {
        try {
            // 构建AI提示词
            String prompt = String.format("请你作为校园二手交易平台的运营专家，根据当前校园二手市场的行情，生成%d个最热门的搜索关键词。这些关键词应该是学生们最常搜索的二手商品，比如电子产品、图书、生活用品等。请直接返回关键词列表，用逗号分隔，不要添加任何额外的解释或说明。", count);
            
            // 调用AI服务生成关键词
            return aiCustomerService.chat(prompt, null);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 解析AI返回的关键词列表
     * @param aiResponse AI返回的响应字符串
     * @return 关键词列表
     */
    private List<String> parseAIKeywords(String aiResponse) {
        List<String> keywords = new ArrayList<>();
        
        // 去除多余的空格和换行符
        String cleanedResponse = aiResponse.replaceAll("\s+", "");
        
        // 按逗号分割
        String[] parts = cleanedResponse.split(",");
        for (String part : parts) {
            if (!part.isEmpty()) {
                keywords.add(part);
            }
        }
        
        return keywords;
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