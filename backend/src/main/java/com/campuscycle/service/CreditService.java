package com.campuscycle.service;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.UserCreditDTO;
import com.campuscycle.entity.Review;
import com.campuscycle.entity.User;
import com.campuscycle.entity.UserCredit;

import java.util.List;

/**
 * 信用服务接口
 */
public interface CreditService {
    
    /**
     * 获取用户信用信息
     * @param user 用户
     * @return 用户信用信息
     * @throws BusinessException 业务异常
     */
    UserCreditDTO getUserCredit(User user) throws BusinessException;
    
    /**
     * 根据用户ID获取信用信息
     * @param userId 用户ID
     * @return 用户信用信息
     * @throws BusinessException 业务异常
     */
    UserCreditDTO getUserCreditById(Long userId) throws BusinessException;
    
    /**
     * 根据评价更新用户信用
     * @param review 评价
     * @throws BusinessException 业务异常
     */
    void updateCreditByReview(Review review) throws BusinessException;
    
    /**
     * 计算信用等级
     * @param score 信用分数
     * @return 信用等级
     */
    String calculateCreditLevel(int score);
    
    /**
     * 获取用户信用记录
     * @param user 用户
     * @param page 页码
     * @param size 每页数量
     * @return 信用记录列表
     * @throws BusinessException 业务异常
     */
    List<Object> getUserCreditRecords(User user, int page, int size) throws BusinessException;
    
    /**
     * 获取信用等级规则
     * @return 信用等级规则列表
     */
    List<Object> getCreditLevelRules();
    
    /**
     * 将UserCredit实体转换为DTO
     * @param userCredit UserCredit实体
     * @param user 用户信息
     * @return UserCreditDTO
     */
    UserCreditDTO convertToDTO(UserCredit userCredit, User user);
    
    /**
     * 获取信用统计概览
     * @return 信用统计数据
     */
    java.util.Map<String, Object> getCreditStats();
    
    /**
     * 获取所有用户的信用记录（管理员用）
     * @param page 页码
     * @param size 每页数量
     * @param searchQuery 搜索关键词
     * @return 信用记录列表
     */
    java.util.Map<String, Object> getAllCreditRecords(int page, int size, String searchQuery);
}