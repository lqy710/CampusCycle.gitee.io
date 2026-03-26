package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.UserCreditDTO;
import com.campuscycle.entity.User;
import com.campuscycle.service.CreditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 信用控制器
 */
@RestController
@RequestMapping("/api/credit")
public class CreditController {
    
    @Autowired
    private CreditService creditService;
    
    /**
     * 获取用户信用信息
     */
    @GetMapping("/user/{userId}")
    public ResponseResult<UserCreditDTO> getUserCredit(@PathVariable Long userId) {
        UserCreditDTO userCredit = creditService.getUserCreditById(userId);
        return ResponseResult.success(userCredit);
    }
    
    /**
     * 获取当前登录用户的信用信息
     */
    @GetMapping("/me")
    public ResponseResult<UserCreditDTO> getCurrentUserCredit(
            @AuthenticationPrincipal User user) {
        UserCreditDTO userCredit = creditService.getUserCredit(user);
        return ResponseResult.success(userCredit);
    }
    
    /**
     * 获取用户信用记录
     */
    @GetMapping("/records/{userId}")
    public ResponseResult<Map<String, Object>> getUserCreditRecords(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        // 这里需要先获取用户对象，实际项目中可能需要从数据库查询
        // 为了简化，这里假设通过userId可以获取到用户对象
        // 实际实现中可能需要调用UserService来获取用户
        User user = new User();
        user.setId(userId);
        
        List<Object> records = creditService.getUserCreditRecords(user, page, size);
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("list", records);
        result.put("total", records.size()); // 实际项目中应该返回真实的总数
        
        return ResponseResult.success(result);
    }
    
    /**
     * 获取当前登录用户的信用记录
     */
    @GetMapping("/records/me")
    public ResponseResult<Map<String, Object>> getCurrentUserCreditRecords(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<Object> records = creditService.getUserCreditRecords(user, page, size);
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("list", records);
        result.put("total", records.size()); // 实际项目中应该返回真实的总数
        
        return ResponseResult.success(result);
    }
    
    /**
     * 获取信用等级规则
     */
    @GetMapping("/levels")
    public ResponseResult<Map<String, Object>> getCreditLevelRules() {
        List<Object> levels = creditService.getCreditLevelRules();
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("levels", levels);
        
        return ResponseResult.success(result);
    }
}