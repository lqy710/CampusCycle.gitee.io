package com.campuscycle.repository;

import com.campuscycle.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 商品数据访问层接口
 */
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    
    /**
     * 根据分类ID查询商品
     * @param categoryId 分类ID
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId")
    Page<Product> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);
    
    /**
     * 根据分类ID和价格范围查询商品
     * @param categoryId 分类ID
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND p.price BETWEEN :minPrice AND :maxPrice")
    Page<Product> findByCategoryIdAndPriceBetween(@Param("categoryId") Long categoryId, @Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice, Pageable pageable);
    
    /**
     * 根据分类ID和最低价格查询商品
     * @param categoryId 分类ID
     * @param minPrice 最低价格
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND p.price >= :minPrice")
    Page<Product> findByCategoryIdAndPriceGreaterThanEqual(@Param("categoryId") Long categoryId, @Param("minPrice") Double minPrice, Pageable pageable);
    
    /**
     * 根据分类ID和最高价格查询商品
     * @param categoryId 分类ID
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND p.price <= :maxPrice")
    Page<Product> findByCategoryIdAndPriceLessThanEqual(@Param("categoryId") Long categoryId, @Param("maxPrice") Double maxPrice, Pageable pageable);
    
    /**
     * 根据分类ID和状态查询商品
     * @param categoryId 分类ID
     * @param status 状态
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND p.status = :status")
    Page<Product> findByCategoryIdAndStatus(@Param("categoryId") Long categoryId, @Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据分类ID、状态和价格范围查询商品
     * @param categoryId 分类ID
     * @param status 状态
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND p.status = :status AND p.price BETWEEN :minPrice AND :maxPrice")
    Page<Product> findByCategoryIdAndStatusAndPriceBetween(@Param("categoryId") Long categoryId, @Param("status") Integer status, @Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice, Pageable pageable);
    
    /**
     * 根据分类ID、状态和最低价格查询商品
     * @param categoryId 分类ID
     * @param status 状态
     * @param minPrice 最低价格
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND p.status = :status AND p.price >= :minPrice")
    Page<Product> findByCategoryIdAndStatusAndPriceGreaterThanEqual(@Param("categoryId") Long categoryId, @Param("status") Integer status, @Param("minPrice") Double minPrice, Pageable pageable);
    
    /**
     * 根据分类ID、状态和最高价格查询商品
     * @param categoryId 分类ID
     * @param status 状态
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND p.status = :status AND p.price <= :maxPrice")
    Page<Product> findByCategoryIdAndStatusAndPriceLessThanEqual(@Param("categoryId") Long categoryId, @Param("status") Integer status, @Param("maxPrice") Double maxPrice, Pageable pageable);
    
    /**
     * 根据用户ID查询商品
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.user.id = :userId")
    Page<Product> findByUserId(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 根据状态查询商品
     * @param status 状态
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status")
    Page<Product> findByStatus(@Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据状态和价格范围查询商品
     * @param status 状态
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status AND p.price BETWEEN :minPrice AND :maxPrice")
    Page<Product> findByStatusAndPriceBetween(@Param("status") Integer status, @Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice, Pageable pageable);
    
    /**
     * 根据状态和最低价格查询商品
     * @param status 状态
     * @param minPrice 最低价格
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status AND p.price >= :minPrice")
    Page<Product> findByStatusAndPriceGreaterThanEqual(@Param("status") Integer status, @Param("minPrice") Double minPrice, Pageable pageable);
    
    /**
     * 根据状态和最高价格查询商品
     * @param status 状态
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status AND p.price <= :maxPrice")
    Page<Product> findByStatusAndPriceLessThanEqual(@Param("status") Integer status, @Param("maxPrice") Double maxPrice, Pageable pageable);
    
    /**
     * 根据关键词搜索商品
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.name LIKE %:keyword% OR p.description LIKE %:keyword%")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据分类和关键词搜索商品
     * @param categoryId 分类ID
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND (p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
    Page<Product> searchByCategoryAndKeyword(@Param("categoryId") Long categoryId, @Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 查询所有商品
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user")
    Page<Product> findAll(Pageable pageable);
    
    /**
     * 根据ID查询商品
     * @param id 商品ID
     * @return 商品信息
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.id = :id")
    Optional<Product> findById(@Param("id") Long id);
    
    /**
 * 根据状态查询商品（用于管理员功能）
 * @param status 状态
 * @return 商品列表
 */
@Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status")
List<Product> findByStatus(@Param("status") Integer status);

/**
 * 查询每个分类的商品数量
 * @return 分类ID和商品数量的映射
 */
    @Query("SELECT p.category.id, COUNT(p) FROM Product p GROUP BY p.category.id")
    List<Object[]> countProductsByCategory();
    
    /**
     * 根据用户ID查询商品数量
     * @param userId 用户ID
     * @return 商品数量
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
    
    /**
     * 根据状态列表查询商品
     * @param statusList 状态列表
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status IN :statusList")
    Page<Product> findByStatusIn(@Param("statusList") List<Integer> statusList, Pageable pageable);
    
    /**
     * 根据状态列表查询商品
     * @param statusList 状态列表
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status IN :statusList")
    List<Product> findByStatusIn(@Param("statusList") List<Integer> statusList);
}
