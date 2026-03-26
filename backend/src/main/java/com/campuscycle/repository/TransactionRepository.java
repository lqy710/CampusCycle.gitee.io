package com.campuscycle.repository;

import com.campuscycle.entity.Product;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 交易记录Repository
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    /**
     * 根据商品获取交易记录
     * @param product 商品
     * @return 交易记录列表
     */
    List<Transaction> findByProduct(Product product);
    
    /**
     * 根据买家获取交易记录
     * @param buyer 买家
     * @return 交易记录列表
     */
    List<Transaction> findByBuyerOrderByCreatedAtDesc(User buyer);
    
    /**
     * 根据卖家获取交易记录
     * @param seller 卖家
     * @return 交易记录列表
     */
    List<Transaction> findBySellerOrderByCreatedAtDesc(User seller);
    
    /**
     * 根据买家和状态获取交易记录
     * @param buyer 买家
     * @param status 状态
     * @return 交易记录列表
     */
    List<Transaction> findByBuyerAndStatusOrderByCreatedAtDesc(User buyer, Integer status);
    
    /**
     * 根据卖家和状态获取交易记录
     * @param seller 卖家
     * @param status 状态
     * @return 交易记录列表
     */
    List<Transaction> findBySellerAndStatusOrderByCreatedAtDesc(User seller, Integer status);
    
    /**
     * 根据商品和买家获取交易记录
     * @param product 商品
     * @param buyer 买家
     * @return 交易记录
     */
    Transaction findByProductAndBuyer(Product product, User buyer);
    
    /**
     * 根据买家ID获取交易记录（预加载商品）
     * @param buyerId 买家ID
     * @return 交易记录列表
     */
    @Query("SELECT t FROM Transaction t JOIN FETCH t.product WHERE t.buyer.id = :buyerId ORDER BY t.createdAt DESC")
    List<Transaction> findByBuyerIdWithProduct(@Param("buyerId") Long buyerId);
    
    /**
     * 根据卖家ID获取交易记录（预加载商品）
     * @param sellerId 卖家ID
     * @return 交易记录列表
     */
    @Query("SELECT t FROM Transaction t JOIN FETCH t.product WHERE t.seller.id = :sellerId ORDER BY t.createdAt DESC")
    List<Transaction> findBySellerIdWithProduct(@Param("sellerId") Long sellerId);
    
    /**
     * 根据商品类别获取平均成交价格
     * @param categoryId 商品类别ID
     * @return 平均成交价格
     */
    @Query("SELECT AVG(t.price) FROM Transaction t WHERE t.product.category.id = :categoryId AND t.status = 2")
    BigDecimal findAveragePriceByCategory(@Param("categoryId") Long categoryId);
    
    /**
     * 统计指定日期范围内完成的交易数量
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 交易数量
     */
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.transactionTime BETWEEN :startDate AND :endDate AND t.status = 2")
    int countByTransactionTimeBetween(@Param("startDate") java.util.Date startDate, @Param("endDate") java.util.Date endDate);
}