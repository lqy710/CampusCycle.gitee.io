package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.LoginRequestDTO;
import com.campuscycle.dto.LoginResponseDTO;
import com.campuscycle.dto.RegisterRequestDTO;
import com.campuscycle.dto.ResetPasswordRequestDTO;
import com.campuscycle.dto.UserDTO;
import com.campuscycle.entity.User;
import com.campuscycle.entity.UserCredit;
import com.campuscycle.entity.Permission;
import com.campuscycle.entity.Role;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.ReviewRepository;
import com.campuscycle.repository.RoleRepository;
import com.campuscycle.repository.UserCreditRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.repository.CreditRecordRepository;
import com.campuscycle.repository.SearchHistoryRepository;
import com.campuscycle.repository.NotificationRepository;
import com.campuscycle.repository.CartItemRepository;
import com.campuscycle.repository.FavoriteRepository;
import com.campuscycle.repository.MessageRepository;
import com.campuscycle.repository.TransactionRepository;
import com.campuscycle.repository.FollowRepository;

import com.campuscycle.repository.AiChatHistoryRepository;
import com.campuscycle.repository.ActivityParticipationRepository;
import com.campuscycle.repository.ActivityCommentRepository;
import com.campuscycle.repository.ActivityReminderRepository;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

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
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserCreditRepository userCreditRepository;
    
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
    
    @Autowired
    private CreditRecordRepository creditRecordRepository;
    
    @Autowired
    private SearchHistoryRepository searchHistoryRepository;
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private FollowRepository followRepository;
    

    
    @Autowired
    private AiChatHistoryRepository aiChatHistoryRepository;
    
    @Autowired
    private ActivityParticipationRepository activityParticipationRepository;
    
    @Autowired
    private ActivityCommentRepository activityCommentRepository;
    
    @Autowired
    private ActivityReminderRepository activityReminderRepository;
    
    /**
     * 存储验证码的缓存，key为邮箱，value为验证码
     */
    private static final ConcurrentHashMap<String, String> VERIFICATION_CODES = new ConcurrentHashMap<>();
    
    /**
     * 用户注册
     */
    @Override
    public UserDTO register(RegisterRequestDTO registerRequest) {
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
        
        // 为新用户创建默认信用记录
        UserCredit userCredit = new UserCredit();
        userCredit.setUserId(savedUser.getId());
        userCredit.setCurrentScore(100); // 默认初始信用分
        userCredit.setCurrentLevel("优秀"); // 默认初始信用等级
        userCredit.setLastUpdateTime(new Date());
        userCredit.setTotalEvaluations(0);
        userCredit.setPositiveEvaluations(0);
        userCredit.setNegativeEvaluations(0);
        userCreditRepository.save(userCredit);
        
        // 删除已使用的验证码
        VERIFICATION_CODES.remove(registerRequest.getEmail());
        
        return convertToDTO(savedUser);
    }
    
    /**
     * 用户登录
     */
    @Override
    public LoginResponseDTO login(LoginRequestDTO loginRequest) {
        String input = loginRequest.getUsername();
        String actualUsername = input;
        
        Optional<User> userOptional;
        if (input.contains("@")) {
            userOptional = userRepository.findByEmail(input);
            if (userOptional.isPresent()) {
                actualUsername = userOptional.get().getUsername();
            }
        } else if (input.matches("^1[3-9]\\d{9}$")) {
            userOptional = userRepository.findByPhone(input);
            if (userOptional.isPresent()) {
                actualUsername = userOptional.get().getUsername();
            }
        } else {
            userOptional = userRepository.findByUsername(input);
        }
        
        if (!userOptional.isPresent()) {
            throw new BusinessException("用户不存在");
        }
        
        if (userOptional.isPresent() && userOptional.get().getStatus() == 0) {
            throw new BusinessException("你的账号已违规，如需解封，请自行联系管理员：3119932256@qq.com");
        }
        
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(actualUsername, loginRequest.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        
        // 更新用户最后登录时间
        user.setLastLogin(new Date());
        userRepository.save(user);
        
        // 构造登录响应
        LoginResponseDTO response = new LoginResponseDTO();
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
        
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getPhone() != null) {
            user.setPhone(userDTO.getPhone());
        }
        if (userDTO.getAvatar() != null) {
            user.setAvatar(userDTO.getAvatar());
        }
        user.setUpdatedAt(new Date());
        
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
        
        emailService.sendVerificationCode(email, code);
    }
    
    @Override
    public void sendRegisterVerificationCode(String email) {
        String code = String.format("%06d", new Random().nextInt(999999));
        
        VERIFICATION_CODES.put(email, code);
        
        emailService.sendVerificationCode(email, code);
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
    public void resetPassword(ResetPasswordRequestDTO resetRequest) {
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
        
        // 检查头像文件是否存在，如果不存在则使用默认头像
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            String avatarPath = user.getAvatar();
            String fullPath = System.getProperty("user.dir") + "/src/main/resources/static" + avatarPath;
            Path avatarFile = Paths.get(fullPath);
            if (!Files.exists(avatarFile)) {
                // 头像文件不存在，使用默认头像
                userDTO.setAvatar("/uploads/avatars/default-avatar.svg");
            }
        } else {
            // 没有头像，使用默认头像
            userDTO.setAvatar("/uploads/avatars/default-avatar.svg");
        }
        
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
        String uploadPath = System.getProperty("user.dir") + "/src/main/resources/static/uploads/avatars";
        Path uploadDir = Paths.get(uploadPath);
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
    @Transactional
    public void deleteUser(Long userId) {
        // 检查用户是否存在
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 删除用户的所有关联数据
        
        // 1. 删除用户信用记录
        userCreditRepository.deleteByUserId(userId);
        
        // 2. 删除用户信用记录历史
        creditRecordRepository.deleteAll(creditRecordRepository.findByUserOrderByCreateTimeDesc(user));
        
        // 3. 删除用户搜索历史
        searchHistoryRepository.deleteByUser(user);
        
        // 4. 删除用户通知
        notificationRepository.deleteAll(notificationRepository.findByUserIdOrderByCreatedAtDesc(userId));
        
        // 5. 清空用户购物车
        cartItemRepository.deleteByUserId(userId);
        
        // 6. 删除用户收藏
        favoriteRepository.deleteAll(favoriteRepository.findByUser(user));
        
        // 7. 删除用户发送和接收的消息
        messageRepository.deleteAll(messageRepository.findBySenderAndReceiverOrSenderAndReceiverOrderByCreatedAtAsc(user, user, user, user));
        
        // 8. 删除用户关注关系（作为关注者和被关注者）
        followRepository.deleteAll(followRepository.findByFollowerOrFollowed(user, user));
        

        
        // 10. 删除用户AI聊天历史
        aiChatHistoryRepository.deleteAll(aiChatHistoryRepository.findByUserId(userId));
        
        // 11. 删除用户活动参与记录
        activityParticipationRepository.deleteAll(activityParticipationRepository.findByUserId(userId));
        
        // 12. 删除用户活动评论
        activityCommentRepository.deleteAll(activityCommentRepository.findByUserId(userId));
        
        // 13. 删除用户活动提醒
        activityReminderRepository.deleteAll(activityReminderRepository.findByUserId(userId));
        
        // 14. 删除用户发布的商品（需要先删除商品的关联数据）
        List<com.campuscycle.entity.Product> userProducts = productRepository.findByUser(user);
        for (com.campuscycle.entity.Product product : userProducts) {
            // 删除商品相关的交易
            transactionRepository.deleteAll(transactionRepository.findByProduct(product));
            // 删除商品相关的评价
            reviewRepository.deleteAll(reviewRepository.findByTransactionProductIdOrderByCreatedAtDesc(product.getId()));
            // 删除商品相关的收藏
            favoriteRepository.deleteAll(favoriteRepository.findByProduct(product));
        }
        // 删除用户的商品
        productRepository.deleteAll(userProducts);
        
        // 15. 删除用户作为买家的交易
        transactionRepository.deleteAll(transactionRepository.findByBuyerOrderByCreatedAtDesc(user));
        
        // 16. 删除用户作为卖家的交易
        transactionRepository.deleteAll(transactionRepository.findBySellerOrderByCreatedAtDesc(user));
        
        // 17. 删除用户作为评价者的评价
        reviewRepository.deleteAll(reviewRepository.findByReviewerOrderByCreatedAtDesc(user));
        
        // 18. 删除用户作为被评价者的评价
        reviewRepository.deleteAll(reviewRepository.findByRevieweeOrderByCreatedAtDesc(user));
        
        // 执行删除用户操作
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

    /**
     * 获取用户历史数据（管理员功能）
     */
    @Override
    public java.util.Map<String, Object> getUserHistory(int days) {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        java.util.List<String> dates = new java.util.ArrayList<>();
        java.util.List<Integer> counts = new java.util.ArrayList<>();
        
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        
        for (int i = days - 1; i >= 0; i--) {
            calendar = java.util.Calendar.getInstance();
            calendar.add(java.util.Calendar.DAY_OF_MONTH, -i);
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
            calendar.set(java.util.Calendar.MINUTE, 0);
            calendar.set(java.util.Calendar.SECOND, 0);
            calendar.set(java.util.Calendar.MILLISECOND, 0);
            
            Date startDate = calendar.getTime();
            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1);
            Date endDate = calendar.getTime();
            
            long count = userRepository.countByCreatedAtBetween(startDate, endDate);
            dates.add((calendar.get(java.util.Calendar.MONTH) + 1) + "/" + calendar.get(java.util.Calendar.DAY_OF_MONTH));
            counts.add((int) count);
        }
        
        result.put("dates", dates);
        result.put("counts", counts);
        
        return result;
    }
    
    /**
     * 根据用户ID获取用户实体
     */
    @Override
    public User getUserEntityById(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        return userOptional.orElse(null);
    }
    
    /**
     * 批量更新用户状态
     */
    @Override
    public void batchUpdateUserStatus(java.util.List<Long> userIds, int status) {
        for (Long userId : userIds) {
            updateUserStatus(userId, status);
        }
    }
    
    /**
     * 批量删除用户
     */
    @Override
    public void batchDeleteUsers(java.util.List<Long> userIds) {
        for (Long userId : userIds) {
            deleteUser(userId);
        }
    }
}