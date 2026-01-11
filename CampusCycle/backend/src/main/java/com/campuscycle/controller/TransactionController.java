package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.CreateTransactionDTO;
import com.campuscycle.dto.TransactionDTO;
import com.campuscycle.entity.User;
import com.campuscycle.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 交易控制器
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    /**
     * 创建交易
     */
    @PostMapping
    public ResponseResult<TransactionDTO> createTransaction(
            @RequestBody CreateTransactionDTO createTransactionDTO,
            @AuthenticationPrincipal User user) {
        TransactionDTO transaction = transactionService.createTransaction(createTransactionDTO, user);
        return ResponseResult.success(transaction);
    }
    
    /**
     * 更新交易状态
     */
    @PutMapping("/{transactionId}/status")
    public ResponseResult<TransactionDTO> updateTransactionStatus(
            @PathVariable Long transactionId,
            @RequestParam Integer status,
            @AuthenticationPrincipal User user) {
        TransactionDTO transaction = transactionService.updateTransactionStatus(transactionId, status, user);
        return ResponseResult.success(transaction);
    }
    
    /**
     * 获取交易详情
     */
    @GetMapping("/{transactionId}")
    public ResponseResult<TransactionDTO> getTransactionById(
            @PathVariable Long transactionId,
            @AuthenticationPrincipal User user) {
        TransactionDTO transaction = transactionService.getTransactionById(transactionId, user);
        return ResponseResult.success(transaction);
    }
    
    /**
     * 获取买家的交易记录
     */
    @GetMapping("/buyer")
    public ResponseResult<List<TransactionDTO>> getTransactionsByBuyer(
            @AuthenticationPrincipal User user) {
        List<TransactionDTO> transactions = transactionService.getTransactionsByBuyer(user);
        return ResponseResult.success(transactions);
    }
    
    /**
     * 获取卖家的交易记录
     */
    @GetMapping("/seller")
    public ResponseResult<List<TransactionDTO>> getTransactionsBySeller(
            @AuthenticationPrincipal User user) {
        List<TransactionDTO> transactions = transactionService.getTransactionsBySeller(user);
        return ResponseResult.success(transactions);
    }
    
    /**
     * 获取买家的交易记录（按状态）
     */
    @GetMapping("/buyer/status")
    public ResponseResult<List<TransactionDTO>> getTransactionsByBuyerAndStatus(
            @RequestParam Integer status,
            @AuthenticationPrincipal User user) {
        List<TransactionDTO> transactions = transactionService.getTransactionsByBuyerAndStatus(user, status);
        return ResponseResult.success(transactions);
    }
    
    /**
     * 获取卖家的交易记录（按状态）
     */
    @GetMapping("/seller/status")
    public ResponseResult<List<TransactionDTO>> getTransactionsBySellerAndStatus(
            @RequestParam Integer status,
            @AuthenticationPrincipal User user) {
        List<TransactionDTO> transactions = transactionService.getTransactionsBySellerAndStatus(user, status);
        return ResponseResult.success(transactions);
    }
}