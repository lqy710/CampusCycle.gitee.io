package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.UserDTO;
import com.campuscycle.entity.User;
import com.campuscycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

/**
 * 用户控制器
 * 实现个人资料管理相关功能
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取当前登录用户信息
     * @param user 当前登录用户
     * @return 用户信息
     */
    @GetMapping("/profile")
    public ResponseResult<UserDTO> getCurrentUser(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseResult.error(401, "未认证");
        }
        UserDTO userDTO = userService.getUserById(user.getId());
        return ResponseResult.success(userDTO);
    }
    
    /**
     * 更新用户信息
     * @param userDTO 用户信息
     * @param user 当前登录用户
     * @return 更新后的用户信息
     */
    @PutMapping("/profile")
    public ResponseResult<UserDTO> updateUserProfile(@RequestBody UserDTO userDTO, @AuthenticationPrincipal User user) {
        UserDTO updatedUser = userService.updateUser(user.getId(), userDTO);
        return ResponseResult.success(updatedUser);
    }
    
    /**
     * 更新用户密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @param user 当前登录用户
     * @return 更新结果
     */
    @PutMapping("/password")
    public ResponseResult<?> updatePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            @AuthenticationPrincipal User user) {
        userService.updatePassword(user.getId(), oldPassword, newPassword);
        return ResponseResult.success("密码更新成功");
    }
    
    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/{userId}")
    public ResponseResult<UserDTO> getUserById(@PathVariable Long userId) {
        UserDTO userDTO = userService.getUserById(userId);
        return ResponseResult.success(userDTO);
    }
    
    /**
     * 上传用户头像
     * @param avatar 头像文件
     * @param user 当前登录用户
     * @return 更新后的用户信息
     */
    @PostMapping("/avatar")
    public ResponseResult<UserDTO> uploadAvatar(
            @RequestParam("avatar") MultipartFile avatar,
            @AuthenticationPrincipal User user) throws IOException {
        UserDTO updatedUser = userService.updateAvatar(user.getId(), avatar);
        return ResponseResult.success(updatedUser);
    }
}