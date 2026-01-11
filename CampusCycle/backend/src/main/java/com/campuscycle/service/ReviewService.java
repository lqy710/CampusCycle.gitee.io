package com.campuscycle.service;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.ReviewDTO;
import com.campuscycle.entity.Review;
import com.campuscycle.entity.User;

import java.util.List;

/**
 * 评价服务层接口
 */
public interface ReviewService {
    
    /**
     * 创建评价
     * @param transactionId 交易ID
     * @param reviewer 评价者
     * @param rating 评分
     * @param content 评价内容
     * @return 评价信息
     * @throws BusinessException 业务异常
     */
    ReviewDTO createReview(Long transactionId, User reviewer, Integer rating, String content) throws BusinessException;
    
    /**
     * 获取评价详情
     * @param reviewId 评价ID
     * @return 评价信息
     * @throws BusinessException 业务异常
     */
    ReviewDTO getReviewById(Long reviewId) throws BusinessException;
    
    /**
     * 获取评价者的评价列表
     * @param reviewerId 评价者ID
     * @return 评价列表
     * @throws BusinessException 业务异常
     */
    List<ReviewDTO> getReviewsByReviewer(Long reviewerId) throws BusinessException;
    
    /**
     * 获取被评价者的评价列表
     * @param revieweeId 被评价者ID
     * @return 评价列表
     * @throws BusinessException 业务异常
     */
    List<ReviewDTO> getReviewsByReviewee(Long revieweeId) throws BusinessException;
    
    /**
     * 获取用户的平均评分
     * @param userId 用户ID
     * @return 平均评分
     * @throws BusinessException 业务异常
     */
    Double getAverageRatingByUserId(Long userId) throws BusinessException;
    
    /**
     * 获取用户的评价数量
     * @param userId 用户ID
     * @return 评价数量
     * @throws BusinessException 业务异常
     */
    long getReviewCountByUserId(Long userId) throws BusinessException;
    
    /**
     * 获取商品的评价列表
     * @param productId 商品ID
     * @return 评价列表
     * @throws BusinessException 业务异常
     */
    List<ReviewDTO> getReviewsByProduct(Long productId) throws BusinessException;
    
    /**
     * 将Review实体转换为ReviewDTO
     * @param review Review实体
     * @return ReviewDTO
     */
    ReviewDTO convertToDTO(Review review);
}