package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.CategoryDTO;
import com.campuscycle.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * 获取所有分类
     */
    @GetMapping("/all")
    public ResponseResult<List<CategoryDTO>> getAllCategories() {
        List<CategoryDTO> categories = categoryService.getAllCategories();
        return ResponseResult.success(categories);
    }
    
    /**
     * 获取启用的分类
     */
    @GetMapping
    public ResponseResult<List<CategoryDTO>> getEnabledCategories() {
        List<CategoryDTO> categories = categoryService.getEnabledCategories();
        return ResponseResult.success(categories);
    }
    
    /**
     * 根据父分类获取子分类
     */
    @GetMapping("/parent/{parentId}")
    public ResponseResult<List<CategoryDTO>> getCategoriesByParentId(@PathVariable Long parentId) {
        List<CategoryDTO> categories = categoryService.getCategoriesByParentId(parentId);
        return ResponseResult.success(categories);
    }
    
    /**
     * 根据ID获取分类
     */
    @GetMapping("/{id}")
    public ResponseResult<CategoryDTO> getCategoryById(@PathVariable Long id) {
        CategoryDTO category = categoryService.getCategoryById(id);
        return ResponseResult.success(category);
    }
    
    /**
     * 创建分类
     */
    @PostMapping
    public ResponseResult<CategoryDTO> createCategory(@RequestBody CategoryDTO categoryDTO) {
        CategoryDTO createdCategory = categoryService.createCategory(categoryDTO);
        return ResponseResult.success(createdCategory);
    }
    
    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    public ResponseResult<CategoryDTO> updateCategory(
            @PathVariable Long id,
            @RequestBody CategoryDTO categoryDTO) {
        CategoryDTO updatedCategory = categoryService.updateCategory(id, categoryDTO);
        return ResponseResult.success(updatedCategory);
    }
    
    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseResult.success();
    }
}