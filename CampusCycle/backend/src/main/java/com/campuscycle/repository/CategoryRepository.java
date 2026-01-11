package com.campuscycle.repository;

import com.campuscycle.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 商品分类数据访问层接口
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * 根据父分类ID查询子分类
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<Category> findByParentId(Long parentId);
    
    /**
     * 根据分类名称查询分类
     * @param name 分类名称
     * @return 分类信息
     */
    Category findByName(String name);
    
    /**
     * 根据状态查询分类
     * @param status 状态
     * @return 分类列表
     */
    List<Category> findByStatus(Integer status);
}