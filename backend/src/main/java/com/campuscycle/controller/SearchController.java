package com.campuscycle.controller;

import com.campuscycle.common.PageResult;
import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.dto.SearchHistoryDTO;
import com.campuscycle.entity.User;
import com.campuscycle.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 搜索控制器
 */
@RestController
@RequestMapping("/api/search")
public class SearchController {
    
    @Autowired
    private SearchService searchService;
    
    /**
     * 搜索商品
     */
    @GetMapping
    public ResponseResult<PageResult<ProductDTO>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PageResult<ProductDTO> products = searchService.searchProducts(keyword, pageable, user);
        return ResponseResult.success(products);
    }
    
    /**
     * 根据分类搜索商品
     */
    @GetMapping("/category/{categoryId}")
    public ResponseResult<PageResult<ProductDTO>> searchProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PageResult<ProductDTO> products = searchService.searchProductsByCategory(categoryId, keyword, pageable, user);
        return ResponseResult.success(products);
    }
    
    /**
     * 获取用户的搜索历史
     */
    @GetMapping("/history")
    public ResponseResult<List<SearchHistoryDTO>> getUserSearchHistory(@AuthenticationPrincipal User user) {
        List<SearchHistoryDTO> searchHistories = searchService.getUserSearchHistory(user);
        return ResponseResult.success(searchHistories);
    }
    
    /**
     * 删除用户的搜索历史
     */
    @DeleteMapping("/history")
    public ResponseResult<Void> deleteUserSearchHistory(@AuthenticationPrincipal User user) {
        searchService.deleteUserSearchHistory(user);
        return ResponseResult.success();
    }
    
    /**
     * 删除用户的单个搜索历史
     */
    @DeleteMapping("/history/{id}")
    public ResponseResult<Void> deleteUserSearchHistoryById(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        searchService.deleteUserSearchHistoryById(id, user);
        return ResponseResult.success();
    }
    
    /**
     * 获取热门搜索关键词
     */
    @GetMapping("/hot")
    public ResponseResult<List<Map<String, Object>>> getHotKeywords(
            @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> hotKeywords = searchService.getHotKeywords(limit);
        return ResponseResult.success(hotKeywords);
    }
    
    /**
     * 获取搜索建议
     */
    @GetMapping("/suggestions")
    public ResponseResult<List<Map<String, Object>>> getSearchSuggestions(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "5") int limit) {
        List<Map<String, Object>> suggestions = searchService.getSearchSuggestions(keyword, limit);
        return ResponseResult.success(suggestions);
    }
}