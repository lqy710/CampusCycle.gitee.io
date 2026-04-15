package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.ReviewDTO;
import com.campuscycle.entity.Review;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;
import com.campuscycle.repository.ReviewRepository;
import com.campuscycle.repository.TransactionRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.CreditService;
import com.campuscycle.service.MessageService;
import com.campuscycle.service.ReviewService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 评价服务层实现类
 */
@Service
public class ReviewServiceImpl implements ReviewService {
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CreditService creditService;
    
    @Autowired
    private MessageService messageService;
    
    /**
     * 创建评价
     */
    @Override
    @Transactional
    public ReviewDTO createReview(Long transactionId, User reviewer, Integer rating, String content, String images) throws BusinessException {
        // 验证评分范围
        if (rating < 1 || rating > 5) {
            throw new BusinessException("评分必须在1-5星之间");
        }
        
        // 验证评价内容
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException("评价内容不能为空");
        }
        
        // 获取交易信息
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException("交易不存在"));
        
        // 验证交易是否已完成
        if (!transaction.getStatus().equals(2)) {
            throw new BusinessException("只有已完成的交易才能评价");
        }
        
        // 验证是否已经评价过
        Review existingReview = reviewRepository.findByTransactionId(transactionId);
        if (existingReview != null) {
            throw new BusinessException("该交易已经评价过");
        }
        
        // 确定被评价者
        User reviewee;
        if (reviewer.getId().equals(transaction.getBuyer().getId())) {
            // 买家评价卖家
            reviewee = transaction.getSeller();
        } else if (reviewer.getId().equals(transaction.getSeller().getId())) {
            // 卖家评价买家
            reviewee = transaction.getBuyer();
        } else {
            throw new BusinessException("无权评价该交易");
        }
        
        // 创建评价
        Review review = new Review();
        review.setTransaction(transaction);
        review.setReviewer(reviewer);
        review.setReviewee(reviewee);
        review.setRating(rating);
        review.setContent(content);
        review.setImages(images);
        
        // 保存评价
        review = reviewRepository.save(review);
        
        // 更新被评价者的信用
        creditService.updateCreditByReview(review);
        
        // 发送消息通知
        String messageContent = "您收到了一条新的评价！\n" +
                               "商品：" + transaction.getProduct().getName() + "\n" +
                               "评分：" + rating + "星\n" +
                               "评价内容：" + content;
        messageService.sendMessage(reviewer, reviewee.getId(), messageContent, transactionId);
        
        return convertToDTO(review);
    }
    
    /**
     * 获取评价详情
     */
    @Override
    public ReviewDTO getReviewById(Long reviewId) throws BusinessException {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException("评价不存在"));
        
        return convertToDTO(review);
    }
    
    /**
     * 获取评价者的评价列表
     */
    @Override
    public List<ReviewDTO> getReviewsByReviewer(Long reviewerId) throws BusinessException {
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new BusinessException("评价者不存在"));
        
        List<Review> reviews = reviewRepository.findByReviewerOrderByCreatedAtDesc(reviewer);
        
        return reviews.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取被评价者的评价列表
     */
    @Override
    public List<ReviewDTO> getReviewsByReviewee(Long revieweeId) throws BusinessException {
        User reviewee = userRepository.findById(revieweeId)
                .orElseThrow(() -> new BusinessException("被评价者不存在"));
        
        List<Review> reviews = reviewRepository.findByRevieweeOrderByCreatedAtDesc(reviewee);
        
        return reviews.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取用户的平均评分
     */
    @Override
    public Double getAverageRatingByUserId(Long userId) throws BusinessException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        Double averageRating = reviewRepository.findAverageRatingByReviewee(user);
        return averageRating != null ? averageRating : 0.0;
    }
    
    /**
     * 获取用户的评价数量
     */
    @Override
    public long getReviewCountByUserId(Long userId) throws BusinessException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        return reviewRepository.countByReviewee(user);
    }
    
    /**
     * 获取商品的评价列表
     */
    @Override
    @Transactional
    public List<ReviewDTO> getReviewsByProduct(Long productId) throws BusinessException {
        List<Review> reviews = reviewRepository.findByTransactionProductIdOrderByCreatedAtDesc(productId);
        
        return reviews.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 回复评价
     */
    @Override
    @Transactional
    public ReviewDTO replyToReview(Long reviewId, User user, String replyContent) throws BusinessException {
        // 获取评价
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException("评价不存在"));
        
        // 验证是否是被评价者
        if (!review.getReviewee().getId().equals(user.getId())) {
            throw new BusinessException("只有被评价者才能回复评价");
        }
        
        // 验证评价状态
        if (!"正常".equals(review.getStatus())) {
            throw new BusinessException("该评价无法回复");
        }
        
        // 设置回复内容
        review.setReplyContent(replyContent);
        review.setReplyTime(new Date());
        
        // 保存回复
        review = reviewRepository.save(review);
        
        return convertToDTO(review);
    }
    
    /**
     * 举报评价
     */
    @Override
    @Transactional
    public void reportReview(Long reviewId, User user, String reason) throws BusinessException {
        // 获取评价
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException("评价不存在"));
        
        // 验证评价状态
        if (!"正常".equals(review.getStatus())) {
            throw new BusinessException("该评价已被处理");
        }
        
        // 设置举报状态
        review.setStatus("已举报");
        
        // 保存状态
        reviewRepository.save(review);
        
        // 实际项目中可能需要发送通知给管理员
    }
    
    /**
     * 根据交易ID获取评价
     */
    @Override
    public ReviewDTO getReviewByTransactionId(Long transactionId) throws BusinessException {
        Review review = reviewRepository.findByTransactionId(transactionId);
        if (review == null) {
            return null;
        }
        return convertToDTO(review);
    }
    
    /**
     * 将Review实体转换为ReviewDTO
     */
    @Override
    public ReviewDTO convertToDTO(Review review) {
        if (review == null) {
            return null;
        }
        
        ReviewDTO reviewDTO = new ReviewDTO();
        BeanUtils.copyProperties(review, reviewDTO);
        
        // 设置交易ID和商品信息
        if (review.getTransaction() != null) {
            reviewDTO.setTransactionId(review.getTransaction().getId());
            
            if (review.getTransaction().getProduct() != null) {
                reviewDTO.setProductId(review.getTransaction().getProduct().getId());
                reviewDTO.setProductTitle(review.getTransaction().getProduct().getName());
                
                // 设置商品图片
                // 首先尝试从image字段获取（商品主图）
                String productMainImage = review.getTransaction().getProduct().getImage();
                if (productMainImage != null && !productMainImage.isEmpty()) {
                    reviewDTO.setProductImage(productMainImage);
                } else {
                    // 如果image字段为空，尝试从images字段（JSON格式）中解析
                    String productImagesJson = review.getTransaction().getProduct().getImages();
                    if (productImagesJson != null && !productImagesJson.isEmpty()) {
                        try {
                            // 简单处理，尝试从JSON字符串中提取第一张图片
                            // 假设images字段是["图片1","图片2"]格式的JSON数组
                            if (productImagesJson.startsWith("[")) {
                                // 移除首尾的[]
                                String imagesContent = productImagesJson.substring(1, productImagesJson.length() - 1);
                                // 按","分割
                                String[] imageArray = imagesContent.split(",");
                                if (imageArray.length > 0) {
                                    // 移除首尾的引号
                                    String firstImage = imageArray[0].replaceAll("^\"|\"$", "");
                                    reviewDTO.setProductImage(firstImage);
                                }
                            }
                        } catch (Exception e) {
                            // 解析失败，使用空字符串
                            reviewDTO.setProductImage("");
                        }
                    }
                }
            }
        }
        
        // 设置评价者信息
        if (review.getReviewer() != null) {
            reviewDTO.setReviewerId(review.getReviewer().getId());
            reviewDTO.setReviewerName(review.getReviewer().getUsername());
            reviewDTO.setReviewerAvatar(review.getReviewer().getAvatar());
        }
        
        // 设置被评价者信息
        if (review.getReviewee() != null) {
            reviewDTO.setRevieweeId(review.getReviewee().getId());
            reviewDTO.setRevieweeName(review.getReviewee().getUsername());
            reviewDTO.setRevieweeAvatar(review.getReviewee().getAvatar());
        }
        
        // 统一状态值为英文
        if ("正常".equals(review.getStatus())) {
            reviewDTO.setStatus("normal");
        } else if ("已举报".equals(review.getStatus())) {
            reviewDTO.setStatus("reported");
        } else if ("已删除".equals(review.getStatus())) {
            reviewDTO.setStatus("deleted");
        } else {
            reviewDTO.setStatus("normal"); // 默认状态
        }
        
        return reviewDTO;
    }
    
    /**
     * 获取所有评价列表
     */
    @Override
    public List<ReviewDTO> getAllReviews() throws BusinessException {
        List<Review> reviews = reviewRepository.findAllByOrderByCreatedAtDesc();
        
        return reviews.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 删除评价
     */
    @Override
    @Transactional
    public void deleteReview(Long reviewId) throws BusinessException {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException("评价不存在"));
        
        // 删除评价
        reviewRepository.delete(review);
    }
}