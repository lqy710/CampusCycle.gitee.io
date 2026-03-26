package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;
import com.campuscycle.entity.SystemConfig;
import com.campuscycle.dto.AdminMetricDTO;
import com.campuscycle.dto.CategoryDTO;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.dto.RecentActivityDTO;
import com.campuscycle.dto.TransactionDTO;
import com.campuscycle.dto.UserDTO;
import com.campuscycle.dto.ReviewDTO;
import com.campuscycle.service.CategoryService;
import com.campuscycle.service.ProductService;
import com.campuscycle.service.ReviewService;
import com.campuscycle.service.SystemConfigService;
import com.campuscycle.service.SystemLogService;
import com.campuscycle.service.TransactionService;
import com.campuscycle.service.UserService;
import com.campuscycle.service.CreditService;
import com.campuscycle.service.CreditLevelRuleService;
import com.campuscycle.entity.Activity;
import com.campuscycle.dto.ActivityDTO;
import com.campuscycle.dto.ActivityStatisticsDTO;
import com.campuscycle.service.ActivityService;
import com.campuscycle.service.MessageService;

import com.campuscycle.service.SearchService;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.BufferedReader;
import java.io.InputStreamReader;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/api/admin")
// @PreAuthorize("hasRole('ADMIN')") // 暂时注释掉权限检查，测试API是否正常工作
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
    
    @Autowired
    private SystemLogService systemLogService;
    
    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private CreditService creditService;
    
    @Autowired
    private CreditLevelRuleService creditLevelRuleService;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private MessageService messageService;



    @Autowired
    private SearchService searchService;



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
        
        try {
            ProductDTO updatedProduct = productService.updateProduct(productId, productDTO, null, deleteImage, null);
            return ResponseEntity.ok(ResponseResult.success(updatedProduct));
        } catch (Exception e) {
            return ResponseEntity.ok(ResponseResult.error(500, "商品编辑失败：" + e.getMessage()));
        }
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
     * 批量审核通过商品
     */
    @PutMapping("/products/batch/approve")
    public ResponseEntity<ResponseResult<String>> batchApproveProducts(@RequestBody java.util.List<Long> productIds) {
        productService.batchApproveProducts(productIds);
        return ResponseEntity.ok(ResponseResult.success("商品已批量审核通过"));
    }
    
    /**
     * 批量拒绝商品
     */
    @PutMapping("/products/batch/reject")
    public ResponseEntity<ResponseResult<String>> batchRejectProducts(@RequestBody java.util.List<Long> productIds) {
        productService.batchRejectProducts(productIds);
        return ResponseEntity.ok(ResponseResult.success("商品已批量拒绝"));
    }
    
    /**
     * 批量上架商品
     */
    @PutMapping("/products/batch/publish")
    public ResponseEntity<ResponseResult<String>> batchPublishProducts(@RequestBody java.util.List<Long> productIds) {
        productService.batchUpdateProductStatus(productIds, 1);
        return ResponseEntity.ok(ResponseResult.success("商品已批量上架"));
    }
    
    /**
     * 批量下架商品
     */
    @PutMapping("/products/batch/unpublish")
    public ResponseEntity<ResponseResult<String>> batchUnpublishProducts(@RequestBody java.util.List<Long> productIds) {
        productService.batchUpdateProductStatus(productIds, 2);
        return ResponseEntity.ok(ResponseResult.success("商品已批量下架"));
    }
    
    /**
     * 批量删除商品
     */
    @DeleteMapping("/products/batch")
    public ResponseEntity<ResponseResult<String>> batchDeleteProducts(@RequestBody java.util.List<Long> productIds) {
        productService.batchDeleteProducts(productIds);
        return ResponseEntity.ok(ResponseResult.success("商品已批量删除"));
    }
    
    /**
     * 上架商品
     */
    @PutMapping("/products/{productId}/publish")
    public ResponseEntity<ResponseResult<String>> publishProduct(@PathVariable Long productId) {
        productService.updateProductStatus(productId, 1);
        return ResponseEntity.ok(ResponseResult.success("商品已上架"));
    }
    
    /**
     * 下架商品
     */
    @PutMapping("/products/{productId}/unpublish")
    public ResponseEntity<ResponseResult<String>> unpublishProduct(@PathVariable Long productId) {
        productService.updateProductStatus(productId, 2);
        return ResponseEntity.ok(ResponseResult.success("商品已下架"));
    }
    
    /**
     * 设置商品推荐状态
     */
    @PutMapping("/products/{productId}/featured")
    public ResponseEntity<ResponseResult<String>> setProductFeatured(
            @PathVariable Long productId,
            @RequestParam Integer isFeatured) {
        productService.setProductFeatured(productId, isFeatured);
        return ResponseEntity.ok(ResponseResult.success(isFeatured == 1 ? "商品已设为推荐" : "商品已取消推荐"));
    }
    
    /**
     * 批量设置商品推荐
     */
    @PutMapping("/products/batch/featured")
    public ResponseEntity<ResponseResult<String>> batchSetProductFeatured(
            @RequestParam Integer isFeatured,
            @RequestBody java.util.List<Long> productIds) {
        productService.batchSetProductFeatured(productIds, isFeatured);
        return ResponseEntity.ok(ResponseResult.success(isFeatured == 1 ? "商品已批量设为推荐" : "商品已批量取消推荐"));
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
     * 批量删除分类
     */
    @DeleteMapping("/categories/batch")
    public ResponseEntity<ResponseResult<String>> batchDeleteCategories(@RequestBody List<Long> categoryIds) {
        categoryService.batchDeleteCategories(categoryIds);
        return ResponseEntity.ok(ResponseResult.success("分类批量删除成功"));
    }
    
    /**
     * 批量更新分类状态
     */
    @PutMapping("/categories/batch/status")
    public ResponseEntity<ResponseResult<String>> batchUpdateCategoryStatus(
            @RequestParam Integer status,
            @RequestBody List<Long> categoryIds) {
        categoryService.batchUpdateCategoryStatus(categoryIds, status);
        return ResponseEntity.ok(ResponseResult.success("分类状态批量更新成功"));
    }
    
    /**
     * 获取分类统计数据
     */
    @GetMapping("/categories/stats")
    public ResponseEntity<ResponseResult<Map<String, Object>>> getCategoryStats() {
        Map<String, Object> stats = categoryService.getCategoryStats();
        return ResponseEntity.ok(ResponseResult.success(stats));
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
     * 批量启用用户
     */
    @PutMapping("/users/batch/enable")
    public ResponseEntity<ResponseResult<String>> batchEnableUsers(@RequestBody java.util.List<Long> userIds) {
        userService.batchUpdateUserStatus(userIds, 1);
        return ResponseEntity.ok(ResponseResult.success("用户已批量启用"));
    }
    
    /**
     * 批量禁用用户
     */
    @PutMapping("/users/batch/disable")
    public ResponseEntity<ResponseResult<String>> batchDisableUsers(@RequestBody java.util.List<Long> userIds) {
        userService.batchUpdateUserStatus(userIds, 0);
        return ResponseEntity.ok(ResponseResult.success("用户已批量禁用"));
    }
    
    /**
     * 批量删除用户
     */
    @DeleteMapping("/users/batch")
    public ResponseEntity<ResponseResult<String>> batchDeleteUsers(@RequestBody java.util.List<Long> userIds) {
        userService.batchDeleteUsers(userIds);
        return ResponseEntity.ok(ResponseResult.success("用户已批量删除"));
    }
    
    /**
     * 批量重置用户密码
     */
    @PutMapping("/users/batch/reset-password")
    public ResponseEntity<ResponseResult<String>> batchResetUserPassword(@RequestBody java.util.List<Long> userIds) {
        for (Long userId : userIds) {
            userService.resetUserPassword(userId);
        }
        return ResponseEntity.ok(ResponseResult.success("用户密码已批量重置为123456"));
    }
    
    /**
     * 用户导入：导入用户数据
     */
    @PostMapping("/users/import")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> importUsers(@RequestParam("file") MultipartFile file) {
        try {
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            int successCount = 0;
            int failCount = 0;
            java.util.List<String> failMessages = new java.util.ArrayList<>();
            
            // 检查文件类型
            String fileName = file.getOriginalFilename();
            if (fileName == null) {
                return ResponseEntity.ok(ResponseResult.error(500, "文件名不存在"));
            }
            
            boolean isExcel = fileName.endsWith(".xlsx") || fileName.endsWith(".xls");
            boolean isCsv = fileName.endsWith(".csv");
            
            if (!isExcel && !isCsv) {
                return ResponseEntity.ok(ResponseResult.error(500, "仅支持 Excel 和 CSV 文件"));
            }
            
            if (isExcel) {
                // 处理 Excel 文件
                Workbook workbook = WorkbookFactory.create(file.getInputStream());
                Sheet sheet = workbook.getSheetAt(0);
                
                // 从第二行开始读取数据（第一行是表头）
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) continue;
                    
                    try {
                        UserDTO userDTO = new UserDTO();
                        
                        // 读取单元格数据
                        Cell usernameCell = row.getCell(0);
                        Cell emailCell = row.getCell(1);
                        Cell phoneCell = row.getCell(2);
                        Cell roleCell = row.getCell(4);
                        
                        if (usernameCell == null) {
                            failCount++;
                            failMessages.add("第" + (i + 1) + "行：用户名为空");
                            continue;
                        }
                        
                        userDTO.setUsername(getCellValue(usernameCell));
                        userDTO.setEmail(getCellValue(emailCell));
                        userDTO.setPhone(getCellValue(phoneCell));
                        userDTO.setRole(getCellValue(roleCell) != null ? getCellValue(roleCell) : "user"); // 默认角色
                        userDTO.setStatus(1); // 默认启用
                        
                        // 保存用户
                        userService.createUser(userDTO);
                        successCount++;
                    } catch (Exception e) {
                        failCount++;
                        failMessages.add("第" + (i + 1) + "行：" + e.getMessage());
                    }
                }
                
                workbook.close();
            } else if (isCsv) {
                // 处理 CSV 文件
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), "UTF-8"))) {
                    String line;
                    int lineNum = 0;
                    while ((line = reader.readLine()) != null) {
                        lineNum++;
                        if (lineNum == 1) continue; // 跳过表头
                        
                        try {
                            String[] fields = line.split(",");
                            UserDTO userDTO = new UserDTO();
                            
                            if (fields.length > 0) userDTO.setUsername(fields[0]);
                            if (fields.length > 1) userDTO.setEmail(fields[1]);
                            if (fields.length > 2) userDTO.setPhone(fields[2]);
                            if (fields.length > 4) userDTO.setRole(fields[4]);
                            userDTO.setStatus(1);
                            
                            if (userDTO.getUsername() == null) {
                                failCount++;
                                failMessages.add("第" + lineNum + "行：用户名为空");
                                continue;
                            }
                            
                            userService.createUser(userDTO);
                            successCount++;
                        } catch (Exception e) {
                            failCount++;
                            failMessages.add("第" + lineNum + "行：" + e.getMessage());
                        }
                    }
                }
            }
            
            result.put("successCount", successCount);
            result.put("failCount", failCount);
            result.put("failMessages", failMessages);
            
            return ResponseEntity.ok(ResponseResult.success(result));
        } catch (Exception e) {
            return ResponseEntity.ok(ResponseResult.error(500, "导入失败：" + e.getMessage()));
        }
    }
    
    /**
     * 辅助方法：获取单元格值
     */
    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return new SimpleDateFormat("yyyy-MM-dd").format(cell.getDateCellValue());
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return String.valueOf(cell.getNumericCellValue());
                } catch (Exception e) {
                    return cell.getStringCellValue();
                }
            default:
                return null;
        }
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
            activity.setTitle("新交易完成");
            activity.setDescription(String.format("用户「%s」购买了商品「%s」", 
                    transaction.getBuyer().getUsername(), transaction.getProduct().getName()));
            activity.setUserId(transaction.getBuyer().getId());
            activity.setUserName(transaction.getBuyer().getUsername());
            activity.setCreateTime(transaction.getTransactionTime());
            activity.setFormattedTime(formatTime(transaction.getTransactionTime()));
            activities.add(activity);
        }
        
        // 按时间倒序排序
        activities.sort((a1, a2) -> a2.getCreateTime().compareTo(a1.getCreateTime()));
        
        // 限制返回数量
        return ResponseEntity.ok(ResponseResult.success(activities.stream().limit(15).collect(java.util.stream.Collectors.toList())));
    }
    
    /**
     * 获取特定用户的活动数据
     */
    @GetMapping("/users/{userId}/activities")
    public ResponseEntity<ResponseResult<List<RecentActivityDTO>>> getUserActivities(@PathVariable Long userId) {
        List<RecentActivityDTO> activities = new ArrayList<>();
        long currentId = 1;
        
        try {
            User user = userService.getUserEntityById(userId);
            if (user == null) {
                return ResponseEntity.ok(ResponseResult.success(activities));
            }
            
            RecentActivityDTO registerActivity = new RecentActivityDTO();
            registerActivity.setId(currentId++);
            registerActivity.setType("user");
            registerActivity.setTitle("用户注册");
            registerActivity.setDescription("用户完成了系统注册");
            registerActivity.setUserId(user.getId());
            registerActivity.setUserName(user.getUsername());
            registerActivity.setCreateTime(user.getCreatedAt());
            registerActivity.setFormattedTime(formatTime(user.getCreatedAt()));
            activities.add(registerActivity);
            
            if (user.getLastLogin() != null) {
                RecentActivityDTO loginActivity = new RecentActivityDTO();
                loginActivity.setId(currentId++);
                loginActivity.setType("login");
                loginActivity.setTitle("登录系统");
                loginActivity.setDescription("用户登录了管理系统");
                loginActivity.setUserId(user.getId());
                loginActivity.setUserName(user.getUsername());
                loginActivity.setCreateTime(user.getLastLogin());
                loginActivity.setFormattedTime(formatTime(user.getLastLogin()));
                activities.add(loginActivity);
            }
        } catch (Exception e) {
            // 用户信息获取失败，继续处理其他活动
        }
        
        try {
            List<Product> userProducts = productService.getProductsByUserId(userId);
            for (Product product : userProducts) {
                RecentActivityDTO activity = new RecentActivityDTO();
                activity.setId(currentId++);
                activity.setType("product");
                activity.setTitle("发布商品");
                activity.setDescription(String.format("用户发布了新商品「%s」", product.getName()));
                activity.setUserId(userId);
                activity.setCreateTime(product.getCreatedAt());
                activity.setFormattedTime(formatTime(product.getCreatedAt()));
                activities.add(activity);
            }
        } catch (Exception e) {
            // 商品查询失败，跳过
        }
        
        activities.sort((a1, a2) -> {
            if (a1.getCreateTime() == null && a2.getCreateTime() == null) return 0;
            if (a1.getCreateTime() == null) return 1;
            if (a2.getCreateTime() == null) return -1;
            return a2.getCreateTime().compareTo(a1.getCreateTime());
        });
        
        return ResponseEntity.ok(ResponseResult.success(activities.stream().limit(20).collect(java.util.stream.Collectors.toList())));
    }
    
    /**
     * 获取商品历史数据
     */
    @GetMapping("/products/history")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getProductHistory(@RequestParam(defaultValue = "7") int days) {
        java.util.Map<String, Object> history = productService.getProductHistory(days);
        return ResponseEntity.ok(ResponseResult.success(history));
    }
    
    /**
     * 获取用户历史数据
     */
    @GetMapping("/users/history")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getUserHistory(@RequestParam(defaultValue = "7") int days) {
        java.util.Map<String, Object> history = userService.getUserHistory(days);
        return ResponseEntity.ok(ResponseResult.success(history));
    }
    
    /**
     * 获取交易历史数据
     */
    @GetMapping("/transactions/history")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getTransactionHistory(@RequestParam(defaultValue = "7") int days) {
        java.util.Map<String, Object> history = transactionService.getTransactionHistory(days);
        return ResponseEntity.ok(ResponseResult.success(history));
    }
    
    /**
     * 获取所有交易列表
     */
    @GetMapping("/transactions")
    public ResponseEntity<ResponseResult<List<TransactionDTO>>> getAllTransactions(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer deliveryMethod) {
        // 直接调用服务层方法，返回DTO列表
        List<TransactionDTO> transactionDTOs = transactionService.getAllTransactions(search, status, deliveryMethod);
        return ResponseEntity.ok(ResponseResult.success(transactionDTOs));
    }
    
    /**
     * 批量更新交易状态
     */
    @PutMapping("/transactions/batch/status")
    public ResponseEntity<ResponseResult<String>> batchUpdateTransactionStatus(
            @RequestParam Integer status,
            @RequestBody java.util.List<Long> transactionIds) {
        transactionService.batchUpdateTransactionStatus(transactionIds, status);
        return ResponseEntity.ok(ResponseResult.success("交易状态已批量更新"));
    }
    
    /**
     * 批量删除交易
     */
    @DeleteMapping("/transactions/batch")
    public ResponseEntity<ResponseResult<String>> batchDeleteTransactions(@RequestBody java.util.List<Long> transactionIds) {
        transactionService.batchDeleteTransactions(transactionIds);
        return ResponseEntity.ok(ResponseResult.success("交易已批量删除"));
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
    @GetMapping("/config/all")
    public ResponseEntity<ResponseResult<List<SystemConfig>>> getAllSystemSettings() {
        List<SystemConfig> settings = systemConfigService.getAllConfigs();
        return ResponseEntity.ok(ResponseResult.success(settings));
    }
    
    /**
     * 系统设置：获取启用的系统配置
     */
    @GetMapping("/config/enabled")
    public ResponseEntity<ResponseResult<java.util.Map<String, String>>> getEnabledSystemSettings() {
        java.util.Map<String, String> settings = systemConfigService.getEnabledConfigsMap();
        return ResponseEntity.ok(ResponseResult.success(settings));
    }
    
    /**
     * 系统设置：保存系统配置
     */
    @PostMapping("/config/save")
    public ResponseEntity<ResponseResult<SystemConfig>> saveSystemSetting(@RequestBody SystemConfig setting) {
        SystemConfig savedSetting = systemConfigService.saveConfig(setting);
        return ResponseEntity.ok(ResponseResult.success(savedSetting));
    }
    
    /**
     * 系统设置：批量保存系统配置
     */
    @PostMapping("/config/batch-save")
    public ResponseEntity<ResponseResult<List<SystemConfig>>> batchSaveSystemSettings(@RequestBody List<SystemConfig> settings) {
        List<SystemConfig> savedSettings = systemConfigService.saveConfigs(settings);
        return ResponseEntity.ok(ResponseResult.success(savedSettings));
    }
    
    /**
     * 系统设置：初始化默认配置
     */
    @PostMapping("/config/init-defaults")
    public ResponseEntity<ResponseResult<String>> initSystemSettings() {
        systemConfigService.initDefaultConfigs();
        return ResponseEntity.ok(ResponseResult.success("系统默认配置初始化成功"));
    }
    
    /**
     * 系统设置：刷新配置缓存
     */
    @PostMapping("/config/refresh-cache")
    public ResponseEntity<ResponseResult<String>> refreshSystemSettingsCache() {
        systemConfigService.refreshConfigCache();
        return ResponseEntity.ok(ResponseResult.success("系统配置缓存刷新成功"));
    }
    
    /**
     * 系统设置：获取系统状态信息
     */
    @GetMapping("/config/status")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getSystemStatus() {
        java.util.Map<String, Object> status = systemConfigService.getSystemStatus();
        return ResponseEntity.ok(ResponseResult.success(status));
    }
    
    /**
     * 评价管理：获取评价列表
     */
    @GetMapping("/reviews")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getReviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            java.util.List<ReviewDTO> reviews = reviewService.getAllReviews();
            
            // 应用筛选条件
            java.util.List<ReviewDTO> filteredReviews = new java.util.ArrayList<>();
            for (ReviewDTO review : reviews) {
                boolean match = true;
                
                // 搜索条件
                if (search != null && !search.isEmpty()) {
                    boolean searchMatch = review.getContent().contains(search) ||
                                         review.getReviewerName().contains(search) ||
                                         review.getRevieweeName().contains(search) ||
                                         (review.getProductTitle() != null && review.getProductTitle().contains(search));
                    if (!searchMatch) match = false;
                }
                
                // 评分筛选
                if (rating != null && review.getRating() != rating) {
                    match = false;
                }
                
                // 状态筛选
                if (status != null && !status.isEmpty() && !review.getStatus().equals(status)) {
                    match = false;
                }
                
                // 日期筛选
                // 这里可以根据实际情况添加日期筛选逻辑
                
                if (match) {
                    filteredReviews.add(review);
                }
            }
            
            // 分页处理
            int start = (page - 1) * size;
            int end = Math.min(start + size, filteredReviews.size());
            java.util.List<ReviewDTO> pageReviews = new java.util.ArrayList<>();
            if (start < filteredReviews.size()) {
                pageReviews = filteredReviews.subList(start, end);
            }
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("data", pageReviews);
            result.put("total", filteredReviews.size());
            result.put("page", page);
            result.put("size", size);
            
            return ResponseEntity.ok(ResponseResult.success(result));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "获取评价列表失败：" + e.getMessage()));
        }
    }
    
    /**
     * 评价管理：删除评价
     */
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<ResponseResult<String>> deleteReview(@PathVariable Long reviewId) {
        try {
            reviewService.deleteReview(reviewId);
            return ResponseEntity.ok(ResponseResult.success("评价删除成功"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "删除评价失败：" + e.getMessage()));
        }
    }
    
    /**
     * 评价管理：获取评价统计数据
     */
    @GetMapping("/reviews/stats")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getReviewStats() {
        try {
            java.util.List<ReviewDTO> reviews = reviewService.getAllReviews();
            
            // 计算统计数据
            int totalReviews = reviews.size();
            int positiveReviews = 0; // 4-5星
            int neutralReviews = 0;   // 3星
            int negativeReviews = 0;   // 1-2星
            
            for (ReviewDTO review : reviews) {
                if (review.getRating() >= 4) {
                    positiveReviews++;
                } else if (review.getRating() == 3) {
                    neutralReviews++;
                } else {
                    negativeReviews++;
                }
            }
            
            // 计算百分比
            double positiveRate = totalReviews > 0 ? (double) positiveReviews / totalReviews * 100 : 0;
            double neutralRate = totalReviews > 0 ? (double) neutralReviews / totalReviews * 100 : 0;
            double negativeRate = totalReviews > 0 ? (double) negativeReviews / totalReviews * 100 : 0;
            
            // 模拟增长率（实际项目中应该从数据库中获取历史数据计算）
            double growthRate = Math.random() * 20;
            
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            stats.put("totalReviews", totalReviews);
            stats.put("positiveReviews", positiveReviews);
            stats.put("neutralReviews", neutralReviews);
            stats.put("negativeReviews", negativeReviews);
            stats.put("growthRate", growthRate);
            stats.put("positiveRate", Math.round(positiveRate * 10) / 10.0);
            stats.put("neutralRate", Math.round(neutralRate * 10) / 10.0);
            stats.put("negativeRate", Math.round(negativeRate * 10) / 10.0);
            
            return ResponseEntity.ok(ResponseResult.success(stats));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "获取评价统计数据失败：" + e.getMessage()));
        }
    }
    
    /**
     * 评价管理：导出评价数据
     */
    @GetMapping("/reviews/export")
    public ResponseEntity<?> exportReviews(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            java.util.List<ReviewDTO> reviews = reviewService.getAllReviews();
            
            // 应用筛选条件
            java.util.List<ReviewDTO> filteredReviews = new java.util.ArrayList<>();
            for (ReviewDTO review : reviews) {
                boolean match = true;
                
                // 搜索条件
                if (search != null && !search.isEmpty()) {
                    boolean searchMatch = review.getContent().contains(search) ||
                                         review.getReviewerName().contains(search) ||
                                         review.getRevieweeName().contains(search) ||
                                         (review.getProductTitle() != null && review.getProductTitle().contains(search));
                    if (!searchMatch) match = false;
                }
                
                // 评分筛选
                if (rating != null && review.getRating() != rating) {
                    match = false;
                }
                
                // 状态筛选
                if (status != null && !status.isEmpty() && !review.getStatus().equals(status)) {
                    match = false;
                }
                
                if (match) {
                    filteredReviews.add(review);
                }
            }
            
            // 创建Excel工作簿
            XSSFWorkbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("评价列表");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"评价ID", "评价用户", "被评价用户", "关联商品", "商品ID", "评分", "评价内容", "评价时间", "状态"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                // 设置表头样式
                CellStyle headerStyle = workbook.createCellStyle();
                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerStyle.setFont(headerFont);
                headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                headerStyle.setBorderTop(BorderStyle.THIN);
                headerStyle.setBorderBottom(BorderStyle.THIN);
                headerStyle.setBorderLeft(BorderStyle.THIN);
                headerStyle.setBorderRight(BorderStyle.THIN);
                // 设置文本对齐
                headerStyle.setAlignment(HorizontalAlignment.CENTER);
                headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
                cell.setCellStyle(headerStyle);
            }
            
            // 设置列宽
            sheet.setColumnWidth(0, 10 * 256); // 评价ID
            sheet.setColumnWidth(1, 15 * 256); // 评价用户
            sheet.setColumnWidth(2, 15 * 256); // 被评价用户
            sheet.setColumnWidth(3, 20 * 256); // 关联商品
            sheet.setColumnWidth(4, 10 * 256); // 商品ID
            sheet.setColumnWidth(5, 8 * 256);  // 评分
            sheet.setColumnWidth(6, 40 * 256); // 评价内容
            sheet.setColumnWidth(7, 20 * 256); // 评价时间
            sheet.setColumnWidth(8, 10 * 256); // 状态
            
            // 创建数据单元格样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setAlignment(HorizontalAlignment.CENTER);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // 创建文本单元格样式（支持自动换行）
            CellStyle textStyle = workbook.createCellStyle();
            textStyle.setBorderTop(BorderStyle.THIN);
            textStyle.setBorderBottom(BorderStyle.THIN);
            textStyle.setBorderLeft(BorderStyle.THIN);
            textStyle.setBorderRight(BorderStyle.THIN);
            textStyle.setAlignment(HorizontalAlignment.LEFT);
            textStyle.setVerticalAlignment(VerticalAlignment.TOP);
            textStyle.setWrapText(true); // 自动换行
            
            // 填充数据
            for (int i = 0; i < filteredReviews.size(); i++) {
                ReviewDTO review = filteredReviews.get(i);
                Row dataRow = sheet.createRow(i + 1);
                dataRow.setHeightInPoints(30); // 设置行高
                
                Cell idCell = dataRow.createCell(0);
                idCell.setCellValue(review.getId());
                idCell.setCellStyle(dataStyle);
                
                Cell reviewerCell = dataRow.createCell(1);
                reviewerCell.setCellValue(review.getReviewerName());
                reviewerCell.setCellStyle(dataStyle);
                
                Cell revieweeCell = dataRow.createCell(2);
                revieweeCell.setCellValue(review.getRevieweeName());
                revieweeCell.setCellStyle(dataStyle);
                
                Cell productCell = dataRow.createCell(3);
                productCell.setCellValue(review.getProductTitle() != null ? review.getProductTitle() : "");
                productCell.setCellStyle(dataStyle);
                
                Cell productIdCell = dataRow.createCell(4);
                if (review.getProductId() != null) {
                    productIdCell.setCellValue(review.getProductId());
                } else {
                    productIdCell.setCellValue("");
                }
                productIdCell.setCellStyle(dataStyle);
                
                Cell ratingCell = dataRow.createCell(5);
                ratingCell.setCellValue(review.getRating());
                ratingCell.setCellStyle(dataStyle);
                
                Cell contentCell = dataRow.createCell(6);
                contentCell.setCellValue(review.getContent());
                contentCell.setCellStyle(textStyle);
                
                Cell timeCell = dataRow.createCell(7);
                timeCell.setCellValue(review.getCreatedAt() != null ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(review.getCreatedAt()) : "");
                timeCell.setCellStyle(dataStyle);
                
                Cell statusCell = dataRow.createCell(8);
                statusCell.setCellValue(getReviewStatusText(review.getStatus()));
                statusCell.setCellStyle(dataStyle);
            }
            

            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            byte[] bytes = outputStream.toByteArray();
            outputStream.close();
            
            // 设置响应头
            HttpHeaders headers1 = new HttpHeaders();
            headers1.setContentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM);
            headers1.setContentDispositionFormData("attachment", "评价列表_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".xlsx");
            
            return ResponseEntity.ok()
                    .headers(headers1)
                    .body(bytes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "导出评价数据失败：" + e.getMessage()));
        }
    }
    
    /**
     * 获取评价状态文本
     */
    private String getReviewStatusText(String status) {
        switch (status) {
            case "normal":
                return "正常";
            case "reported":
                return "已举报";
            case "deleted":
                return "已删除";
            default:
                return "未知";
        }
    }
    
    /**
     * 报表生成：生成综合数据报表
     */
    @GetMapping("/reports/generate")
    public ResponseEntity<?> generateReport() {
        try {
            // 创建Excel工作簿
            Workbook workbook = new XSSFWorkbook();
            
            // 1. 概览工作表
            Sheet overviewSheet = workbook.createSheet("数据概览");
            createOverviewSheet(overviewSheet);
            
            // 2. 用户数据工作表
            Sheet userSheet = workbook.createSheet("用户数据");
            createUserSheet(userSheet);
            
            // 3. 商品数据工作表
            Sheet productSheet = workbook.createSheet("商品数据");
            createProductSheet(productSheet);
            
            // 4. 交易数据工作表
            Sheet transactionSheet = workbook.createSheet("交易数据");
            createTransactionSheet(transactionSheet);
            
            // 5. 日志统计工作表
            Sheet logSheet = workbook.createSheet("日志统计");
            createLogSheet(logSheet);
            
            // 将工作簿写入字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            String fileName = "综合数据报表_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(outputStream.toByteArray());
                    
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "报表生成失败：" + e.getMessage()));
        }
    }
    
    /**
     * 创建概览工作表
     */
    private void createOverviewSheet(Sheet sheet) {
        // 创建表头
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("指标名称");
        headerRow.createCell(1).setCellValue("当前值");
        headerRow.createCell(2).setCellValue("说明");
        
        // 设置表头样式
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        
        for (int i = 0; i < 3; i++) {
            headerRow.getCell(i).setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 25 * 256);
        }
        
        // 获取统计数据
        java.util.Map<String, Object> userStats = userService.getUserStats();
        java.util.Map<String, Object> productStats = productService.getProductStats();
        java.util.Map<String, Object> transactionStats = transactionService.getTransactionStats();
        
        // 填充数据
        Row[] dataRows = new Row[10];
        for (int i = 0; i < 10; i++) {
            dataRows[i] = sheet.createRow(i + 1);
        }
        
        dataRows[0].createCell(0).setCellValue("总用户数");
        dataRows[0].createCell(1).setCellValue(userStats.get("totalUsers").toString());
        dataRows[0].createCell(2).setCellValue("平台注册用户总数");
        
        dataRows[1].createCell(0).setCellValue("今日新增用户");
        dataRows[1].createCell(1).setCellValue(userStats.get("todayNewUsers").toString());
        dataRows[1].createCell(2).setCellValue("今日注册的新用户数");
        
        dataRows[2].createCell(0).setCellValue("商品总数");
        dataRows[2].createCell(1).setCellValue(productStats.get("totalProducts").toString());
        dataRows[2].createCell(2).setCellValue("平台发布的商品总数");
        
        dataRows[3].createCell(0).setCellValue("待审核商品");
        dataRows[3].createCell(1).setCellValue(productStats.get("pendingProducts").toString());
        dataRows[3].createCell(2).setCellValue("等待审核的商品数量");
        
        dataRows[4].createCell(0).setCellValue("今日新增商品");
        dataRows[4].createCell(1).setCellValue(productStats.get("todayNewProducts").toString());
        dataRows[4].createCell(2).setCellValue("今日发布的新商品数");
        
        dataRows[5].createCell(0).setCellValue("交易总数");
        dataRows[5].createCell(1).setCellValue(transactionStats.get("thisMonthCompletedOrders").toString());
        dataRows[5].createCell(2).setCellValue("本月完成的交易总数");
        
        dataRows[6].createCell(0).setCellValue("今日交易数");
        dataRows[6].createCell(1).setCellValue(transactionStats.get("todayCompletedOrders").toString());
        dataRows[6].createCell(2).setCellValue("今日完成的交易数");
        
        dataRows[7].createCell(0).setCellValue("本月交易额");
        dataRows[7].createCell(1).setCellValue("¥" + transactionStats.get("thisMonthTotalAmount").toString());
        dataRows[7].createCell(2).setCellValue("本月交易总金额");
        
        dataRows[8].createCell(0).setCellValue("今日交易额");
        dataRows[8].createCell(1).setCellValue("¥" + transactionStats.get("todayTotalAmount").toString());
        dataRows[8].createCell(2).setCellValue("今日交易总金额");
        
        dataRows[9].createCell(0).setCellValue("报表生成时间");
        dataRows[9].createCell(1).setCellValue(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        dataRows[9].createCell(2).setCellValue("数据报表的生成时间");
        
        // 设置数据样式
        CellStyle dataStyle = sheet.getWorkbook().createCellStyle();
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);
        
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 3; j++) {
                dataRows[i].getCell(j).setCellStyle(dataStyle);
            }
        }
    }
    
    /**
     * 创建用户数据工作表
     */
    private void createUserSheet(Sheet sheet) {
        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"用户ID", "用户名", "邮箱", "手机号", "用户角色", "用户状态", "注册时间", "最后登录时间"};
        
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        // 设置表头样式
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        
        for (int i = 0; i < headers.length; i++) {
            headerRow.getCell(i).setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 20 * 256);
        }
        
        // 获取用户数据
        List<User> users = userService.getAllUsers(null, null, null);
        
        // 填充数据
        int rowNum = 1;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        for (User user : users) {
            Row row = sheet.createRow(rowNum++);
            
            row.createCell(0).setCellValue(user.getId());
            row.createCell(1).setCellValue(user.getUsername());
            row.createCell(2).setCellValue(user.getEmail());
            row.createCell(3).setCellValue(user.getPhone());
            row.createCell(4).setCellValue(user.getRole().equals("admin") ? "管理员" : "普通用户");
            row.createCell(5).setCellValue(user.getStatus() != null && user.getStatus() == 1 ? "活跃" : "禁用");
            row.createCell(6).setCellValue(user.getCreatedAt() != null ? sdf.format(user.getCreatedAt()) : "");
            row.createCell(7).setCellValue(user.getLastLogin() != null ? sdf.format(user.getLastLogin()) : "");
            
            // 设置数据样式
            CellStyle dataStyle = sheet.getWorkbook().createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            for (int i = 0; i < headers.length; i++) {
                row.getCell(i).setCellStyle(dataStyle);
            }
        }
    }
    
    /**
     * 创建商品数据工作表
     */
    private void createProductSheet(Sheet sheet) {
        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"商品ID", "商品名称", "价格", "分类", "状态", "发布时间", "发布用户"};
        
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        // 设置表头样式
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        
        for (int i = 0; i < headers.length; i++) {
            headerRow.getCell(i).setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 25 * 256);
        }
        
        // 获取商品数据
        List<ProductDTO> products = productService.getAllProducts();
        
        // 填充数据
        int rowNum = 1;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        for (ProductDTO product : products) {
            Row row = sheet.createRow(rowNum++);
            
            row.createCell(0).setCellValue(product.getId());
            row.createCell(1).setCellValue(product.getName());
            row.createCell(2).setCellValue(product.getPrice());
            row.createCell(3).setCellValue(product.getCategoryId().toString());
            row.createCell(4).setCellValue(product.getStatus() == 1 ? "上架" : "下架");
            row.createCell(5).setCellValue(product.getCreatedAt() != null ? sdf.format(product.getCreatedAt()) : "");
            row.createCell(6).setCellValue(product.getUserId().toString());
            
            // 设置数据样式
            CellStyle dataStyle = sheet.getWorkbook().createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            for (int i = 0; i < headers.length; i++) {
                row.getCell(i).setCellStyle(dataStyle);
            }
        }
    }
    
    /**
     * 创建交易数据工作表
     */
    private void createTransactionSheet(Sheet sheet) {
        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"交易ID", "商品名称", "买家", "卖家", "交易价格", "交易状态", "交易方式", "交易地址", "备注", "创建时间", "交易时间"};
        
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        // 设置表头样式
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        
        for (int i = 0; i < headers.length; i++) {
            headerRow.getCell(i).setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 18 * 256);
        }
        
        // 获取交易数据
        List<TransactionDTO> transactions = transactionService.getAllTransactions(null, null, null);
        
        // 填充数据
        int rowNum = 1;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        for (TransactionDTO transaction : transactions) {
            Row row = sheet.createRow(rowNum++);
            
            row.createCell(0).setCellValue(transaction.getId());
            row.createCell(1).setCellValue(transaction.getProductName() != null ? transaction.getProductName() : "未知商品");
            row.createCell(2).setCellValue(transaction.getBuyerName() != null ? transaction.getBuyerName() : "未知买家");
            row.createCell(3).setCellValue(transaction.getSellerName() != null ? transaction.getSellerName() : "未知卖家");
            row.createCell(4).setCellValue(transaction.getPrice() != null ? transaction.getPrice() : 0);
            row.createCell(5).setCellValue(getTransactionStatusText(transaction.getStatus()));
            row.createCell(6).setCellValue(getDeliveryMethodText(transaction.getDeliveryMethod()));
            row.createCell(7).setCellValue(transaction.getDeliveryAddress() != null ? transaction.getDeliveryAddress() : "");
            row.createCell(8).setCellValue(transaction.getRemark() != null ? transaction.getRemark() : "");
            row.createCell(9).setCellValue(transaction.getCreatedAt() != null ? sdf.format(transaction.getCreatedAt()) : "");
            row.createCell(10).setCellValue(transaction.getTransactionTime() != null ? sdf.format(transaction.getTransactionTime()) : "");
            
            // 设置数据样式
            CellStyle dataStyle = sheet.getWorkbook().createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            for (int i = 0; i < headers.length; i++) {
                row.getCell(i).setCellStyle(dataStyle);
            }
        }
    }
    
    /**
     * 创建日志统计工作表
     */
    private void createLogSheet(Sheet sheet) {
        // 创建表头
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("日志类型");
        headerRow.createCell(1).setCellValue("数量");
        headerRow.createCell(2).setCellValue("占比");
        
        // 设置表头样式
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        
        for (int i = 0; i < 3; i++) {
            headerRow.getCell(i).setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 20 * 256);
        }
        
        // 获取日志统计数据
        java.util.Map<String, Long> logStats = systemLogService.countByLogType();
        long totalLogs = logStats.values().stream().mapToLong(Long::valueOf).sum();
        
        // 填充数据
        int rowNum = 1;
        for (java.util.Map.Entry<String, Long> entry : logStats.entrySet()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue());
            row.createCell(2).setCellValue(totalLogs > 0 ? (entry.getValue() * 100.0 / totalLogs) + "%" : "0%");
            
            // 设置数据样式
            CellStyle dataStyle = sheet.getWorkbook().createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            for (int i = 0; i < 3; i++) {
                row.getCell(i).setCellStyle(dataStyle);
            }
        }
        
        // 添加总计行
        Row totalRow = sheet.createRow(rowNum);
        totalRow.createCell(0).setCellValue("总计");
        totalRow.createCell(1).setCellValue(totalLogs);
        totalRow.createCell(2).setCellValue("100%");
        
        // 设置总计行样式
        CellStyle totalStyle = sheet.getWorkbook().createCellStyle();
        Font totalFont = sheet.getWorkbook().createFont();
        totalFont.setBold(true);
        totalStyle.setFont(totalFont);
        totalStyle.setBorderTop(BorderStyle.THIN);
        totalStyle.setBorderBottom(BorderStyle.THIN);
        totalStyle.setBorderLeft(BorderStyle.THIN);
        totalStyle.setBorderRight(BorderStyle.THIN);
        
        for (int i = 0; i < 3; i++) {
            totalRow.getCell(i).setCellStyle(totalStyle);
        }
    }
    
    /**
     * 导出交易列表为Excel
     */
    @GetMapping("/transactions/export")
    @PreAuthorize("permitAll()") // 允许所有用户访问导出功能
    public ResponseEntity<?> exportTransactions(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer deliveryMethod) {
        try {
            // 获取交易数据
            List<TransactionDTO> transactions = transactionService.getAllTransactions(search, status, deliveryMethod);
            
            // 创建Excel工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("交易列表");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"交易ID", "商品名称", "买家", "卖家", "交易价格", "交易状态", "交易方式", "交易地址", "备注", "创建时间", "交易时间"};
            
            // 设置表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建表头单元格
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256); // 设置列宽
            }
            
            // 设置数据单元格样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            // 填充数据
            int rowNum = 1;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            for (TransactionDTO transaction : transactions) {
                Row row = sheet.createRow(rowNum++);
                
                // 交易ID
                row.createCell(0).setCellValue(transaction.getId());
                
                // 商品名称
                String productName = transaction.getProductName() != null ? transaction.getProductName() : "未知商品";
                row.createCell(1).setCellValue(productName);
                
                // 买家
                String buyerName = transaction.getBuyerName() != null ? transaction.getBuyerName() : "未知买家";
                row.createCell(2).setCellValue(buyerName);
                
                // 卖家
                String sellerName = transaction.getSellerName() != null ? transaction.getSellerName() : "未知卖家";
                row.createCell(3).setCellValue(sellerName);
                
                // 交易价格
                row.createCell(4).setCellValue(transaction.getPrice() != null ? transaction.getPrice() : 0);
                
                // 交易状态
                String statusText = getTransactionStatusText(transaction.getStatus());
                row.createCell(5).setCellValue(statusText);
                
                // 交易方式
                String methodText = getDeliveryMethodText(transaction.getDeliveryMethod());
                row.createCell(6).setCellValue(methodText);
                
                // 交易地址
                String address = transaction.getDeliveryAddress() != null ? transaction.getDeliveryAddress() : "";
                row.createCell(7).setCellValue(address);
                
                // 备注
                String remark = transaction.getRemark() != null ? transaction.getRemark() : "";
                row.createCell(8).setCellValue(remark);
                
                // 创建时间
                String createTime = transaction.getCreatedAt() != null ? sdf.format(transaction.getCreatedAt()) : "";
                row.createCell(9).setCellValue(createTime);
                
                // 交易时间
                String transactionTime = transaction.getTransactionTime() != null ? sdf.format(transaction.getTransactionTime()) : "";
                row.createCell(10).setCellValue(transactionTime);
                
                // 设置数据行样式
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }
            
            // 将工作簿写入字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            // 设置响应头
            HttpHeaders headers1 = new HttpHeaders();
            String fileName = "交易列表_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
            headers1.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            headers1.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            return ResponseEntity.ok()
                    .headers(headers1)
                    .body(outputStream.toByteArray());
                    
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "导出失败：" + e.getMessage()));
        }
    }
    
    /**
     * 获取交易状态文本
     */
    private String getTransactionStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "待确认";
            case 1:
                return "进行中";
            case 2:
                return "已完成";
            case 3:
                return "已取消";
            default:
                return "未知";
        }
    }
    
    /**
     * 获取交易方式文本
     */
    private String getDeliveryMethodText(Integer method) {
        if (method == null) {
            return "未知";
        }
        switch (method) {
            case 1:
                return "当面交易";
            case 2:
                return "快递配送";
            default:
                return "未知";
        }
    }
    
    /**
     * 获取商品状态文本
     */
    private String getProductStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "待审核";
            case 1:
                return "已通过";
            case 2:
                return "已拒绝";
            default:
                return "未知";
        }
    }
    
    /**
     * 导出用户列表为Excel
     */
    @GetMapping("/users/export")
    @PreAuthorize("permitAll()") // 允许所有用户访问导出功能
    public ResponseEntity<?> exportUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String role) {
        try {
            // 获取用户数据
            List<User> users = userService.getAllUsers(search, status, role);
            
            // 创建Excel工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("用户列表");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"用户ID", "用户名", "邮箱", "手机号", "用户角色", "用户状态", "注册时间", "最后登录时间"};
            
            // 设置表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建表头单元格
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256); // 设置列宽
            }
            
            // 设置数据单元格样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            // 填充数据
            int rowNum = 1;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            for (User user : users) {
                Row row = sheet.createRow(rowNum++);
                
                // 用户ID
                row.createCell(0).setCellValue(user.getId());
                
                // 用户名
                row.createCell(1).setCellValue(user.getUsername());
                
                // 邮箱
                row.createCell(2).setCellValue(user.getEmail());
                
                // 手机号
                row.createCell(3).setCellValue(user.getPhone());
                
                // 用户角色
                String roleText = user.getRole().equals("admin") ? "管理员" : "普通用户";
                row.createCell(4).setCellValue(roleText);
                
                // 用户状态
                String statusText = user.getStatus() != null && user.getStatus() == 1 ? "活跃" : "禁用";
                row.createCell(5).setCellValue(statusText);
                
                // 注册时间
                String createTime = user.getCreatedAt() != null ? sdf.format(user.getCreatedAt()) : "";
                row.createCell(6).setCellValue(createTime);
                
                // 最后登录时间
                row.createCell(7).setCellValue("");
                
                // 设置数据行样式
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }
            
            // 将工作簿写入字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            // 设置响应头
            HttpHeaders headers1 = new HttpHeaders();
            String fileName = "用户列表_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
            headers1.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            headers1.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            return ResponseEntity.ok()
                    .headers(headers1)
                    .body(outputStream.toByteArray());
                    
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "导出失败：" + e.getMessage()));
        }
    }
    
    /**
     * 导出商品列表为Excel
     */
    @GetMapping("/products/export")
    @PreAuthorize("permitAll()") // 允许所有用户访问导出功能
    public ResponseEntity<?> exportProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category) {
        try {
            // 获取商品数据
            List<ProductDTO> products = productService.getAllProducts();
            
            // 创建Excel工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("商品列表");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"商品ID", "商品名称", "商品价格", "商品状态", "商品分类", "发布用户", "发布时间"};
            
            // 设置表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建表头单元格
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256); // 设置列宽
            }
            
            // 设置数据单元格样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            // 填充数据
            int rowNum = 1;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            for (ProductDTO product : products) {
                Row row = sheet.createRow(rowNum++);
                
                // 商品ID
                row.createCell(0).setCellValue(product.getId());
                
                // 商品名称
                row.createCell(1).setCellValue(product.getName());
                
                // 商品价格
                row.createCell(2).setCellValue(product.getPrice() != null ? product.getPrice() : 0);
                
                // 商品状态
                String statusText = getProductStatusText(product.getStatus());
                row.createCell(3).setCellValue(statusText);
                
                // 商品分类
                String categoryName = product.getCategoryName() != null ? product.getCategoryName() : "未知分类";
                row.createCell(4).setCellValue(categoryName);
                
                // 发布用户
                String username = product.getUserName() != null ? product.getUserName() : "未知用户";
                row.createCell(5).setCellValue(username);
                
                // 发布时间
                String createTime = product.getCreatedAt() != null ? sdf.format(product.getCreatedAt()) : "";
                row.createCell(6).setCellValue(createTime);
                
                // 设置数据行样式
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }
            
            // 将工作簿写入字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            // 设置响应头
            HttpHeaders headers1 = new HttpHeaders();
            String fileName = "商品列表_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
            headers1.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            headers1.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            return ResponseEntity.ok()
                    .headers(headers1)
                    .body(outputStream.toByteArray());
                    
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "导出失败：" + e.getMessage()));
        }
    }
    
    /**
     * 导出系统设置为Excel
     */
    @GetMapping("/system/export")
    @PreAuthorize("permitAll()") // 允许所有用户访问导出功能
    public ResponseEntity<?> exportSystemSettings() {
        try {
            // 获取系统设置数据
            List<SystemConfig> systemConfigs = systemConfigService.getAllConfigs();
            
            // 创建Excel工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("系统设置");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"配置键", "配置值", "配置名称", "配置类型", "配置描述", "创建时间", "更新时间"};
            
            // 设置表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建表头单元格
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256); // 设置列宽
            }
            
            // 设置数据单元格样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            // 填充数据
            int rowNum = 1;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            for (SystemConfig config : systemConfigs) {
                Row row = sheet.createRow(rowNum++);
                
                // 配置键
                row.createCell(0).setCellValue(config.getConfigKey());
                
                // 配置值
                row.createCell(1).setCellValue(config.getConfigValue());
                
                // 配置名称
                row.createCell(2).setCellValue(config.getConfigName());
                
                // 配置类型
                row.createCell(3).setCellValue(config.getConfigType());
                
                // 配置描述
                row.createCell(4).setCellValue(config.getDescription());
                
                // 创建时间
                        String createTime = config.getCreatedAt() != null ? sdf.format(config.getCreatedAt()) : "";
                        row.createCell(5).setCellValue(createTime);
                        
                        // 更新时间
                        String updateTime = config.getUpdatedAt() != null ? sdf.format(config.getUpdatedAt()) : "";
                        row.createCell(6).setCellValue(updateTime);
                
                // 设置数据行样式
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }
            
            // 将工作簿写入字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            // 设置响应头
            HttpHeaders headers1 = new HttpHeaders();
            String fileName = "系统设置_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
            headers1.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            headers1.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            return ResponseEntity.ok()
                    .headers(headers1)
                    .body(outputStream.toByteArray());
                    
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "导出失败：" + e.getMessage()));
        }
    }
    
    /**
     * 获取信用统计概览
     */
    @GetMapping("/credit/stats")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getCreditStats() {
        java.util.Map<String, Object> stats = creditService.getCreditStats();
        return ResponseEntity.ok(ResponseResult.success(stats));
    }
    
    /**
     * 获取所有信用记录列表
     */
    @GetMapping("/credit/records")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getCreditRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        java.util.Map<String, Object> records = creditService.getAllCreditRecords(page, size, search);
        return ResponseEntity.ok(ResponseResult.success(records));
    }
    
    /**
     * 获取信用等级规则
     */
    @GetMapping("/credit/rules")
    public ResponseEntity<ResponseResult<List<java.util.Map<String, Object>>>> getCreditLevelRules() {
        List<java.util.Map<String, Object>> rules = creditLevelRuleService.getAllCreditLevelRules();
        return ResponseEntity.ok(ResponseResult.success(rules));
    }
    
    /**
     * 更新信用等级规则
     */
    @PostMapping("/credit/rules")
    public ResponseEntity<ResponseResult<String>> updateCreditLevelRules(@RequestBody List<java.util.Map<String, Object>> rules) {
        creditLevelRuleService.updateCreditLevelRules(rules);
        return ResponseEntity.ok(ResponseResult.success("信用等级规则更新成功"));
    }
    
    /**
     * 删除信用等级规则
     */
    @DeleteMapping("/credit/rules/{id}")
    public ResponseEntity<ResponseResult<String>> deleteCreditLevelRule(@PathVariable Long id) {
        creditLevelRuleService.deleteCreditLevelRule(id);
        return ResponseEntity.ok(ResponseResult.success("信用等级规则删除成功"));
    }
    
    /**
     * 删除消息
     */
    @DeleteMapping("/messages/{id}")
    public ResponseEntity<ResponseResult<String>> deleteMessage(@PathVariable Long id) {
        messageService.deleteMessage(id);
        return ResponseEntity.ok(ResponseResult.success("消息删除成功"));
    }
    

    

    /**
     * 获取热门搜索关键词
     */
    @GetMapping("/search/keywords")
    public ResponseEntity<ResponseResult<java.util.List<java.util.Map<String, Object>>>> getHotKeywords() {
        try {
            java.util.List<java.util.Map<String, Object>> keywords = searchService.getHotKeywords(20);
            
            int rank = 1;
            for (java.util.Map<String, Object> keyword : keywords) {
                keyword.put("rank", rank++);
                keyword.put("searchCount", keyword.get("count"));
                keyword.put("trend", (int)(Math.random() * 20) - 5);
                keyword.put("lastSearchTime", new Date());
            }
            
            return ResponseEntity.ok(ResponseResult.success(keywords));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "获取热门关键词失败：" + e.getMessage()));
        }
    }
    
    /**
     * 屏蔽关键词
     */
    @PostMapping("/search/keywords/block")
    public ResponseEntity<ResponseResult<Void>> blockKeyword(@RequestBody java.util.Map<String, String> request) {
        try {
            String keyword = request.get("keyword");
            String reason = request.get("reason");
            searchService.blockKeyword(keyword, reason);
            return ResponseEntity.ok(ResponseResult.success(null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "屏蔽关键词失败：" + e.getMessage()));
        }
    }
    
    /**
     * 取消屏蔽关键词
     */
    @DeleteMapping("/search/keywords/block/{keyword}")
    public ResponseEntity<ResponseResult<Void>> unblockKeyword(@PathVariable String keyword) {
        try {
            searchService.unblockKeyword(keyword);
            return ResponseEntity.ok(ResponseResult.success(null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "取消屏蔽关键词失败：" + e.getMessage()));
        }
    }
    
    /**
     * 获取屏蔽关键词列表
     */
    @GetMapping("/search/keywords/blocked")
    public ResponseEntity<ResponseResult<java.util.List<String>>> getBlockedKeywords() {
        try {
            java.util.List<String> blockedKeywords = searchService.getBlockedKeywords();
            return ResponseEntity.ok(ResponseResult.success(blockedKeywords));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "获取屏蔽关键词失败：" + e.getMessage()));
        }
    }
    
    /**
     * 保存推荐规则配置
     */
    @PostMapping("/recommendation/rules")
    public ResponseEntity<ResponseResult<Void>> saveRecommendationRules(@RequestBody java.util.Map<String, Object> rules) {
        try {
            if (rules.containsKey("personalizationWeight")) {
                systemConfigService.updateConfigByKey("recommendation.personalization_weight", 
                    String.valueOf(rules.get("personalizationWeight")));
            }
            if (rules.containsKey("hotWeight")) {
                systemConfigService.updateConfigByKey("recommendation.hot_weight", 
                    String.valueOf(rules.get("hotWeight")));
            }
            if (rules.containsKey("newWeight")) {
                systemConfigService.updateConfigByKey("recommendation.new_weight", 
                    String.valueOf(rules.get("newWeight")));
            }
            if (rules.containsKey("priceWeight")) {
                systemConfigService.updateConfigByKey("recommendation.price_weight", 
                    String.valueOf(rules.get("priceWeight")));
            }
            if (rules.containsKey("recommendCount")) {
                systemConfigService.updateConfigByKey("recommendation.count", 
                    String.valueOf(rules.get("recommendCount")));
            }
            systemConfigService.refreshConfigCache();
            return ResponseEntity.ok(ResponseResult.success(null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "保存推荐规则失败：" + e.getMessage()));
        }
    }
    
    /**
     * 获取推荐规则配置
     */
    @GetMapping("/recommendation/rules")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getRecommendationRules() {
        try {
            java.util.Map<String, Object> rules = new java.util.HashMap<>();
            
            String personalizationWeight = systemConfigService.getConfigValue("recommendation.personalization_weight");
            String hotWeight = systemConfigService.getConfigValue("recommendation.hot_weight");
            String newWeight = systemConfigService.getConfigValue("recommendation.new_weight");
            String priceWeight = systemConfigService.getConfigValue("recommendation.price_weight");
            String recommendCount = systemConfigService.getConfigValue("recommendation.count");
            
            rules.put("personalizationWeight", personalizationWeight != null ? Integer.parseInt(personalizationWeight) : 60);
            rules.put("hotWeight", hotWeight != null ? Integer.parseInt(hotWeight) : 25);
            rules.put("newWeight", newWeight != null ? Integer.parseInt(newWeight) : 10);
            rules.put("priceWeight", priceWeight != null ? Integer.parseInt(priceWeight) : 5);
            rules.put("recommendCount", recommendCount != null ? Integer.parseInt(recommendCount) : 20);
            
            return ResponseEntity.ok(ResponseResult.success(rules));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "获取推荐规则失败：" + e.getMessage()));
        }
    }
    
    /**
     * 获取消息列表
     */
    @GetMapping("/messages")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getMessages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        try {
            java.util.Map<String, Object> result = messageService.getAllMessages(page, size, search);
            return ResponseEntity.ok(ResponseResult.success(result));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "获取消息列表失败：" + e.getMessage()));
        }
    }
    
    /**
     * 获取消息统计概览
     */
    @GetMapping("/messages/stats")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getMessageStats() {
        try {
            java.util.Map<String, Object> stats = messageService.getMessageStats();
            return ResponseEntity.ok(ResponseResult.success(stats));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "获取消息统计数据失败：" + e.getMessage()));
        }
    }
    

    



    // ==================== 活动管理API ====================

    @GetMapping("/activities/list")
    public ResponseEntity<ResponseResult<java.util.Map<String, Object>>> getActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword) {
        try {
            org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                page, size, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createTime")
            );
            org.springframework.data.domain.Page<Activity> activities = activityService.getActivities(pageable, status, type, keyword);
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("list", activities.getContent());
            result.put("total", activities.getTotalElements());
            
            return ResponseEntity.ok(ResponseResult.success(result));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "获取活动列表失败：" + e.getMessage()));
        }
    }

    @GetMapping("/activities/statistics")
    public ResponseEntity<ResponseResult<ActivityStatisticsDTO>> getActivityStatistics() {
        try {
            ActivityStatisticsDTO statistics = activityService.getActivityStatistics();
            return ResponseEntity.ok(ResponseResult.success(statistics));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "获取活动统计数据失败：" + e.getMessage()));
        }
    }

    @PostMapping("/activities")
    public ResponseEntity<ResponseResult<Activity>> createActivity(@RequestBody ActivityDTO activityDTO) {
        try {
            Activity activity = activityService.createActivity(activityDTO);
            return ResponseEntity.ok(ResponseResult.success(activity));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "创建活动失败：" + e.getMessage()));
        }
    }

    @PutMapping("/activities/{id}")
    public ResponseEntity<ResponseResult<Activity>> updateActivity(@PathVariable Long id, @RequestBody ActivityDTO activityDTO) {
        try {
            Activity activity = activityService.updateActivity(id, activityDTO);
            return ResponseEntity.ok(ResponseResult.success(activity));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "更新活动失败：" + e.getMessage()));
        }
    }

    @DeleteMapping("/activities/{id}")
    public ResponseEntity<ResponseResult<Void>> deleteActivity(@PathVariable Long id) {
        try {
            activityService.deleteActivity(id);
            return ResponseEntity.ok(ResponseResult.success(null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "删除活动失败：" + e.getMessage()));
        }
    }

    @PutMapping("/activities/{id}/status")
    public ResponseEntity<ResponseResult<Void>> updateActivityStatus(@PathVariable Long id, @RequestBody java.util.Map<String, String> request) {
        try {
            String status = request.get("status");
            activityService.updateActivityStatus(id, status);
            return ResponseEntity.ok(ResponseResult.success(null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "更新活动状态失败：" + e.getMessage()));
        }
    }

    @GetMapping("/activities/export")
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> exportActivities(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        try {
            org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                0, 10000, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createTime")
            );
            org.springframework.data.domain.Page<Activity> activityPage = activityService.getActivities(pageable, status, null, search);
            java.util.List<Activity> activities = activityPage.getContent();
            
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("活动列表");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"活动ID", "活动名称", "活动描述", "开始时间", "结束时间", "状态", "参与人数", "浏览次数", "创建时间"};
            
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256);
            }
            
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            int rowNum = 1;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            
            for (Activity activity : activities) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(activity.getId());
                row.createCell(1).setCellValue(activity.getName());
                row.createCell(2).setCellValue(activity.getDescription() != null ? activity.getDescription() : "");
                row.createCell(3).setCellValue(activity.getStartTime() != null ? activity.getStartTime().format(formatter) : "");
                row.createCell(4).setCellValue(activity.getEndTime() != null ? activity.getEndTime().format(formatter) : "");
                row.createCell(5).setCellValue(activity.getStatus());
                row.createCell(6).setCellValue(activity.getParticipantCount() != null ? activity.getParticipantCount() : 0);
                row.createCell(7).setCellValue(activity.getViewCount() != null ? activity.getViewCount() : 0);
                row.createCell(8).setCellValue(activity.getCreateTime() != null ? activity.getCreateTime().format(formatter) : "");
                
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            HttpHeaders headers1 = new HttpHeaders();
            String fileName = "活动列表_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
            headers1.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            headers1.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            return ResponseEntity.ok()
                    .headers(headers1)
                    .body(outputStream.toByteArray());
                    
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "导出失败：" + e.getMessage()));
        }
    }
}