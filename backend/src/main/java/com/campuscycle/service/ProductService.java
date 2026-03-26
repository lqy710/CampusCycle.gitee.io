package com.campuscycle.service;

import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 商品服务层接口
 */
public interface ProductService {
    
    /**
     * 获取所有商品（分页）
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    PageResult<ProductDTO> getAllProducts(Pageable pageable);
    
    /**
     * 根据状态获取商品（分页）
     * @param pageable 分页参数
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param statusList 状态列表
     * @return 商品分页列表
     */
    PageResult<ProductDTO> getProductsByStatus(Pageable pageable, Double minPrice, Double maxPrice, List<Integer> statusList);
    
    /**
     * 根据分类获取商品（分页）
     * @param categoryId 分类ID
     * @param pageable 分页参数
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param statusList 状态列表
     * @return 商品分页列表
     */
    PageResult<ProductDTO> getProductsByCategoryId(Long categoryId, Pageable pageable, Double minPrice, Double maxPrice, List<Integer> statusList);
    
    /**
     * 根据用户获取商品（分页）
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    PageResult<ProductDTO> getProductsByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据ID获取商品
     * @param id 商品ID
     * @return 商品信息
     */
    ProductDTO getProductById(Long id);
    
    /**
     * 创建商品
     * @param productDTO 商品信息
     * @return 创建的商品信息
     */
    ProductDTO createProduct(ProductDTO productDTO);
    
    /**
     * 更新商品
     * @param id 商品ID
     * @param productDTO 商品信息
     * @param imageFile 图片文件
     * @param deleteImage 是否删除图片
     * @param userId 用户ID
     * @return 更新后的商品信息
     */
    ProductDTO updateProduct(Long id, ProductDTO productDTO, MultipartFile imageFile, Boolean deleteImage, Long userId);
    
    /**
     * 删除商品
     * @param id 商品ID
     * @param userId 用户ID
     */
    void deleteProduct(Long id, Long userId);
    
    /**
     * 更新商品状态
     * @param id 商品ID
     * @param status 状态
     */
    void updateProductStatus(Long id, Integer status);
    
    /**
     * 搜索商品（分页）
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    PageResult<ProductDTO> searchProducts(String keyword, Pageable pageable);
    
    /**
     * 根据分类和关键词搜索商品（分页）
     * @param categoryId 分类ID
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    PageResult<ProductDTO> searchProductsByCategory(Long categoryId, String keyword, Pageable pageable);
    
    /**
     * 多维度商品筛选（分页）
     * @param categoryId 分类ID
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param campusId 校区ID
     * @param transactionMethod 交易方式
     * @param newDegree 商品成色
     * @param brand 品牌
     * @param sellerType 卖家类型
     * @param statusList 状态列表
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    PageResult<ProductDTO> filterProducts(
            Long categoryId,
            Double minPrice,
            Double maxPrice,
            Long campusId,
            String transactionMethod,
            String newDegree,
            String brand,
            String sellerType,
            List<Integer> statusList,
            Pageable pageable);
    
    /**
     * 获取待审核的商品（管理员功能）
     * @return 商品列表
     */
    List<ProductDTO> getPendingProducts();
    
    /**
     * 审核通过商品（管理员功能）
     * @param productId 商品ID
     */
    void approveProduct(Long productId);
    
    /**
     * 拒绝商品（管理员功能）
     * @param productId 商品ID
     */
    void rejectProduct(Long productId);
    
    /**
     * 获取已通过的商品（管理员功能）
     * @return 商品列表
     */
    List<ProductDTO> getApprovedProducts();
    
    /**
     * 获取已拒绝的商品（管理员功能）
     * @return 商品列表
     */
    List<ProductDTO> getRejectedProducts();
    
    /**
     * 获取所有商品（管理员功能）
     * @return 商品列表
     */
    List<ProductDTO> getAllProducts();
    
    /**
     * 将Product实体转换为ProductDTO
     * @param product 商品实体
     * @return 商品DTO
     */
    ProductDTO convertToDTO(Product product);
    
    /**
     * 获取商品统计数据（管理员功能）
     * @return 商品统计数据
     */
    Map<String, Object> getProductStats();
    
    /**
     * 获取最近发布的商品（管理员功能）
     * @param limit 数量限制
     * @return 商品列表
     */
    List<Product> getRecentProducts(int limit);
    
    /**
     * 根据用户ID获取商品列表
     * @param userId 用户ID
     * @return 商品列表
     */
    List<Product> getProductsByUserId(Long userId);
    
    /**
     * 获取商品历史数据（管理员功能）
     * @param days 天数
     * @return 商品历史数据
     */
    Map<String, Object> getProductHistory(int days);
    
    /**
     * 批量审核通过商品
     * @param productIds 商品ID列表
     */
    void batchApproveProducts(List<Long> productIds);
    
    /**
     * 批量拒绝商品
     * @param productIds 商品ID列表
     */
    void batchRejectProducts(List<Long> productIds);
    
    /**
     * 批量删除商品
     * @param productIds 商品ID列表
     */
    void batchDeleteProducts(List<Long> productIds);
    
    /**
     * 批量更新商品状态
     * @param productIds 商品ID列表
     * @param status 状态
     */
    void batchUpdateProductStatus(List<Long> productIds, int status);
    
    /**
     * 设置商品推荐状态
     * @param productId 商品ID
     * @param isFeatured 是否推荐
     */
    void setProductFeatured(Long productId, Integer isFeatured);
    
    /**
     * 批量设置商品推荐状态
     * @param productIds 商品ID列表
     * @param isFeatured 是否推荐
     */
    void batchSetProductFeatured(List<Long> productIds, Integer isFeatured);
    
    /**
     * 增加商品浏览量
     * @param productId 商品ID
     */
    void incrementViewCount(Long productId);
    
}