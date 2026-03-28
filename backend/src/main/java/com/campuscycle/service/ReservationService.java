package com.campuscycle.service;

import com.campuscycle.dto.ReservationDTO;
import java.util.List;

/**
 * 商品预订服务接口
 */
public interface ReservationService {
    
    /**
     * 预订商品
     * @param productId 商品ID
     * @param userId 用户ID
     * @return 预订信息
     */
    ReservationDTO reserveProduct(Long productId, Long userId);
    
    /**
     * 取消预订
     * @param productId 商品ID
     * @param userId 用户ID
     */
    void cancelReservation(Long productId, Long userId);
    
    /**
     * 确认交易（卖家操作）
     * @param productId 商品ID
     * @param sellerId 卖家ID
     */
    void confirmTransaction(Long productId, Long sellerId);
    
    /**
     * 完成交易
     * @param productId 商品ID
     * @param userId 用户ID
     */
    void completeTransaction(Long productId, Long userId);
    
    /**
     * 释放过期预订
     */
    void releaseExpiredReservations();
    
    /**
     * 获取用户的预订列表
     * @param userId 用户ID
     * @return 预订列表
     */
    List<ReservationDTO> getUserReservations(Long userId);
}
