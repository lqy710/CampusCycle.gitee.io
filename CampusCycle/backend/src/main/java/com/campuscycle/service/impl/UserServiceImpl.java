package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.LoginRequest;
import com.campuscycle.dto.LoginResponse;
import com.campuscycle.dto.RegisterRequest;
import com.campuscycle.dto.ResetPasswordRequest;
import com.campuscycle.dto.UserDTO;
import com.campuscycle.entity.User;
import com.campuscycle.entity.Permission;
import com.campuscycle.entity.Role;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.ReviewRepository;
import com.campuscycle.repository.RoleRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.EmailService;
import com.campuscycle.service.FollowService;
import com.campuscycle.service.UserService;
import com.campuscycle.utils.JwtUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户服务层实现类
 */
@Service
public class UserServiceImpl implements UserService {
    
    /**
     * 日志记录器
     */
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private FollowService followService;

    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    /**
     * 存储验证码的缓存，key为邮箱，value为验证码
     */
    private static final ConcurrentHashMap<String, String> VERIFICATION_CODES = new ConcurrentHashMap<>();
    
    /**
     * 用户注册
     */
    @Override
    public UserDTO register(RegisterRequest registerRequest) {
        // 验证验证码（开发环境暂时注释）
        // if (!verifyCode(registerRequest.getEmail(), registerRequest.getCode())) {
        //     throw new BusinessException("验证码错误");
        // }
        
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BusinessException("邮箱已存在");
        }
        
