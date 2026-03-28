package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.StatisticsDTO;
import com.campuscycle.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 统计数据控制器
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    /**
     * 获取完整统计数据
     */
    @GetMapping
    public ResponseResult<StatisticsDTO> getStatistics() {
        StatisticsDTO statistics = statisticsService.getStatistics();
        return ResponseResult.success(statistics);
    }
    
    /**
     * 获取交易统计
     */
    @GetMapping("/transaction")
    public ResponseResult<StatisticsDTO.TransactionStats> getTransactionStats() {
        StatisticsDTO.TransactionStats stats = statisticsService.getTransactionStats();
        return ResponseResult.success(stats);
    }
    
    /**
     * 获取用户统计
     */
    @GetMapping("/user")
    public ResponseResult<StatisticsDTO.UserStats> getUserStats() {
        StatisticsDTO.UserStats stats = statisticsService.getUserStats();
        return ResponseResult.success(stats);
    }
    
    /**
     * 获取商品统计
     */
    @GetMapping("/product")
    public ResponseResult<StatisticsDTO.ProductStats> getProductStats() {
        StatisticsDTO.ProductStats stats = statisticsService.getProductStats();
        return ResponseResult.success(stats);
    }
    
    /**
     * 获取校园统计
     */
    @GetMapping("/campus")
    public ResponseResult<StatisticsDTO.CampusStats> getCampusStats() {
        StatisticsDTO.CampusStats stats = statisticsService.getCampusStats();
        return ResponseResult.success(stats);
    }
}
