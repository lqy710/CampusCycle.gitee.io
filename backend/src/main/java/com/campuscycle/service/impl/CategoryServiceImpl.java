package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.CategoryDTO;
import com.campuscycle.entity.Category;
import com.campuscycle.repository.CategoryRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品分类服务层实现类
 */
@Service
public class CategoryServiceImpl implements CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    /**
     * 获取所有分类
     */
    @Override
    public List<CategoryDTO> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        
        // 获取每个分类的商品数量统计
        List<Object[]> productCountStats = productRepository.countProductsByCategory();
        Map<Long, Long> categoryProductCountMap = new HashMap<>();
        
        // 将统计结果转换为Map，方便查找
        for (Object[] stat : productCountStats) {
            Long categoryId = (Long) stat[0];
            Long productCount = (Long) stat[1];
            categoryProductCountMap.put(categoryId, productCount);
        }
        
        // 转换分类并设置商品数量
        return categories.stream().map(category -> {
            CategoryDTO dto = convertToDTO(category);
            // 设置商品数量，如果没有则为0
            dto.setProductCount(categoryProductCountMap.getOrDefault(category.getId(), 0L).intValue());
            return dto;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取启用的分类
     */
    @Override
    public List<CategoryDTO> getEnabledCategories() {
        List<Category> categories = categoryRepository.findByStatus(1);
        return categories.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * 根据父分类ID获取子分类
     */
    @Override
    public List<CategoryDTO> getCategoriesByParentId(Long parentId) {
        List<Category> categories = categoryRepository.findByParentId(parentId);
        return categories.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * 根据ID获取分类
     */
    @Override
    public CategoryDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在"));
        return convertToDTO(category);
    }
    
    /**
     * 创建分类
     */
    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        // 检查分类名称是否已存在
        Category existingCategory = categoryRepository.findByName(categoryDTO.getName());
        if (existingCategory != null) {
            throw new BusinessException("分类名称已存在");
        }
        
        // 创建分类
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setCreatedAt(new Date());
        category.setUpdatedAt(new Date());
        
        // 保存分类
        Category savedCategory = categoryRepository.save(category);
        
        return convertToDTO(savedCategory);
    }
    
    /**
     * 更新分类
     */
    @Override
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        // 获取分类
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在"));
        
        // 检查分类名称是否已存在（排除当前分类）
        Category existingCategory = categoryRepository.findByName(categoryDTO.getName());
        if (existingCategory != null && !existingCategory.getId().equals(id)) {
            throw new BusinessException("分类名称已存在");
        }
        
        // 更新分类
        BeanUtils.copyProperties(categoryDTO, category, "id", "createdAt");
        category.setUpdatedAt(new Date());
        
        // 保存分类
        Category updatedCategory = categoryRepository.save(category);
        
        return convertToDTO(updatedCategory);
    }
    
    /**
     * 删除分类
     */
    @Override
    public void deleteCategory(Long id) {
        // 检查分类是否存在
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在"));
        
        // 检查是否有子分类
        List<Category> subCategories = categoryRepository.findByParentId(id);
        if (!subCategories.isEmpty()) {
            throw new BusinessException("该分类下有子分类，无法删除");
        }
        
        // 删除分类
        categoryRepository.delete(category);
    }
    
    /**
     * 将Category实体转换为CategoryDTO
     */
    @Override
    public CategoryDTO convertToDTO(Category category) {
        CategoryDTO categoryDTO = new CategoryDTO();
        BeanUtils.copyProperties(category, categoryDTO);
        return categoryDTO;
    }
    
    /**
     * 批量删除分类
     */
    @Override
    public void batchDeleteCategories(List<Long> ids) {
        for (Long id : ids) {
            try {
                deleteCategory(id);
            } catch (BusinessException e) {
                // 记录错误但继续处理其他分类
                System.err.println("删除分类 " + id + " 失败: " + e.getMessage());
            }
        }
    }
    
    /**
     * 批量更新分类状态
     */
    @Override
    public void batchUpdateCategoryStatus(List<Long> ids, Integer status) {
        for (Long id : ids) {
            Category category = categoryRepository.findById(id).orElse(null);
            if (category != null) {
                category.setStatus(status);
                category.setUpdatedAt(new Date());
                categoryRepository.save(category);
            }
        }
    }
    
    /**
     * 获取分类统计数据
     */
    @Override
    public Map<String, Object> getCategoryStats() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Category> allCategories = categoryRepository.findAll();
        int total = allCategories.size();
        int level1 = 0;
        int level2 = 0;
        int empty = 0;
        
        for (Category category : allCategories) {
            // 统计一级分类
            if (category.getParentId() == null || category.getParentId() == 0) {
                level1++;
            } else {
                level2++;
            }
            
            // 统计空分类（没有商品的分类）
            Long productCount = productRepository.countByCategoryId(category.getId());
            if (productCount == null || productCount == 0) {
                empty++;
            }
        }
        
        stats.put("total", total);
        stats.put("level1", level1);
        stats.put("level2", level2);
        stats.put("empty", empty);
        
        return stats;
    }
}