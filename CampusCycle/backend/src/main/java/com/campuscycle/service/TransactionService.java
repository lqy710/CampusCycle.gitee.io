package com.campuscycle.service;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.CreateTransactionDTO;
import com.campuscycle.dto.TransactionDTO;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;

import java.util.List;

/**
 * 交易服务层接口
 */
public interface TransactionService {
    
    /**
     * 创建交易
     * @param productId 商品ID
     * @param buyer 买家
     * @return 交易记录
     * @throws BusinessException 业务异常
     */
    TransactionDTO createTransaction(Long productId, User buyer) throws BusinessException;
    
    /**
     * 创建交易
     * @param createTransactionDTO 创建交易请求DTO
     * @param buyer 买家
     * @return 交易记录
     * @throws BusinessException 业务异常
     */
    TransactionDTO createTransaction(CreateTransactionDTO createTransactionDTO, User buyer) throws BusinessException;
    
    /**
     * 更新交易状态
     * @param transactionId 交易ID
     * @param status 状态
     * @param user 操作用户
     * @return 更新后的交易记录
     * @throws BusinessException 业务异常
     */
    TransactionDTO updateTransactionStatus(Long transactionId, Integer status, User user) throws BusinessException;
    
    /**
     * 获取交易详情
     * @param transactionId 交易ID
     * @param user 当前用户
     * @return 交易记录
     * @throws BusinessException 业务异常
     */
    TransactionDTO getTransactionById(Long transactionId, User user) throws BusinessException;
    
    /**
     * 获取买家的交易记录
     * @param buyer 买家
     * @return 交易记录列表
     */
    List<TransactionDTO> getTransactionsByBuyer(User buyer);
    
    /**
     * 获取卖家的交易记录
     * @param seller 卖家
     * @return 交易记录列表
     */
    List<TransactionDTO> getTransactionsBySeller(User seller);
    
    /**
     * 获取买家的交易记录（按状态）
     * @param buyer 买家
     * @param status 状态
     * @return 交易记录列表
     */
    List<TransactionDTO> getTransactionsByBuyerAndStatus(User buyer, Integer status);
    
    /**
     * 获取卖家的交易记录（按状态）
     * @param seller 卖家
     * @param status 状态
     * @return 交易记录列表
     */
    List<TransactionDTO> getTransactionsBySellerAndStatus(User seller, Integer status);
    
    /**
     * 将Transaction实体转换为TransactionDTO
     * @param transaction Transaction实体
     * @return TransactionDTO
     */
    TransactionDTO convertToDTO(Transaction transaction);
    
    /**
     * 获取交易统计数据（管理员功能）
     * @return 交易统计数据
     */
    java.util.Map<String, Object> getTransactionStats();
    
    /**
     * 获取最近完成的交易（管理员功能）
     * @param limit 限制数量
     * @return 最近完成的交易列表
     */
    List<Transaction> getRecentCompletedTransactions(int limit);
}