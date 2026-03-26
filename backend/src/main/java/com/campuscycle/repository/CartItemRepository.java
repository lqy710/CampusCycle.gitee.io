package com.campuscycle.repository;

import com.campuscycle.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * 购物车项仓库接口
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    /**
     * 根据用户ID和商品ID查找购物车项
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 购物车项（如果存在）
     */
    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);
    
    /**
     * 获取用户的所有购物车项
     * @param userId 用户ID
     * @return 购物车项列表
     */
    List<CartItem> findByUserId(Long userId);
    
    /**
     * 删除用户的指定购物车项
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM CartItem c WHERE c.userId = :userId AND c.productId = :productId")
    int deleteByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
    
    /**
     * 清空用户的购物车
     * @param userId 用户ID
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM CartItem c WHERE c.userId = :userId")
    int deleteByUserId(@Param("userId") Long userId);
}
