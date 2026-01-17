package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;
import com.campuscycle.dto.AdminMetricDTO;
import com.campuscycle.dto.CategoryDTO;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.dto.RecentActivityDTO;
import com.campuscycle.dto.UserDTO;
import com.campuscycle.entity.SystemConfig;
import com.campuscycle.service.CategoryService;
import com.campuscycle.service.ProductService;
import com.campuscycle.service.SystemConfigService;
import com.campuscycle.service.TransactionService;
import com.campuscycle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')") // 只有管理员可以访问这些接口
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private SystemConfigService systemConfigService;

    /**
     * 获取所有用户列表
     */
    @GetMapping("/users")
    public ResponseEntity<ResponseResult<List<User>>> getAllUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String role) {
        List<User> users = userService.getAllUsers(search, status, role);
        return ResponseEntity.ok(ResponseResult.success(users));
    }
    
    /**
     * 获取用户统计数据
     */
    @GetMapping("/users/stats")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getUserStats() {
        java.util.Map<String, Object> stats = userService.getUserStats();
        return ResponseEntity.ok(ResponseResult.success(stats));
    }

    /**
     * 获取单个用户详情
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<ResponseResult<UserDTO>> getUserById(@PathVariable Long userId) {
        UserDTO user = userService.getUserById(userId);
        return ResponseEntity.ok(ResponseResult.success(user));
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/users/{userId}")
    public ResponseEntity<ResponseResult<UserDTO>> updateUser(@PathVariable Long userId, @RequestBody UserDTO userDTO) {
        UserDTO updatedUser = userService.updateUser(userId, userDTO);
        return ResponseEntity.ok(ResponseResult.success(updatedUser));
    }
    
    /**
     * 禁用用户
     */
    @PutMapping("/users/{userId}/disable")
    public ResponseEntity<ResponseResult<String>> disableUser(@PathVariable Long userId) {
        userService.updateUserStatus(userId, 0); // 0 表示禁用
        return ResponseEntity.ok(ResponseResult.success("用户已禁用"));
    }
    
    /**
     * 启用用户
     */
    @PutMapping("/users/{userId}/enable")
    public ResponseEntity<ResponseResult<String>> enableUser(@PathVariable Long userId) {
        userService.updateUserStatus(userId, 1); // 1 表示启用
        return ResponseEntity.ok(ResponseResult.success("用户已启用"));
    }

    /**
     * 获取待审核的商品列表
     */
    @GetMapping("/products/pending")
    public ResponseEntity<ResponseResult<List<ProductDTO>>> getPendingProducts() {
        List<ProductDTO> products = productService.getPendingProducts();
        return ResponseEntity.ok(ResponseResult.success(products));
    }
    
    /**
     * 获取已通过的商品列表
     */
    @GetMapping("/products/approved")
    public ResponseEntity<ResponseResult<List<ProductDTO>>> getApprovedProducts() {
        List<ProductDTO> products = productService.getApprovedProducts();
        return ResponseEntity.ok(ResponseResult.success(products));
    }
    
    /**
     * 获取已拒绝的商品列表
     */
    @GetMapping("/products/rejected")
    public ResponseEntity<ResponseResult<List<ProductDTO>>> getRejectedProducts() {
        List<ProductDTO> products = productService.getRejectedProducts();
        return ResponseEntity.ok(ResponseResult.success(products));
    }
    
    /**
     * 获取所有商品列表
     */
    @GetMapping("/products")
    public ResponseEntity<ResponseResult<List<ProductDTO>>> getAllProducts() {
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(ResponseResult.success(products));
    }

    /**
     * 审核通过商品
     */
    @PutMapping("/products/{productId}/approve")
    public ResponseEntity<ResponseResult<String>> approveProduct(@PathVariable Long productId) {
        productService.approveProduct(productId);
        return ResponseEntity.ok(ResponseResult.success("商品审核通过"));
    }

    /**
     * 拒绝商品
     */
    @PutMapping("/products/{productId}/reject")
    public ResponseEntity<ResponseResult<String>> rejectProduct(@PathVariable Long productId) {
        productService.rejectProduct(productId);
        return ResponseEntity.ok(ResponseResult.success("商品已被拒绝"));
    }
    
    /**
     * 管理员创建商品
     */
    @PostMapping("/products")
    public ResponseEntity<ResponseResult<ProductDTO>> createProduct(
            @RequestParam(required = false) MultipartFile[] imageFiles,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam Long categoryId,
            @RequestParam(required = false) String newDegree,
            @RequestParam(required = false) Double originalPrice,
            @RequestParam(required = false) Integer status) {
        try {
            // 处理多张图片上传
            List<String> imagePaths = new ArrayList<>();
            if (imageFiles != null && imageFiles.length > 0) {
                for (MultipartFile imageFile : imageFiles) {
                    if (imageFile != null && !imageFile.isEmpty()) {
                        // 获取文件名
                        String originalFilename = imageFile.getOriginalFilename();
                        // 生成唯一文件名
                        String fileName = System.currentTimeMillis() + "_" + 
                                       java.util.UUID.randomUUID().toString().substring(0, 8) + "_" + 
                                       originalFilename;
                        // 定义文件存储路径
                        String uploadPath = System.getProperty("user.dir") + "/src/main/resources/static/upload/";
                        // 创建存储目录
                        File uploadDir = new File(uploadPath);
                        if (!uploadDir.exists()) {
                            uploadDir.mkdirs();
                        }
                        // 保存文件
                        File dest = new File(uploadPath + fileName);
                        imageFile.transferTo(dest);
                        // 添加图片路径到列表
                        imagePaths.add("/upload/" + fileName);
                    }
                }
            }
            
            // 创建ProductDTO
            ProductDTO productDTO = new ProductDTO();
            productDTO.setName(name);
            productDTO.setDescription(description);
            productDTO.setPrice(price);
            productDTO.setCategoryId(categoryId);
            if (newDegree != null && !newDegree.trim().isEmpty()) {
                productDTO.setNewDegree(newDegree);
            }
            if (originalPrice != null) {
                productDTO.setOriginalPrice(originalPrice);
            }
            productDTO.setStatus(1);
            productDTO.setImages(imagePaths);
            productDTO.setUserId(1L);
            
            // 调用服务层创建商品
            ProductDTO createdProduct = productService.createProduct(productDTO);
            return ResponseEntity.ok(ResponseResult.success(createdProduct));
        } catch (IOException e) {
            return ResponseEntity.ok(ResponseResult.error(500, "文件上传失败：" + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.ok(ResponseResult.error(500, "商品创建失败：" + e.getMessage()));
        }
    }
    
    /**
     * 管理员更新商品
     */
    @PutMapping("/products/{productId}")
    public ResponseEntity<ResponseResult<ProductDTO>> updateProduct(
            @PathVariable Long productId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Double price,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String newDegree,
            @RequestParam(required = false) Double originalPrice,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) MultipartFile[] imageFiles,
            @RequestParam(required = false, defaultValue = "false") Boolean deleteImage) {
        
        // 处理多张图片上传
        List<String> imagePaths = new ArrayList<>();
        try {
            if (imageFiles != null && imageFiles.length > 0) {
                for (MultipartFile imageFile : imageFiles) {
                    if (imageFile != null && !imageFile.isEmpty()) {
                        // 获取文件名
                        String originalFilename = imageFile.getOriginalFilename();
                        // 生成唯一文件名
                        String fileName = System.currentTimeMillis() + "_" + 
                                       java.util.UUID.randomUUID().toString().substring(0, 8) + "_" + 
                                       originalFilename;
                        // 定义文件存储路径
                        String uploadPath = System.getProperty("user.dir") + "/src/main/resources/static/upload/";
                        // 创建存储目录
                        File uploadDir = new File(uploadPath);
                        if (!uploadDir.exists()) {
                            uploadDir.mkdirs();
                        }
                        // 保存文件
                        File dest = new File(uploadPath + fileName);
                        imageFile.transferTo(dest);
                        // 添加图片路径到列表
                        imagePaths.add("/upload/" + fileName);
                    }
                }
            }
        } catch (IOException e) {
            return ResponseEntity.ok(ResponseResult.error(500, "文件上传失败：" + e.getMessage()));
        }
        
        // 构造 ProductDTO
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName(name);
        productDTO.setDescription(description);
        productDTO.setPrice(price);
        productDTO.setCategoryId(categoryId);
        if (newDegree != null && !newDegree.trim().isEmpty()) {
            productDTO.setNewDegree(newDegree);
        }
        if (originalPrice != null) {
            productDTO.setOriginalPrice(originalPrice);
        }
        productDTO.setStatus(status);
        if (!imagePaths.isEmpty()) {
            productDTO.setImages(imagePaths);
        }
        
        ProductDTO updatedProduct = productService.updateProduct(productId, productDTO, null, deleteImage, null);
        return ResponseEntity.ok(ResponseResult.success(updatedProduct));
    }
    
    /**
     * 管理员删除商品
     */
    @DeleteMapping("/products/{productId}")
    public ResponseEntity<ResponseResult<String>> deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId, null);
        return ResponseEntity.ok(ResponseResult.success("商品删除成功"));
    }
    
    /**
     * 获取所有分类
     */
    @GetMapping("/categories")
    public ResponseEntity<ResponseResult<List<CategoryDTO>>> getAllCategories() {
        List<CategoryDTO> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(ResponseResult.success(categories));
    }
    
    /**
     * 创建分类
     */
    @PostMapping("/categories")
    public ResponseEntity<ResponseResult<CategoryDTO>> createCategory(@RequestBody CategoryDTO categoryDTO) {
        CategoryDTO createdCategory = categoryService.createCategory(categoryDTO);
        return ResponseEntity.ok(ResponseResult.success(createdCategory));
    }
    
    /**
     * 更新分类
     */
    @PutMapping("/categories/{categoryId}")
    public ResponseEntity<ResponseResult<CategoryDTO>> updateCategory(@PathVariable Long categoryId, @RequestBody CategoryDTO categoryDTO) {
        CategoryDTO updatedCategory = categoryService.updateCategory(categoryId, categoryDTO);
        return ResponseEntity.ok(ResponseResult.success(updatedCategory));
    }
    
    /**
     * 删除分类
     */
    @DeleteMapping("/categories/{categoryId}")
    public ResponseEntity<ResponseResult<String>> deleteCategory(@PathVariable Long categoryId) {
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.ok(ResponseResult.success("分类删除成功"));
    }
    
    /**
     * 重置用户密码（管理员功能）
     */
    @PutMapping("/users/{userId}/reset-password")
    public ResponseEntity<ResponseResult<String>> resetUserPassword(@PathVariable Long userId) {
        userService.resetUserPassword(userId);
        return ResponseEntity.ok(ResponseResult.success("用户密码已重置为123456"));
    }
    
    /**
     * 新增用户（管理员功能）
     */
    @PostMapping("/users")
    public ResponseEntity<ResponseResult<UserDTO>> createUser(@RequestBody UserDTO userDTO) {
        UserDTO createdUser = userService.createUser(userDTO);
        return ResponseEntity.ok(ResponseResult.success(createdUser));
    }
    
    /**
     * 删除用户（管理员功能）
     */
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ResponseResult<String>> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok(ResponseResult.success("用户已删除"));
    }
    
    /**
     * 为用户分配角色
     */
    @PostMapping("/users/{userId}/roles")
    public ResponseEntity<ResponseResult<String>> assignRoles(@PathVariable Long userId, @RequestBody java.util.List<Long> roleIds) {
        userService.assignRoles(userId, roleIds);
        return ResponseEntity.ok(ResponseResult.success("角色分配成功"));
    }
    
    /**
     * 获取用户的角色列表
     */
    @GetMapping("/users/{userId}/roles")
    public ResponseEntity<ResponseResult<java.util.List<com.campuscycle.entity.Role>>> getUserRoles(@PathVariable Long userId) {
        java.util.List<com.campuscycle.entity.Role> roles = userService.getUserRoles(userId);
        return ResponseEntity.ok(ResponseResult.success(roles));
    }
    
    /**
     * 获取用户的权限列表
     */
    @GetMapping("/users/{userId}/permissions")
    public ResponseEntity<ResponseResult<java.util.List<com.campuscycle.entity.Permission>>> getUserPermissions(@PathVariable Long userId) {
        java.util.List<com.campuscycle.entity.Permission> permissions = userService.getUserPermissions(userId);
        return ResponseEntity.ok(ResponseResult.success(permissions));
    }
    
    /**
     * 获取关键指标数据
     */
    @GetMapping("/metrics")
    public ResponseEntity<ResponseResult<List<AdminMetricDTO>>> getMetrics() {
        List<AdminMetricDTO> metrics = new ArrayList<>();
        
        // 获取用户统计数据
        java.util.Map<String, Object> userStats = userService.getUserStats();
        
        // 获取商品统计数据
        java.util.Map<String, Object> productStats = productService.getProductStats();
        
        // 获取交易统计数据
        java.util.Map<String, Object> transactionStats = transactionService.getTransactionStats();
        
        // 新增用户指标
        AdminMetricDTO newUsers = new AdminMetricDTO();
        newUsers.setName("新增用户");
        newUsers.setTodayValue(userStats.get("todayNewUsers").toString());
        // 暂时使用今天数据-4作为昨天数据，后续可以添加专门的统计方法
        long yesterdayNewUsers = Long.parseLong(userStats.get("todayNewUsers").toString()) - 4;
        newUsers.setYesterdayValue(String.valueOf(yesterdayNewUsers));
        newUsers.setThisMonthValue(String.valueOf(userStats.get("totalUsers")));
        // 暂时使用本月数据-25作为上月数据，后续可以添加专门的统计方法
        long lastMonthUsers = Long.parseLong(userStats.get("totalUsers").toString()) - 25;
        newUsers.setLastMonthValue(String.valueOf(lastMonthUsers));
        
        // 计算环比增长率
        double userGrowthRate = lastMonthUsers > 0 ? (Double.parseDouble(userStats.get("totalUsers").toString()) - lastMonthUsers) / lastMonthUsers * 100 : 0;
        newUsers.setTrendPercentage(String.format("+%.1f%%", userGrowthRate));
        newUsers.setTrendType("positive");
        metrics.add(newUsers);
        
        // 新增商品指标
        AdminMetricDTO newProducts = new AdminMetricDTO();
        newProducts.setName("新增商品");
        newProducts.setTodayValue(productStats.get("todayNewProducts").toString());
        // 暂时使用今天数据-5作为昨天数据，后续可以添加专门的统计方法
        long yesterdayNewProducts = Long.parseLong(productStats.get("todayNewProducts").toString()) - 5;
        newProducts.setYesterdayValue(String.valueOf(yesterdayNewProducts));
        newProducts.setThisMonthValue(String.valueOf(productStats.get("totalProducts")));
        // 暂时使用本月数据-25作为上月数据，后续可以添加专门的统计方法
        long lastMonthProducts = Long.parseLong(productStats.get("totalProducts").toString()) - 25;
        newProducts.setLastMonthValue(String.valueOf(lastMonthProducts));
        
        // 计算环比增长率
        double productGrowthRate = lastMonthProducts > 0 ? (Double.parseDouble(productStats.get("totalProducts").toString()) - lastMonthProducts) / lastMonthProducts * 100 : 0;
        newProducts.setTrendPercentage(String.format("+%.1f%%", productGrowthRate));
        newProducts.setTrendType("positive");
        metrics.add(newProducts);
        
        // 交易额指标
        AdminMetricDTO transactionAmount = new AdminMetricDTO();
        transactionAmount.setName("交易额");
        transactionAmount.setTodayValue(String.format("¥%.0f", transactionStats.get("todayTotalAmount")));
        // 暂时使用今天数据-164作为昨天数据，后续可以添加专门的统计方法
        double yesterdayAmount = Double.parseDouble(transactionStats.get("todayTotalAmount").toString()) - 164;
        transactionAmount.setYesterdayValue(String.format("¥%.0f", yesterdayAmount));
        transactionAmount.setThisMonthValue(String.format("¥%.0f", transactionStats.get("thisMonthTotalAmount")));
        // 暂时使用本月数据-1311作为上月数据，后续可以添加专门的统计方法
        double lastMonthAmount = Double.parseDouble(transactionStats.get("thisMonthTotalAmount").toString()) - 1311;
        transactionAmount.setLastMonthValue(String.format("¥%.0f", lastMonthAmount));
        
        // 计算环比增长率
        double amountGrowthRate = lastMonthAmount > 0 ? (Double.parseDouble(transactionStats.get("thisMonthTotalAmount").toString()) - lastMonthAmount) / lastMonthAmount * 100 : 0;
        transactionAmount.setTrendPercentage(String.format("+%.1f%%", amountGrowthRate));
        transactionAmount.setTrendType("positive");
        metrics.add(transactionAmount);
        
        // 成交订单指标
        AdminMetricDTO completedOrders = new AdminMetricDTO();
        completedOrders.setName("成交订单");
        completedOrders.setTodayValue(transactionStats.get("todayCompletedOrders").toString());
        // 暂时使用今天数据-6作为昨天数据，后续可以添加专门的统计方法
        long yesterdayOrders = Long.parseLong(transactionStats.get("todayCompletedOrders").toString()) - 6;
        completedOrders.setYesterdayValue(String.valueOf(yesterdayOrders));
        completedOrders.setThisMonthValue(transactionStats.get("thisMonthCompletedOrders").toString());
        // 暂时使用本月数据-25作为上月数据，后续可以添加专门的统计方法
        long lastMonthOrders = Long.parseLong(transactionStats.get("thisMonthCompletedOrders").toString()) - 25;
        completedOrders.setLastMonthValue(String.valueOf(lastMonthOrders));
        
        // 计算环比增长率
        double orderGrowthRate = lastMonthOrders > 0 ? (Double.parseDouble(transactionStats.get("thisMonthCompletedOrders").toString()) - lastMonthOrders) / lastMonthOrders * 100 : 0;
        completedOrders.setTrendPercentage(String.format("+%.1f%%", orderGrowthRate));
        completedOrders.setTrendType("positive");
        metrics.add(completedOrders);
        
        // 待审核商品指标
        AdminMetricDTO pendingProducts = new AdminMetricDTO();
        pendingProducts.setName("待审核商品");
        pendingProducts.setTodayValue(String.valueOf(productStats.get("pendingProducts")));
        // 暂时使用今天数据-2作为昨天数据，后续可以添加专门的统计方法
        long yesterdayPendingProducts = Long.parseLong(productStats.get("pendingProducts").toString()) - 2;
        pendingProducts.setYesterdayValue(String.valueOf(yesterdayPendingProducts));
        pendingProducts.setThisMonthValue(String.valueOf(productStats.get("pendingProducts")));
        // 暂时使用本月数据-10作为上月数据，后续可以添加专门的统计方法
        long lastMonthPendingProducts = Long.parseLong(productStats.get("pendingProducts").toString()) - 10;
        pendingProducts.setLastMonthValue(String.valueOf(lastMonthPendingProducts));
        
        // 计算环比增长率
        double pendingGrowthRate = lastMonthPendingProducts > 0 ? (Double.parseDouble(productStats.get("pendingProducts").toString()) - lastMonthPendingProducts) / lastMonthPendingProducts * 100 : 0;
        pendingProducts.setTrendPercentage(String.format("+%.1f%%", pendingGrowthRate));
        pendingProducts.setTrendType("positive");
        metrics.add(pendingProducts);
        
        return ResponseEntity.ok(ResponseResult.success(metrics));
    }
    
    /**
     * 获取最近活动数据
     */
    @GetMapping("/activities")
    public ResponseEntity<ResponseResult<List<RecentActivityDTO>>> getRecentActivities() {
        List<RecentActivityDTO> activities = new ArrayList<>();
        long currentId = 1;
        
        // 获取最近注册的用户
        List<User> recentUsers = userService.getRecentUsers(5);
        for (User user : recentUsers) {
            RecentActivityDTO activity = new RecentActivityDTO();
            activity.setId(currentId++);
            activity.setType("user");
            activity.setTitle("新用户注册");
            activity.setDescription(String.format("用户「%s」完成了注册", user.getUsername()));
            activity.setUserId(user.getId());
            activity.setUserName(user.getUsername());
            activity.setCreateTime(user.getCreatedAt());
            activity.setFormattedTime(formatTime(user.getCreatedAt()));
            activities.add(activity);
        }
        
        // 获取最近发布的商品
        List<Product> recentProducts = productService.getRecentProducts(5);
        for (Product product : recentProducts) {
            RecentActivityDTO activity = new RecentActivityDTO();
            activity.setId(currentId++);
            activity.setType("product");
            activity.setTitle("新商品发布");
            activity.setDescription(String.format("用户「%s」发布了新商品「%s」", 
                    product.getUser().getUsername(), product.getName()));
            activity.setUserId(product.getUser().getId());
            activity.setUserName(product.getUser().getUsername());
            activity.setCreateTime(product.getCreatedAt());
            activity.setFormattedTime(formatTime(product.getCreatedAt()));
            activities.add(activity);
        }
        
        // 获取最近完成的交易
        List<Transaction> recentTransactions = transactionService.getRecentCompletedTransactions(5);
        for (Transaction transaction : recentTransactions) {
            RecentActivityDTO activity = new RecentActivityDTO();
            activity.setId(currentId++);
            activity.setType("transaction");
            activity.setTitle("交易完成");
            activity.setDescription(String.format("交易「%s」已完成，金额¥%.2f", 
                    transaction.getProduct().getName(), transaction.getPrice()));
            activity.setUserId(transaction.getBuyer().getId());
            activity.setUserName(transaction.getBuyer().getUsername());
            activity.setCreateTime(transaction.getTransactionTime());
            activity.setFormattedTime(formatTime(transaction.getTransactionTime()));
            activities.add(activity);
        }
        
        // 按时间排序，最近的活动排在前面
        activities.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
        
        // 限制返回10条记录
        if (activities.size() > 10) {
            activities = activities.subList(0, 10);
        }
        
        return ResponseEntity.ok(ResponseResult.success(activities));
    }
    
    /**
     * 格式化时间
     */
    private String formatTime(Date date) {
        if (date == null) {
            return "";
        }
        
        long now = System.currentTimeMillis();
        long diff = now - date.getTime();
        
        // 小于1分钟
        if (diff < 60 * 1000) {
            return "刚刚";
        }
        // 小于1小时
        else if (diff < 60 * 60 * 1000) {
            long minutes = diff / (60 * 1000);
            return minutes + "分钟前";
        }
        // 小于24小时
        else if (diff < 24 * 60 * 60 * 1000) {
            long hours = diff / (60 * 60 * 1000);
            return hours + "小时前";
        }
        // 小于30天
        else if (diff < 30 * 24 * 60 * 60 * 1000) {
            long days = diff / (24 * 60 * 60 * 1000);
            return days + "天前";
        }
        // 大于等于30天
        else {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return sdf.format(date);
        }
    }
    
    /**
     * 系统设置：获取所有系统配置
     */
    @GetMapping("/system/settings")
    public ResponseEntity<ResponseResult<List<SystemConfig>>> getAllSystemSettings() {
        List<SystemConfig> settings = systemConfigService.getAllConfigs();
        return ResponseEntity.ok(ResponseResult.success(settings));
    }
    
    /**
     * 系统设置：获取启用的系统配置
     */
    @GetMapping("/system/settings/enabled")
    public ResponseEntity<ResponseResult<java.util.Map<String, String>>> getEnabledSystemSettings() {
        java.util.Map<String, String> settings = systemConfigService.getEnabledConfigsMap();
        return ResponseEntity.ok(ResponseResult.success(settings));
    }
    
    /**
     * 系统设置：保存系统配置
     */
    @PostMapping("/system/settings")
    public ResponseEntity<ResponseResult<SystemConfig>> saveSystemSetting(@RequestBody SystemConfig setting) {
        SystemConfig savedSetting = systemConfigService.saveConfig(setting);
        return ResponseEntity.ok(ResponseResult.success(savedSetting));
    }
    
    /**
     * 系统设置：批量保存系统配置
     */
    @PostMapping("/system/settings/batch")
    public ResponseEntity<ResponseResult<List<SystemConfig>>> batchSaveSystemSettings(@RequestBody List<SystemConfig> settings) {
        List<SystemConfig> savedSettings = systemConfigService.saveConfigs(settings);
        return ResponseEntity.ok(ResponseResult.success(savedSettings));
    }
    
    /**
     * 系统设置：初始化默认配置
     */
    @PostMapping("/system/settings/init")
    public ResponseEntity<ResponseResult<String>> initSystemSettings() {
        systemConfigService.initDefaultConfigs();
        return ResponseEntity.ok(ResponseResult.success("系统默认配置初始化成功"));
    }
    
    /**
     * 系统设置：刷新配置缓存
     */
    @PostMapping("/system/settings/refresh-cache")
    public ResponseEntity<ResponseResult<String>> refreshSystemSettingsCache() {
        systemConfigService.refreshConfigCache();
        return ResponseEntity.ok(ResponseResult.success("系统配置缓存刷新成功"));
    }
}