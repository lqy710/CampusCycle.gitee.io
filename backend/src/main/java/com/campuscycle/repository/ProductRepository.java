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
     * 根据关键词搜索商品（支持模糊搜索，包括商品名称、描述和分类名称）
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT DISTINCT p FROM Product p JOIN FETCH p.category c JOIN FETCH p.user WHERE p.status = 1 AND (p.name LIKE %:keyword% OR p.description LIKE %:keyword% OR c.name LIKE %:keyword%)")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据分类和关键词搜索商品（支持模糊搜索，包括商品名称、描述和分类名称）
     * @param categoryId 分类ID
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 商品分页列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = 1 AND p.category.id = :categoryId AND (p.name LIKE %:keyword% OR p.description LIKE %:keyword% OR p.category.name LIKE %:keyword%)")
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
     * 根据用户查询商品
     * @param user 用户
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.user = :user")
    List<Product> findByUser(@Param("user") com.campuscycle.entity.User user);
    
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
    
    /**
     * 统计指定日期范围内创建的商品数量
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 商品数量
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.createdAt BETWEEN :startDate AND :endDate")
    int countByCreatedAtBetween(@Param("startDate") java.util.Date startDate, @Param("endDate") java.util.Date endDate);
    
    /**
     * 获取所有商品（用于测试）
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user")
    List<Product> findAll();
    
    /**
     * 根据分类ID查询商品，排除指定ID的商品，按创建时间倒序排序
     * @param categoryId 分类ID
     * @param id 排除的商品ID
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND p.id <> :id ORDER BY p.createdAt DESC")
    List<Product> findByCategoryIdAndIdNotOrderByCreatedAtDesc(@Param("categoryId") Long categoryId, @Param("id") Long id, Pageable pageable);
    
    /**
     * 根据分类ID统计商品数量
     * @param categoryId 分类ID
     * @return 商品数量
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId")
    Long countByCategoryId(@Param("categoryId") Long categoryId);
    
    /**
     * 根据状态和预订过期时间查询商品（用于定时任务释放过期预订）
     * @param status 商品状态
     * @param reservedUntil 预订过期时间
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status AND p.reservedUntil < :reservedUntil")
    List<Product> findByStatusAndReservedUntilBefore(@Param("status") Integer status, @Param("reservedUntil") java.util.Date reservedUntil);
    
    /**
     * 根据预订用户ID查询商品
     * @param reservedBy 预订用户ID
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.reservedBy = :reservedBy")
    List<Product> findByReservedBy(@Param("reservedBy") Long reservedBy);
    
    // ==================== 推荐系统相关查询方法 ====================
    
    /**
     * 根据状态查询商品，按浏览量倒序排序
     * @param status 状态
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status ORDER BY p.viewCount DESC")
    List<Product> findByStatusOrderByViewCountDesc(@Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据状态查询商品，按创建时间倒序排序
     * @param status 状态
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status ORDER BY p.createdAt DESC")
    List<Product> findByStatusOrderByCreatedAtDesc(@Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据分类ID列表和状态查询商品，按浏览量倒序排序
     * @param categoryIds 分类ID列表
     * @param status 状态
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id IN :categoryIds AND p.status = :status ORDER BY p.viewCount DESC")
    List<Product> findByCategoryIdInAndStatusOrderByViewCountDesc(@Param("categoryIds") List<Long> categoryIds, @Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据分类ID和状态查询商品，排除指定ID，按浏览量倒序排序
     * @param categoryId 分类ID
     * @param status 状态
     * @param excludeId 排除的商品ID
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id = :categoryId AND p.status = :status AND p.id <> :excludeId ORDER BY p.viewCount DESC")
    List<Product> findByCategoryIdAndStatusAndIdNotOrderByViewCountDesc(@Param("categoryId") Long categoryId, @Param("status") Integer status, @Param("excludeId") Long excludeId, Pageable pageable);
    
    /**
     * 根据状态和价格范围查询商品，排除指定ID
     * @param status 状态
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param excludeId 排除的商品ID
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status AND p.price BETWEEN :minPrice AND :maxPrice AND p.id <> :excludeId ORDER BY p.viewCount DESC")
    List<Product> findByStatusAndPriceBetweenAndIdNot(@Param("status") Integer status, @Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice, @Param("excludeId") Long excludeId, Pageable pageable);
    
    /**
     * 查询降价商品（原价大于现价）
     * @param status 状态
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.status = :status AND p.originalPrice IS NOT NULL AND p.originalPrice > p.price ORDER BY (p.originalPrice - p.price) DESC")
    List<Product> findPriceDropProducts(@Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据ID列表和状态查询商品
     * @param ids ID列表
     * @param status 状态
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.id IN :ids AND p.status = :status")
    List<Product> findByIdInAndStatus(@Param("ids") List<Long> ids, @Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据分类ID列表和状态查询商品，排除指定ID列表，按创建时间倒序排序
     * @param categoryIds 分类ID列表
     * @param status 状态
     * @param excludeIds 排除的商品ID列表
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category JOIN FETCH p.user WHERE p.category.id IN :categoryIds AND p.status = :status AND p.id NOT IN :excludeIds ORDER BY p.createdAt DESC")
    List<Product> findByCategoryIdInAndStatusAndIdNotInOrderByCreatedAtDesc(@Param("categoryIds") List<Long> categoryIds, @Param("status") Integer status, @Param("excludeIds") List<Long> excludeIds, Pageable pageable);
}
