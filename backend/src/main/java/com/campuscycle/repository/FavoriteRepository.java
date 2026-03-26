package com.campuscycle.repository;

import com.campuscycle.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * 收藏仓库接口
 */
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    
    /**
     * 检查用户是否已收藏指定商品
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 收藏记录（如果存在）
     */
    Optional<Favorite> findByUserIdAndProductId(Long userId, Long productId);
    
    /**
     * 获取用户的所有收藏
     * @param userId 用户ID
     * @return 收藏列表
     */
    List<Favorite> findByUserId(Long userId);
    
    /**
     * 获取用户的所有收藏
     * @param user 用户
     * @return 收藏列表
     */
    List<Favorite> findByUser(com.campuscycle.entity.User user);
    
    /**
     * 获取商品的所有收藏
     * @param product 商品
     * @return 收藏列表
     */
    List<Favorite> findByProduct(com.campuscycle.entity.Product product);
    
    /**
     * 删除用户对指定商品的收藏
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM Favorite f WHERE f.userId = :userId AND f.productId = :productId")
    int deleteByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
    
    /**
     * 获取用户收藏的商品ID列表
     * @param userId 用户ID
     * @return 商品ID列表
     */
    @Query("SELECT f.productId FROM Favorite f WHERE f.userId = :userId")
    List<Long> findProductIdsByUserId(@Param("userId") Long userId);
}
