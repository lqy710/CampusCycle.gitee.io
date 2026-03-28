package com.campuscycle.service;

import com.campuscycle.dto.StatisticsDTO;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    
    /**
     * 获取完整统计数据
     */
    StatisticsDTO getStatistics();
    
    /**
     * 获取交易统计
     */
    StatisticsDTO.TransactionStats getTransactionStats();
    
    /**
     * 获取用户统计
     */
    StatisticsDTO.UserStats getUserStats();
    
    /**
     * 获取商品统计
     */
    StatisticsDTO.ProductStats getProductStats();
    
    /**
     * 获取校园统计
     */
    StatisticsDTO.CampusStats getCampusStats();
}
