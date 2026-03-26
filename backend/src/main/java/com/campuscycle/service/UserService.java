package com.campuscycle.service;

import com.campuscycle.dto.LoginRequestDTO;
import com.campuscycle.dto.LoginResponseDTO;
import com.campuscycle.dto.RegisterRequestDTO;
import com.campuscycle.dto.ResetPasswordRequestDTO;
import com.campuscycle.dto.UserDTO;
import com.campuscycle.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 用户服务层接口
 */
public interface UserService extends UserDetailsService {
    
    /**
     * 用户注册
     * @param registerRequest 注册请求
     * @return 用户信息
     */
    UserDTO register(RegisterRequestDTO registerRequest);
    
    /**
     * 用户登录
     * @param loginRequest 登录请求
     * @return 登录响应，包含JWT令牌和用户信息
     */
    LoginResponseDTO login(LoginRequestDTO loginRequest);
    
    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    UserDTO getUserById(Long userId);
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param userDTO 用户信息
     * @return 更新后的用户信息
     */
    UserDTO updateUser(Long userId, UserDTO userDTO);
    
    /**
     * 管理员创建用户
     * @param userDTO 用户信息
     * @return 创建后的用户信息
     */
    UserDTO createUser(UserDTO userDTO);
    
    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(Long userId, String oldPassword, String newPassword);
    
    /**
     * 发送验证码（用于忘记密码，需要邮箱存在）
     * @param email 邮箱
     */
    void sendVerificationCode(String email);
    
    /**
     * 发送注册验证码（无需检查邮箱是否存在）
     * @param email 邮箱
     */
    void sendRegisterVerificationCode(String email);
    
    /**
     * 验证验证码
     * @param email 邮箱
     * @param code 验证码
     * @return 是否验证通过
     */
    boolean verifyCode(String email, String code);
    
    /**
     * 通过邮箱重置密码
     * @param resetRequest 重置密码请求
     */
    void resetPassword(ResetPasswordRequestDTO resetRequest);
    
    /**
     * 将User实体转换为UserDTO
     * @param user User实体
     * @return UserDTO
     */
    UserDTO convertToDTO(User user);
    
    /**
     * 更新用户头像
     * @param userId 用户ID
     * @param avatar 头像文件
     * @return 更新后的用户信息
     */
    UserDTO updateAvatar(Long userId, MultipartFile avatar) throws IOException;
    
    /**
     * 获取所有用户（管理员功能）
     * @param search 搜索关键词
     * @param status 用户状态
     * @param role 用户角色
     * @return 用户列表
     */
    java.util.List<User> getAllUsers(String search, Integer status, String role);
    
    /**
     * 更新用户状态（管理员功能）
     * @param userId 用户ID
     * @param status 状态（0-禁用，1-启用）
     */
    void updateUserStatus(Long userId, Integer status);
    
    /**
     * 重置用户密码（管理员功能）
     * @param userId 用户ID
     */
    void resetUserPassword(Long userId);
    
    /**
     * 删除用户（管理员功能）
     * @param userId 用户ID
     */
    void deleteUser(Long userId);
    
    /**
     * 获取用户统计数据（管理员功能）
     * @return 用户统计数据
     */
    java.util.Map<String, Object> getUserStats();
    
    /**
     * 获取最近注册的用户（管理员功能）
     * @param limit 限制数量
     * @return 最近注册的用户列表
     */
    java.util.List<User> getRecentUsers(int limit);
    
    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     */
    void assignRoles(Long userId, java.util.List<Long> roleIds);
    
    /**
     * 获取用户的角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    java.util.List<com.campuscycle.entity.Role> getUserRoles(Long userId);
    
    /**
     * 获取用户的权限列表
     * @param userId 用户ID
     * @return 权限列表
     */
    java.util.List<com.campuscycle.entity.Permission> getUserPermissions(Long userId);
    
    /**
     * 获取用户历史数据（管理员功能）
     * @param days 天数
     * @return 用户历史数据（日期和数量）
     */
    java.util.Map<String, Object> getUserHistory(int days);
    
    /**
     * 根据用户ID获取用户实体
     * @param userId 用户ID
     * @return 用户实体
     */
    User getUserEntityById(Long userId);
    
    /**
     * 批量更新用户状态
     * @param userIds 用户ID列表
     * @param status 状态（0-禁用，1-启用）
     */
    void batchUpdateUserStatus(java.util.List<Long> userIds, int status);
    
    /**
     * 批量删除用户
     * @param userIds 用户ID列表
     */
    void batchDeleteUsers(java.util.List<Long> userIds);
}