package com.campuscycle.service;

import com.campuscycle.dto.CategoryDTO;
import com.campuscycle.entity.Category;

import java.util.List;

/**
 * 商品分类服务层接口
 */
public interface CategoryService {
    
    /**
     * 获取所有分类
     * @return 分类列表
     */
    List<CategoryDTO> getAllCategories();
    
    /**
     * 获取启用的分类
     * @return 分类列表
     */
    List<CategoryDTO> getEnabledCategories();
    
    /**
     * 根据父分类ID获取子分类
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<CategoryDTO> getCategoriesByParentId(Long parentId);
    
    /**
     * 根据ID获取分类
     * @param id 分类ID
     * @return 分类信息
     */
    CategoryDTO getCategoryById(Long id);
    
    /**
     * 创建分类
     * @param categoryDTO 分类信息
     * @return 创建后的分类
     */
    CategoryDTO createCategory(CategoryDTO categoryDTO);
    
    /**
     * 更新分类
     * @param id 分类ID
     * @param categoryDTO 分类信息
     * @return 更新后的分类
     */
    CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO);
    
    /**
     * 删除分类
     * @param id 分类ID
     */
    void deleteCategory(Long id);
    
    /**
     * 将Category实体转换为CategoryDTO
     * @param category Category实体
     * @return CategoryDTO
     */
    CategoryDTO convertToDTO(Category category);
}