        // 创建用户
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone()); // 设置手机号
        user.setRole("USER"); // 默认角色为普通用户
        user.setStatus(1); // 默认状态为启用
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());
        
        // 保存用户
        User savedUser = userRepository.save(user);
        
        // 删除已使用的验证码
        VERIFICATION_CODES.remove(registerRequest.getEmail());
        
        return convertToDTO(savedUser);
    }
    
    /**
     * 用户登录
     */
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        logger.info("Starting login process for input: {}", loginRequest.getUsername());
        
        String input = loginRequest.getUsername();
        String actualUsername = input;
        
        // 检查输入是否为邮箱或手机号
        Optional<User> userOptional;
        if (input.contains("@")) {
            // 邮箱登录
            userOptional = userRepository.findByEmail(input);
            if (userOptional.isPresent()) {
                actualUsername = userOptional.get().getUsername();
            }
        } else if (input.matches("^1[3-9]\\d{9}$")) {
            // 手机号登录
            userOptional = userRepository.findByPhone(input);
            if (userOptional.isPresent()) {
                actualUsername = userOptional.get().getUsername();
            }
        } else {
            // 用户名登录
            userOptional = userRepository.findByUsername(input);
        }
        
        if (!userOptional.isPresent()) {
            logger.info("User not found for input: {}", input);
        } else {
            logger.info("User found: username={}, email={}, status={}", 
                       userOptional.get().getUsername(), userOptional.get().getEmail(), userOptional.get().getStatus());
        }
        
        // 如果用户存在且状态为禁用，直接抛出异常，不进行密码验证
        if (userOptional.isPresent() && userOptional.get().getStatus() == 0) {
            User disabledUser = userOptional.get();
            logger.warn("Disabled user attempted login: username={}, email={}", 
                       disabledUser.getUsername(), disabledUser.getEmail());
            throw new BusinessException("你的账号已违规，如需解封，请自行联系管理员：3119932256@qq.com");
        }
        
        logger.info("Proceeding with authentication for actual username: {}", actualUsername);
        
        // 认证用户（密码验证）
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(actualUsername, loginRequest.getPassword())
        );
        
        // 设置认证信息到上下文
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // 生成JWT令牌
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        
        // 构造登录响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUser(convertToDTO(user));
        
        return response;
    }
    
    /**
     * 根据用户ID获取用户信息
     */
    @Override
    public UserDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return convertToDTO(user);
    }
    
    /**
     * 更新用户信息
     */
    @Override
    public UserDTO updateUser(Long userId, UserDTO userDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 更新用户信息
        BeanUtils.copyProperties(userDTO, user, "id", "username", "password", "createdAt", "updatedAt");
        user.setUpdatedAt(new Date());
        
        // 保存更新后的用户
        User updatedUser = userRepository.save(user);
        
        return convertToDTO(updatedUser);
    }
    
    /**
     * 管理员创建用户
     */
    @Override
    public UserDTO createUser(UserDTO userDTO) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(userDTO.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new BusinessException("邮箱已存在");
        }
        
        // 创建用户
        User user = new User();
        user.setUsername(userDTO.getUsername());
        // 密码默认设置为123456，并进行加密
        user.setPassword(passwordEncoder.encode("123456"));
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        // 设置角色，默认为USER
        user.setRole(userDTO.getRole() != null ? userDTO.getRole() : "USER");
        // 设置状态，默认为启用(1)
        user.setStatus(userDTO.getStatus() != null ? userDTO.getStatus() : 1);
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());
        
        // 保存用户
        User savedUser = userRepository.save(user);
        
        return convertToDTO(savedUser);
    }
    
    /**
     * 更新用户密码
     */
    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(new Date());
        
        // 保存更新后的用户
        userRepository.save(user);
    }
    
    /**
     * 发送验证码
     */
    @Autowired
    private EmailService emailService;
    
    @Override
    public void sendVerificationCode(String email) {
        // 检查邮箱是否存在（忘记密码时需要邮箱存在）
        if (!userRepository.existsByEmail(email)) {
            throw new BusinessException("邮箱不存在");
        }
        
        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(999999));
        
        // 保存验证码到缓存
        VERIFICATION_CODES.put(email, code);
        
        // 调用邮件服务发送验证码
        emailService.sendVerificationCode(email, code);
        logger.info("Sent verification code to email {}: {}", email, code);
    }
    
    @Override
    public void sendRegisterVerificationCode(String email) {
        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(999999));
        
        // 保存验证码到缓存
        VERIFICATION_CODES.put(email, code);
        
        // 调用邮件服务发送验证码
        emailService.sendVerificationCode(email, code);
        logger.info("Sent registration verification code to email {}: {}", email, code);
    }
    
    /**
     * 验证验证码
     */
    @Override
    public boolean verifyCode(String email, String code) {
        String storedCode = VERIFICATION_CODES.get(email);
        return storedCode != null && storedCode.equals(code);
    }
    
    /**
     * 通过邮箱重置密码
     */
    @Override
    public void resetPassword(ResetPasswordRequest resetRequest) {
        // 验证验证码
        if (!verifyCode(resetRequest.getEmail(), resetRequest.getCode())) {
            throw new BusinessException("验证码错误");
        }
        
        // 查找用户
        User user = userRepository.findByEmail(resetRequest.getEmail())
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(resetRequest.getNewPassword()));
        user.setUpdatedAt(new Date());
        userRepository.save(user);
        
        // 删除已使用的验证码
        VERIFICATION_CODES.remove(resetRequest.getEmail());
    }
    
    /**
     * 转换User实体为UserDTO
     */
    @Override
    public UserDTO convertToDTO(User user) {
        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(user, userDTO);
        
        // 获取商品数量
        long productCount = productRepository.countByUserId(user.getId());
        userDTO.setProductCount(productCount);
        
        // 获取平均评分
        Double averageRating = reviewRepository.findAverageRatingByReviewee(user);
        userDTO.setAverageRating(averageRating != null ? averageRating : 0.0);
        
        // 获取粉丝数量
        long fanCount = followService.getFanCount(user.getId());
        userDTO.setFanCount(fanCount);
        
        return userDTO;
    }
    
    /**
     * 更新用户头像
     */
    @Override
    public UserDTO updateAvatar(Long userId, MultipartFile avatar) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        // 生成唯一文件名
        String originalFilename = avatar.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = UUID.randomUUID().toString() + extension;

        // 定义上传路径
        Path uploadDir = Paths.get("uploads/avatars");
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // 保存文件
        Path filePath = uploadDir.resolve(filename);
        Files.copy(avatar.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // 更新用户头像路径
        user.setAvatar("/uploads/avatars/" + filename);
        user.setUpdatedAt(new Date());

        // 保存更新后的用户
        User updatedUser = userRepository.save(user);

        return convertToDTO(updatedUser);
    }

        /**
     * 获取所有用户（管理员功能）
     */
    @Override
    public java.util.List<User> getAllUsers(String search, Integer status, String role) {
        // 获取所有用户
        List<User> allUsers = userRepository.findAll();
        
        // 使用Stream API进行筛选
        return allUsers.stream()
                // 搜索筛选
                .filter(user -> {
                    if (search == null || search.isEmpty()) {
                        return true;
                    }
                    String searchLower = search.toLowerCase();
                    return user.getUsername().toLowerCase().contains(searchLower) ||
                           user.getEmail().toLowerCase().contains(searchLower) ||
                           (user.getPhone() != null && user.getPhone().contains(searchLower));
                })
                // 状态筛选
                .filter(user -> status == null || user.getStatus().equals(status))
                // 角色筛选
                .filter(user -> role == null || user.getRole().equals(role))
                .toList();
    }
    
    /**
     * 更新用户状态（管理员功能）
     */
    @Override
    public void updateUserStatus(Long userId, Integer status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        user.setStatus(status);
        user.setUpdatedAt(new Date());
        
        userRepository.save(user);
    }
    
    /**
     * 重置用户密码（管理员功能）
     */
    @Override
    public void resetUserPassword(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 将密码重置为123456
        user.setPassword(passwordEncoder.encode("123456"));
        user.setUpdatedAt(new Date());
        
        userRepository.save(user);
    }
    
    /**
     * 删除用户（管理员功能）
     */
    @Override
    public void deleteUser(Long userId) {
        // 检查用户是否存在
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 执行删除操作
        userRepository.delete(user);
    }
    
    /**
     * 获取用户统计数据（管理员功能）
     */
    @Override
    public java.util.Map<String, Object> getUserStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        // 总用户数
        long totalUsers = userRepository.count();
        stats.put("totalUsers", totalUsers);
        
        // 今日新增用户数
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);
        calendar.set(java.util.Calendar.MILLISECOND, 0);
        Date today = calendar.getTime();
        
        long todayNewUsers = 0;
        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
            if (user.getCreatedAt().after(today)) {
                todayNewUsers++;
            }
        }
        stats.put("todayNewUsers", todayNewUsers);
        
        // 活跃用户数（状态为1的用户）
        long activeUsers = 0;
        long disabledUsers = 0;
        for (User user : allUsers) {
            if (user.getStatus() == 1) {
                activeUsers++;
            } else {
                disabledUsers++;
            }
        }
        stats.put("activeUsers", activeUsers);
        stats.put("disabledUsers", disabledUsers);
        
        return stats;
    }
    
    /**
     * 获取最近注册的用户（管理员功能）
     */
    @Override
    public java.util.List<User> getRecentUsers(int limit) {
        return userRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"))
                .stream()
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 转换User实体为UserDTO
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));
    }

    @Override
    public void assignRoles(Long userId, java.util.List<Long> roleIds) {
        Optional<User> optional = userRepository.findById(userId);
        if (optional.isPresent()) {
            User user = optional.get();
            // 获取所有要分配的角色
            java.util.List<Role> roles = roleRepository.findAllById(roleIds);
            // 更新用户的角色列表
            user.setRoles(roles);
            userRepository.save(user);
        } else {
            throw new UsernameNotFoundException("用户不存在");
        }
    }

    @Override
    public java.util.List<Role> getUserRoles(Long userId) {
        Optional<User> optional = userRepository.findById(userId);
        if (optional.isPresent()) {
            User user = optional.get();
            return user.getRoles() != null ? user.getRoles() : new java.util.ArrayList<>();
        }
        throw new UsernameNotFoundException("用户不存在");
    }

    @Override
    public java.util.List<Permission> getUserPermissions(Long userId) {
        Optional<User> optional = userRepository.findById(userId);
        if (optional.isPresent()) {
            User user = optional.get();
            // 从用户的所有角色中获取权限，去重
            java.util.Set<Permission> permissionSet = new java.util.HashSet<>();
            if (user.getRoles() != null) {
                for (Role role : user.getRoles()) {
                    if (role.getPermissions() != null) {
                        permissionSet.addAll(role.getPermissions());
                    }
                }
            }
            return new java.util.ArrayList<>(permissionSet);
        }
        throw new UsernameNotFoundException("用户不存在");
    }

    @Override
    public java.util.List<Permission> getUserMenus(Long userId) {
        // 获取用户所有权限
        java.util.List<Permission> allPermissions = getUserPermissions(userId);
        // 筛选出菜单类型的权限（type=1）
        java.util.List<Permission> menuPermissions = allPermissions.stream()
                .filter(p -> p.getType() == 1 && p.getStatus() == 1)
                .sorted(java.util.Comparator.comparing(Permission::getSort))
                .collect(java.util.stream.Collectors.toList());
        
        // 构建菜单树
        return buildMenuTree(menuPermissions);
    }

    /**
     * 构建菜单树
     * @param permissions 菜单权限列表
     * @return 菜单树结构
     */
    private java.util.List<Permission> buildMenuTree(java.util.List<Permission> permissions) {
        java.util.List<Permission> tree = new java.util.ArrayList<>();
        // 先构建权限映射
        java.util.Map<Long, Permission> permissionMap = new java.util.HashMap<>();
        for (Permission permission : permissions) {
            permissionMap.put(permission.getId(), permission);
            // 初始化子权限列表
            permission.setPermissions(new java.util.ArrayList<>());
        }
        
        // 构建树结构
        for (Permission permission : permissions) {
            if (permission.getParentId() == 0) {
                // 根节点
                tree.add(permission);
            } else {
                // 子节点，找到父节点并添加
                Permission parent = permissionMap.get(permission.getParentId());
                if (parent != null) {
                    parent.getPermissions().add(permission);
                }
            }
        }
        
        return tree;
    }
}