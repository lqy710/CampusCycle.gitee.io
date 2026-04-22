package com.campuscycle.controller;

import com.campuscycle.common.PageResult;
import com.campuscycle.common.ResponseResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.Category;
import com.campuscycle.entity.User;
import com.campuscycle.repository.CategoryRepository;
import com.campuscycle.service.AiDescriptionService;
import com.campuscycle.service.PricingService;
import com.campuscycle.service.ProductService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 商品控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;

    @Autowired
    private AiDescriptionService aiDescriptionService;

    @Autowired
    private PricingService pricingService;

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * AI商品识别结果 - 前端使用的格式
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductRecognitionResponse {
        private String title;
        private Long categoryId;
        private String newDegree;
        private Double price;
        private Double originalPrice;
        private String description;
    }
    
    /**
     * 获取所有商品（分页）
     */
    @GetMapping("/all")
    public ResponseResult<PageResult<ProductDTO>> getAllProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "latest") String sortBy) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        Sort sortOrder = createSortBy(sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);
        PageResult<ProductDTO> products = productService.getAllProducts(pageable);
        return ResponseResult.success(products);
    }
    
    /**
     * 获取商品（分页）
     */
    @GetMapping
    public ResponseResult<PageResult<ProductDTO>> getProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false, defaultValue = "latest") String sortBy,
            @RequestParam(required = false, name = "status") List<Integer> statusList) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        Sort sortOrder = createSortBy(sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);
        PageResult<ProductDTO> products = productService.getProductsByStatus(pageable, minPrice, maxPrice, statusList);
        return ResponseResult.success(products);
    }
    
    /**
     * 根据用户获取商品（分页）
     */
    @GetMapping("/user/{userId}")
    public ResponseResult<PageResult<ProductDTO>> getProductsByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "latest") String sortBy) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        Sort sortOrder = createSortBy(sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);
        PageResult<ProductDTO> products = productService.getProductsByUserId(userId, pageable);
        return ResponseResult.success(products);
    }
    
    /**
     * 获取当前登录用户的商品（分页）
     */
    @GetMapping("/user")
    public ResponseResult<PageResult<ProductDTO>> getCurrentUserProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "latest") String sortBy,
            @AuthenticationPrincipal User currentUser) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        Sort sortOrder = createSortBy(sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);
        PageResult<ProductDTO> products = productService.getProductsByUserId(currentUser.getId(), pageable);
        return ResponseResult.success(products);
    }
    
    /**
     * 根据ID获取商品
     */
    @GetMapping("/{id}")
    public ResponseResult<ProductDTO> getProductById(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        productService.incrementViewCount(id);
        return ResponseResult.success(product);
    }
    
    /**
     * 创建商品
     */
    @PostMapping
    public ResponseResult<ProductDTO> createProduct(
            @RequestParam(required = false) MultipartFile[] imageFiles,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam Long categoryId,
            @RequestParam String newDegree,
            @RequestParam(required = false) Double originalPrice,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long campusId,
            @AuthenticationPrincipal User currentUser) {
        
        // 检查当前用户是否为管理员，管理员禁止发布商品
        if ("ADMIN".equals(currentUser.getRole())) {
            return ResponseResult.error(403, "管理员禁止发布商品");
        }
        
        try {
            // 处理多张图片上传
            java.util.List<String> imagePaths = new java.util.ArrayList<>();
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
            productDTO.setNewDegree(newDegree);
            if (originalPrice != null) {
                productDTO.setOriginalPrice(originalPrice);
            }
            if (status != null) {
                productDTO.setStatus(status);
            }
            if (campusId != null) {
                productDTO.setCampusId(campusId);
            }
            productDTO.setImages(imagePaths);
            productDTO.setUserId(currentUser.getId());
            
            // 调用服务层创建商品
            ProductDTO createdProduct = productService.createProduct(productDTO);
            return ResponseResult.success(createdProduct);
        } catch (IOException e) {
            return ResponseResult.error(500, "文件上传失败：" + e.getMessage());
        } catch (Exception e) {
            return ResponseResult.error(500, "商品创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新商品
     */
    @PutMapping("/{id}")
    public ResponseResult<ProductDTO> updateProduct(
            @PathVariable Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Double price,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String newDegree,
            @RequestParam(required = false) Double originalPrice,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) MultipartFile[] imageFiles,
            @RequestParam(required = false, defaultValue = "false") Boolean deleteImage,
            @AuthenticationPrincipal User currentUser) {
        
        // 检查当前用户是否为管理员，管理员禁止编辑商品
        if ("ADMIN".equals(currentUser.getRole())) {
            return ResponseResult.error(403, "管理员禁止编辑商品");
        }
        
        try {
            // 构造 ProductDTO
            ProductDTO productDTO = new ProductDTO();
            productDTO.setName(name);
            productDTO.setDescription(description);
            productDTO.setPrice(price);
            productDTO.setCategoryId(categoryId);
            productDTO.setNewDegree(newDegree);
            if (originalPrice != null) {
                productDTO.setOriginalPrice(originalPrice);
            }
            productDTO.setStatus(status);
            
            // 处理多张图片上传
            java.util.List<String> imagePaths = new java.util.ArrayList<>();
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
                productDTO.setImages(imagePaths);
            }
            
            ProductDTO updatedProduct = productService.updateProduct(id, productDTO, null, deleteImage, currentUser.getId());
            return ResponseResult.success(updatedProduct);
        } catch (IOException e) {
            return ResponseResult.error(500, "文件上传失败：" + e.getMessage());
        } catch (Exception e) {
            return ResponseResult.error(500, "商品更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> deleteProduct(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        // 检查当前用户是否为管理员，管理员禁止删除商品
        if ("ADMIN".equals(currentUser.getRole())) {
            return ResponseResult.error(403, "管理员禁止删除商品");
        }
        
        productService.deleteProduct(id, currentUser.getId());
        return ResponseResult.success();
    }
    
    /**
     * 更新商品状态
     */
    @PutMapping("/{id}/status")
    public ResponseResult<Void> updateProductStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        productService.updateProductStatus(id, status);
        return ResponseResult.success();
    }
    
    /**
     * 搜索商品（分页）
     */
    @GetMapping("/search")
    public ResponseResult<PageResult<ProductDTO>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "latest") String sortBy) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        Sort sortOrder = createSortBy(sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);
        PageResult<ProductDTO> products = productService.searchProducts(keyword, pageable);
        return ResponseResult.success(products);
    }
    
    /**
     * 根据分类和关键词搜索商品（分页）
     */
    @GetMapping("/category/{categoryId}/search")
    public ResponseResult<PageResult<ProductDTO>> searchProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "latest") String sortBy) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        Sort sortOrder = createSortBy(sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);
        PageResult<ProductDTO> products = productService.searchProductsByCategory(categoryId, keyword, pageable);
        return ResponseResult.success(products);
    }
    
    /**
     * 根据分类获取商品（分页）
     */
    @GetMapping("/category/{categoryId}")
    public ResponseResult<PageResult<ProductDTO>> getProductsByCategoryId(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false, defaultValue = "latest") String sortBy,
            @RequestParam(required = false, name = "status") List<Integer> statusList) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        Sort sortOrder = createSortBy(sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);
        PageResult<ProductDTO> products = productService.getProductsByCategoryId(categoryId, pageable, minPrice, maxPrice, statusList);
        return ResponseResult.success(products);
    }
    
    /**
     * 多维度商品筛选（分页）
     */
    @GetMapping("/filter")
    public ResponseResult<PageResult<ProductDTO>> filterProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Long campusId,
            @RequestParam(required = false) String transactionMethod,
            @RequestParam(required = false) String newDegree,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String sellerType,
            @RequestParam(required = false, defaultValue = "latest") String sortBy,
            @RequestParam(required = false, name = "status") List<Integer> statusList) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        Sort sortOrder = createSortBy(sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);
        
        // 调用服务层执行多维度筛选
        PageResult<ProductDTO> products = productService.filterProducts(
                categoryId,
                minPrice,
                maxPrice,
                campusId,
                transactionMethod,
                newDegree,
                brand,
                sellerType,
                statusList,
                pageable
        );
        
        return ResponseResult.success(products);
    }
    
    /**
     * 创建排序规则
     */
    private Sort createSortBy(String sort) {
        switch (sort) {
            case "price_asc":
                return Sort.by("price").ascending();
            case "price_desc":
                return Sort.by("price").descending();
            case "latest":
            default:
                return Sort.by("createdAt").descending();
        }
    }
    
    /**
     * 识别商品图片
     * @param imageFile 商品图片文件
     * @param imageUrl 商品图片URL
     * @return 商品识别结果
     */
    @PostMapping("/recognize-image")
    public ResponseResult<ProductRecognitionResponse> recognizeProductImage(
            @RequestParam(required = false) MultipartFile imageFile,
            @RequestParam(required = false) String imageUrl) {
        try {
            byte[] imageBytes;
            
            if (imageFile != null && !imageFile.isEmpty()) {
                // 使用上传的图片文件
                imageBytes = imageFile.getBytes();
            } else if (imageUrl != null && !imageUrl.isEmpty()) {
                // 使用图片URL读取图片
                java.net.URL url = new java.net.URL(imageUrl.startsWith("http") ? imageUrl : "http://localhost:8083" + imageUrl);
                java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                try (java.io.InputStream inputStream = connection.getInputStream()) {
                    imageBytes = inputStream.readAllBytes();
                }
            } else {
                return ResponseResult.error(400, "必须提供图片文件或图片URL");
            }
            
            // 调用AI服务识别商品图片
            AiDescriptionService.ProductRecognitionResult recognitionResult = aiDescriptionService.recognizeProductImage(imageBytes);
            
            if (recognitionResult != null) {
                // 转换为前端需要的格式
                ProductRecognitionResponse response = new ProductRecognitionResponse();
                
                // 设置标题
                response.setTitle(recognitionResult.getName());
                
                // 根据分类名称查找分类ID
                if (recognitionResult.getCategory() != null) {
                    Category category = categoryRepository.findByName(recognitionResult.getCategory());
                    if (category != null) {
                        response.setCategoryId(category.getId());
                        log.info("找到分类: {} (ID: {})", recognitionResult.getCategory(), category.getId());
                    } else {
                        log.warn("未找到分类: {}, 尝试查找所有分类", recognitionResult.getCategory());
                        // 尝试查找所有分类，找到最接近的
                        List<Category> allCategories = categoryRepository.findAll();
                        for (Category cat : allCategories) {
                            if (recognitionResult.getCategory().contains(cat.getName()) || 
                                cat.getName().contains(recognitionResult.getCategory())) {
                                response.setCategoryId(cat.getId());
                                log.info("匹配到近似分类: {} (ID: {})", cat.getName(), cat.getId());
                                break;
                            }
                        }
                    }
                }
                
                // 设置默认的新旧程度
                response.setNewDegree("九成新");
                
                // 设置默认价格
                Random random = new Random();
                double basePrice = 50 + random.nextDouble() * 100; // 50-150元之间
                response.setPrice(Math.round(basePrice * 100.0) / 100.0); // 保留两位小数
                response.setOriginalPrice(Math.round(basePrice * 1.5 * 100.0) / 100.0); // 原价是售价的1.5倍
                
                // 设置默认描述
                response.setDescription(recognitionResult.getName() + "，九成新，学生自用，保养精心，性价比高，欢迎咨询。");
                
                log.info("AI识别结果: {}", response);
                return ResponseResult.success(response);
            } else {
                return ResponseResult.error(500, "商品识别失败");
            }
        } catch (IllegalStateException e) {
            log.error("AI功能已禁用: {}", e.getMessage());
            return ResponseResult.error(503, "AI功能已禁用");
        } catch (Exception e) {
            log.error("商品识别失败: {}", e.getMessage(), e);
            return ResponseResult.error(500, "商品识别失败：" + e.getMessage());
        }
    }
    
    /**
     * 生成商品描述
     * @param category 商品分类
     * @param condition 商品成色
     * @param basicDesc 商品基本描述
     * @return 生成的商品描述
     */
    @GetMapping("/generate-description")
    public ResponseResult<String> generateProductDescription(
            @RequestParam String category,
            @RequestParam String condition,
            @RequestParam String basicDesc) {
        try {
            String generatedDescription = aiDescriptionService.generate(category, condition, basicDesc);
            return ResponseResult.success(generatedDescription);
        } catch (IllegalStateException e) {
            log.error("AI功能已禁用: {}", e.getMessage());
            return ResponseResult.error(503, "AI功能已禁用");
        } catch (Exception e) {
            log.error("生成商品描述失败: {}", e.getMessage(), e);
            return ResponseResult.error(500, "生成商品描述失败：" + e.getMessage());
        }
    }

    /**
     * 获取商品推荐价格
     * @param id 商品ID
     * @return 推荐价格响应
     */
    @GetMapping("/{id}/price-suggestion")
    public ResponseResult<Map<String, Object>> getPriceSuggestion(@PathVariable Long id) {
        try {
            // 获取推荐价格和详细信息
            PricingService.PriceSuggestion suggestion = pricingService.suggestPriceWithDetails(id);

            // 构建响应数据
            Map<String, Object> response = new HashMap<>();
            response.put("suggestedPrice", suggestion.getSuggestedPrice());
            response.put("priceRangeMin", suggestion.getPriceRangeMin());
            response.put("priceRangeMax", suggestion.getPriceRangeMax());
            response.put("confidence", suggestion.getConfidence());
            response.put("factors", suggestion.getFactors());
            response.put("reason", suggestion.getReason());

            return ResponseResult.success(response);
        } catch (Exception e) {
            log.error("获取价格推荐失败: {}", e.getMessage(), e);
            return ResponseResult.error(500, "获取价格推荐失败：" + e.getMessage());
        }
    }
}