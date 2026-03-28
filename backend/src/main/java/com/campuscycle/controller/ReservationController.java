package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.ReservationDTO;
import com.campuscycle.entity.User;
import com.campuscycle.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品预订控制器
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    
    @Autowired
    private ReservationService reservationService;
    
    /**
     * 预订商品
     */
    @PostMapping("/{productId}")
    public ResponseResult<ReservationDTO> reserveProduct(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        ReservationDTO reservation = reservationService.reserveProduct(productId, user.getId());
        return ResponseResult.success(reservation);
    }
    
    /**
     * 取消预订
     */
    @DeleteMapping("/{productId}")
    public ResponseResult<Void> cancelReservation(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        reservationService.cancelReservation(productId, user.getId());
        return ResponseResult.success();
    }
    
    /**
     * 确认交易（卖家）
     */
    @PostMapping("/{productId}/confirm")
    public ResponseResult<Void> confirmTransaction(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        reservationService.confirmTransaction(productId, user.getId());
        return ResponseResult.success();
    }
    
    /**
     * 完成交易
     */
    @PostMapping("/{productId}/complete")
    public ResponseResult<Void> completeTransaction(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        reservationService.completeTransaction(productId, user.getId());
        return ResponseResult.success();
    }
    
    /**
     * 获取当前用户的预订列表
     */
    @GetMapping("/my")
    public ResponseResult<List<ReservationDTO>> getMyReservations(
            @AuthenticationPrincipal User user) {
        List<ReservationDTO> reservations = reservationService.getUserReservations(user.getId());
        return ResponseResult.success(reservations);
    }
}
