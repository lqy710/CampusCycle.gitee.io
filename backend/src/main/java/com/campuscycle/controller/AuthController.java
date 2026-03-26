package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.LoginRequestDTO;
import com.campuscycle.dto.LoginResponseDTO;
import com.campuscycle.dto.RegisterRequestDTO;
import com.campuscycle.dto.ResetPasswordRequestDTO;
import com.campuscycle.dto.UserDTO;
import com.campuscycle.entity.User;
import com.campuscycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户注册
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    public ResponseResult<?> register(@RequestBody RegisterRequestDTO registerRequest) {
        UserDTO userDTO = userService.register(registerRequest);
        return ResponseResult.success(userDTO);
    }
    
    /**
     * 用户登录
     * @param loginRequest 登录请求
     * @return 登录结果，包含JWT令牌
     */
    @PostMapping("/login")
    public ResponseResult<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequest) {
        LoginResponseDTO response = userService.login(loginRequest);
        return ResponseResult.success(response);
    }
    
    /**
     * 发送验证码（用于忘记密码）
     * @param request 请求体，包含邮箱字段
     * @return 发送结果
     */
    @PostMapping("/send-code")
    public ResponseResult<?> sendCode(@RequestBody ResetPasswordRequestDTO request) {
        userService.sendVerificationCode(request.getEmail());
        return ResponseResult.success("验证码发送成功");
    }
    
    /**
     * 发送注册验证码
     * @param request 请求体，包含邮箱字段
     * @return 发送结果
     */
    @PostMapping("/send-register-code")
    public ResponseResult<?> sendRegisterCode(@RequestBody ResetPasswordRequestDTO request) {
        userService.sendRegisterVerificationCode(request.getEmail());
        return ResponseResult.success("验证码发送成功");
    }
    
    /**
     * 重置密码
     * @param resetRequest 重置密码请求
     * @return 重置结果
     */
    @PostMapping("/reset-password")
    public ResponseResult<?> resetPassword(@RequestBody ResetPasswordRequestDTO resetRequest) {
        userService.resetPassword(resetRequest);
        return ResponseResult.success("密码重置成功");
    }
    
    /**
     * 获取当前登录用户信息
     * @param user 当前登录用户
     * @return 用户信息
     */
    @GetMapping("/me")
    public ResponseResult<UserDTO> getCurrentUser(@AuthenticationPrincipal User user) {
        return ResponseResult.success(userService.convertToDTO(user));
    }
}