package com.campuscycle.repository;

import com.campuscycle.entity.Review;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 评价Repository
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    /**
     * 根据交易获取评价
     * @param transaction 交易
     * @return 评价
     */
    Review findByTransaction(Transaction transaction);
    
    /**
     * 根据评价者获取评价列表
     * @param reviewer 评价者
     * @return 评价列表
     */
    List<Review> findByReviewerOrderByCreatedAtDesc(User reviewer);
    
    /**
     * 根据被评价者获取评价列表
     * @param reviewee 被评价者
     * @return 评价列表
     */
    List<Review> findByRevieweeOrderByCreatedAtDesc(User reviewee);
    
    /**
     * 根据交易ID获取评价
     * @param transactionId 交易ID
     * @return 评价
     */
    Review findByTransactionId(Long transactionId);
    
    /**
     * 获取用户的平均评分
     * @param reviewee 被评价者
     * @return 平均评分
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.reviewee = :reviewee")
    Double findAverageRatingByReviewee(User reviewee);
    
    /**
     * 获取用户的评价数量
     * @param reviewee 被评价者
     * @return 评价数量
     */
    long countByReviewee(User reviewee);
    
    /**
     * 根据商品ID获取评价列表
     * @param productId 商品ID
     * @return 评价列表
     */
    @Query("SELECT r FROM Review r JOIN FETCH r.transaction t JOIN FETCH t.product p JOIN FETCH r.reviewer JOIN FETCH r.reviewee WHERE t.product.id = :productId ORDER BY r.createdAt DESC")
    List<Review> findByTransactionProductIdOrderByCreatedAtDesc(@Param("productId") Long productId);
    
    /**
     * 获取所有评价列表，按创建时间倒序
     * @return 评价列表
     */
    List<Review> findAllByOrderByCreatedAtDesc();
}