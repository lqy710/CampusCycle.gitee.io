package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.Category;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;
import com.campuscycle.repository.CategoryRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.TransactionRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.CampusService;
import com.campuscycle.service.ProductService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 商品服务层实现类
 */
@Service
@Transactional
public class ProductServiceImpl implements ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private CampusService campusService;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 获取所有商品（分页）
     */
    @Override
    public PageResult<ProductDTO> getAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAll(pageable);
        return new PageResult<>(products.map(this::convertToDTO));
    }
    
    /**
     * 根据状态获取商品（分页）
     */
    @Override
    public PageResult<ProductDTO> getProductsByStatus(Pageable pageable, Double minPrice, Double maxPrice, List<Integer> statusList) {
        Page<Product> products;
        
        // 状态：0-待审核 1-在售中 2-已预订 3-交易中 4-已售出 5-已下架 -1-审核拒绝
        List<Integer> actualStatusList = new ArrayList<>();
        
        // 处理状态列表
        if (statusList == null || statusList.isEmpty()) {
            // 默认返回在售中的商品
            actualStatusList.add(1);
        } else {
            // 允许的状态值：1-在售中 2-已预订 3-交易中 4-已售出
            if (statusList.contains(1)) {
                actualStatusList.add(1);
            }
            if (statusList.contains(2)) {
                actualStatusList.add(2);
            }
            if (statusList.contains(3)) {
                actualStatusList.add(3);
            }
            if (statusList.contains(4)) {
                actualStatusList.add(4);
            }
        }
        
        // 如果没有符合条件的状态，直接返回空结果
        if (actualStatusList.isEmpty()) {
            products = new org.springframework.data.domain.PageImpl<>(new ArrayList<>(), pageable, 0);
        } else {
            // 使用findByStatusIn方法查询符合条件的商品
            products = productRepository.findByStatusIn(actualStatusList, pageable);
            
            // 如果有价格过滤条件，在内存中进一步过滤
            if (minPrice != null || maxPrice != null) {
                List<Product> filteredProducts = new ArrayList<>();
                for (Product product : products.getContent()) {
                    Double price = product.getPrice();
                    boolean priceMatch = true;
                    if (minPrice != null) {
                        priceMatch &= price >= minPrice;
                    }
                    if (maxPrice != null) {
                        priceMatch &= price <= maxPrice;
                    }
                    if (priceMatch) {
                        filteredProducts.add(product);
                    }
                }
                // 创建新的Page对象，使用过滤后的列表和正确的总元素数
                products = new org.springframework.data.domain.PageImpl<>(filteredProducts, pageable, filteredProducts.size());
            }
        }
        
        return new PageResult<>(products.map(this::convertToDTO));
    }
    
    /**
     * 根据分类获取商品（分页）
     */
    @Override
    public PageResult<ProductDTO> getProductsByCategoryId(Long categoryId, Pageable pageable, Double minPrice, Double maxPrice, List<Integer> statusList) {
        Page<Product> products;
        
        // 状态：0-待审核 1-在售中 2-已预订 3-交易中 4-已售出 5-已下架 -1-审核拒绝
        List<Integer> actualStatusList = new ArrayList<>();
        
        // 处理状态列表
        if (statusList == null || statusList.isEmpty()) {
            // 默认返回在售中的商品
            actualStatusList.add(1);
        } else {
            // 允许的状态值：1-在售中 2-已预订 3-交易中 4-已售出
            if (statusList.contains(1)) {
                actualStatusList.add(1);
            }
            if (statusList.contains(2)) {
                actualStatusList.add(2);
            }
            if (statusList.contains(3)) {
                actualStatusList.add(3);
            }
            if (statusList.contains(4)) {
                actualStatusList.add(4);
            }
        }
        
        // 如果没有符合条件的状态，直接返回空结果
        if (actualStatusList.isEmpty()) {
            products = new org.springframework.data.domain.PageImpl<>(new ArrayList<>(), pageable, 0);
        } else {
            // 查询所有该分类下的商品
            products = productRepository.findByCategoryId(categoryId, pageable);
            
            // 过滤出符合状态条件的商品
            List<Product> filteredProducts = new ArrayList<>();
            for (Product product : products.getContent()) {
                if (actualStatusList.contains(product.getStatus())) {
                    // 如果有价格过滤条件，进一步过滤
                    boolean priceMatch = true;
                    if (minPrice != null) {
                        priceMatch &= product.getPrice() >= minPrice;
                    }
                    if (maxPrice != null) {
                        priceMatch &= product.getPrice() <= maxPrice;
                    }
                    if (priceMatch) {
                        filteredProducts.add(product);
                    }
                }
            }
            // 创建新的Page对象，使用过滤后的列表和正确的总元素数
            products = new org.springframework.data.domain.PageImpl<>(filteredProducts, pageable, filteredProducts.size());
        }
        
        return new PageResult<>(products.map(this::convertToDTO));
    }
    
    /**
     * 根据用户获取商品（分页）
     */
    @Override
    public PageResult<ProductDTO> getProductsByUserId(Long userId, Pageable pageable) {
        Page<Product> products = productRepository.findByUserId(userId, pageable);
        return new PageResult<>(products.map(this::convertToDTO));
    }
    
    /**
     * 根据ID获取商品
     */
    @Override
    @Cacheable(value = "products", key = "#id")
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        return convertToDTO(product);
    }
    
    /**
     * 创建商品
     */
    @Override
    @CacheEvict(value = "products", allEntries = true)
    public ProductDTO createProduct(ProductDTO productDTO) {
        // 检查分类是否存在
        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new BusinessException("分类不存在"));
        
        // 获取当前登录用户
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = null;
        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else {
            username = principal.toString();
        }
        
        // 根据用户名获取用户信息
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 创建商品
        Product product = new Product();
        BeanUtils.copyProperties(productDTO, product);
        product.setCategory(category);
        product.setUser(user);
        // 如果productDTO中已经设置了status，则使用该status，否则默认设置为待审核
        if (productDTO.getStatus() != null) {
            product.setStatus(productDTO.getStatus());
        } else {
            product.setStatus(0); // 设置默认状态为待审核
        }
        // 设置校区ID
        if (productDTO.getCampusId() != null) {
            product.setCampusId(productDTO.getCampusId());
        }
        product.setCreatedAt(new Date());
        product.setUpdatedAt(new Date());
        
        // 处理多张图片
        if (productDTO.getImages() != null && !productDTO.getImages().isEmpty()) {
            List<String> imageUrls = new ArrayList<>();
            for (String imageUrl : productDTO.getImages()) {
                imageUrls.add(imageUrl);
            }
            // 设置第一张图片为主图（保持兼容性）
            product.setImage(imageUrls.get(0));
            // 将所有图片转换为JSON存储
            try {
                product.setImages(objectMapper.writeValueAsString(imageUrls));
            } catch (Exception e) {
                throw new BusinessException("图片数据处理失败: " + e.getMessage());
            }
        }
        
        // 保存商品
        Product savedProduct = productRepository.save(product);
        
        return convertToDTO(savedProduct);
    }
    
    /**
     * 更新商品
     */
    @Override
    @CacheEvict(value = "products", allEntries = true)
    public ProductDTO updateProduct(Long id, ProductDTO productDTO, MultipartFile imageFile, Boolean deleteImage, Long userId) {
        // 获取商品
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 检查商品是否属于当前用户，userId为null表示管理员操作，跳过检查
        if (userId != null && !product.getUser().getId().equals(userId)) {
            throw new BusinessException("您没有权限编辑此商品");
        }
        
        // 更新商品属性
        if (productDTO.getName() != null) {
            product.setName(productDTO.getName());
        }
        if (productDTO.getDescription() != null) {
            product.setDescription(productDTO.getDescription());
        }
        if (productDTO.getPrice() != null) {
            product.setPrice(productDTO.getPrice());
        }
        if (productDTO.getOriginalPrice() != null) {
            product.setOriginalPrice(productDTO.getOriginalPrice());
        }
        if (productDTO.getStatus() != null) {
            product.setStatus(productDTO.getStatus());
        }
        if (productDTO.getNewDegree() != null && !productDTO.getNewDegree().trim().isEmpty()) {
            product.setNewDegree(productDTO.getNewDegree());
        }
        
        // 更新分类（如果提供了分类ID）
        if (productDTO.getCategoryId() != null && productDTO.getCategoryId() > 0) {
            try {
                Category category = categoryRepository.findById(productDTO.getCategoryId())
                        .orElseThrow(() -> new BusinessException("分类不存在"));
                product.setCategory(category);
            } catch (Exception e) {
                throw new BusinessException("更新分类失败: " + e.getMessage());
            }
        }
        
        // 处理多张图片更新
        if (productDTO.getImages() != null && !productDTO.getImages().isEmpty()) {
            List<String> imageUrls = productDTO.getImages();
            
            // 设置第一张图片为主图
            if (!imageUrls.isEmpty()) {
                product.setImage(imageUrls.get(0));
            }
            // 将所有图片转换为JSON存储
            try {
                product.setImages(objectMapper.writeValueAsString(imageUrls));
            } catch (Exception e) {
                throw new BusinessException("图片数据处理失败: " + e.getMessage());
            }
        } else if (deleteImage) {
            // 删除所有图片
            product.setImage(null);
            product.setImages(null);
        }
        
        product.setUpdatedAt(new Date());
        
        // 保存商品
        Product updatedProduct = productRepository.save(product);
        
        return convertToDTO(updatedProduct);
    }
    
    /**
     * 删除商品
     */
    @Override
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id, Long userId) {
        // 检查商品是否存在
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 检查商品是否属于当前用户，userId为null表示管理员操作，跳过检查
        if (userId != null && !product.getUser().getId().equals(userId)) {
            throw new BusinessException("您没有权限删除此商品");
        }
        
        // 删除相关的交易记录
        List<Transaction> transactions = transactionRepository.findByProduct(product);
        for (Transaction transaction : transactions) {
            transactionRepository.delete(transaction);
        }
        
        // 删除商品
        productRepository.delete(product);
    }
    
    /**
     * 更新商品状态
     */
    @Override
    @CacheEvict(value = "products", allEntries = true)
    public void updateProductStatus(Long id, Integer status) {
        // 检查商品是否存在
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 更新状态
        product.setStatus(status);
        product.setUpdatedAt(new Date());
        
        // 保存商品
        productRepository.save(product);
    }
    
    /**
     * 搜索商品（分页）
     */
    @Override
    public PageResult<ProductDTO> searchProducts(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new PageResult<>(Page.empty());
        }
        
        List<Integer> statusList = Arrays.asList(1, 2);
        List<Product> allProducts = productRepository.findByStatusIn(statusList);
        
        List<Product> filteredProducts = new ArrayList<>();
        for (Product product : allProducts) {
            if (product.getStatus() == 1 || product.getStatus() == 2) {
                boolean matches = false;
                
                if (product.getName() != null && product.getName().contains(keyword)) {
                    matches = true;
                }
                
                if (!matches && product.getDescription() != null && product.getDescription().contains(keyword)) {
                    matches = true;
                }
                
                if (!matches && product.getCategory() != null && product.getCategory().getName() != null) {
                    if (product.getCategory().getName().contains(keyword)) {
                        matches = true;
                    }
                }
                
                if (!matches && keyword.equals("手机")) {
                    if (product.getName() != null && (product.getName().contains("手机") || product.getName().contains("小米") || product.getName().contains("iPhone"))) {
                        matches = true;
                    }
                }
                
                if (!matches && keyword.equals("电脑")) {
                    if (product.getName() != null && (product.getName().contains("电脑") || product.getName().contains("笔记本") || product.getName().contains("MacBook"))) {
                        matches = true;
                    }
                }
                
                if (!matches && (keyword.equals("衣服") || keyword.equals("服装"))) {
                    if (product.getName() != null && (product.getName().contains("衣服") || product.getName().contains("服装") || product.getName().contains("T恤") || product.getName().contains("衬衫") || product.getName().contains("裤子") || product.getName().contains("裙子") || product.getName().contains("外套") || product.getName().contains("卫衣") || product.getName().contains("毛衣"))) {
                        matches = true;
                    }
                }
                
                if (!matches && keyword.equals("鞋子")) {
                    if (product.getName() != null && (product.getName().contains("鞋子") || product.getName().contains("鞋") || product.getName().contains("运动鞋") || product.getName().contains("皮鞋") || product.getName().contains("球鞋"))) {
                        matches = true;
                    }
                }
                
                if (!matches && keyword.equals("包包")) {
                    if (product.getName() != null && (product.getName().contains("包包") || product.getName().contains("包") || product.getName().contains("背包") || product.getName().contains("双肩包") || product.getName().contains("手提包"))) {
                        matches = true;
                    }
                }
                
                if (!matches && (keyword.equals("平板") || keyword.equals("平板电脑"))) {
                    if (product.getName() != null && (product.getName().contains("平板") || product.getName().contains("iPad") || product.getName().contains("平板电脑"))) {
                        matches = true;
                    }
                }
                
                if (!matches && keyword.equals("耳机")) {
                    if (product.getName() != null && (product.getName().contains("耳机") || product.getName().contains("耳麦") || product.getName().contains("耳塞") || product.getName().contains("蓝牙耳机"))) {
                        matches = true;
                    }
                }
                
                if (!matches && keyword.equals("相机")) {
                    if (product.getName() != null && (product.getName().contains("相机") || product.getName().contains("单反") || product.getName().contains("微单") || product.getName().contains("数码相机"))) {
                        matches = true;
                    }
                }
                
                if (!matches && (keyword.equals("图书") || keyword.equals("书籍"))) {
                    if (product.getName() != null && (product.getName().contains("图书") || product.getName().contains("书籍") || product.getName().contains("书") || product.getName().contains("教材") || product.getName().contains("教辅") || product.getName().contains("小说") || product.getName().contains("杂志"))) {
                        matches = true;
                    }
                }
                
                if (!matches && (keyword.equals("运动") || keyword.equals("健身"))) {
                    if (product.getName() != null && (product.getName().contains("运动") || product.getName().contains("健身") || product.getName().contains("器材") || product.getName().contains("哑铃") || product.getName().contains("跑步机") || product.getName().contains("瑜伽"))) {
                        matches = true;
                    }
                }
                
                if (!matches && (keyword.equals("家居") || keyword.equals("家具"))) {
                    if (product.getName() != null && (product.getName().contains("家居") || product.getName().contains("家具") || product.getName().contains("桌子") || product.getName().contains("椅子") || product.getName().contains("床") || product.getName().contains("沙发"))) {
                        matches = true;
                    }
                }
                
                if (!matches && (keyword.equals("美妆") || keyword.equals("化妆品") || keyword.equals("护肤"))) {
                    if (product.getName() != null && (product.getName().contains("美妆") || product.getName().contains("化妆品") || product.getName().contains("护肤") || product.getName().contains("口红") || product.getName().contains("面膜") || product.getName().contains("粉底") || product.getName().contains("爽肤水"))) {
                        matches = true;
                    }
                }
                
                if (matches) {
                    filteredProducts.add(product);
                }
            }
        }
        
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filteredProducts.size());
        List<Product> pageContent = start < filteredProducts.size() ? filteredProducts.subList(start, end) : new ArrayList<>();
        Page<Product> products = new org.springframework.data.domain.PageImpl<>(pageContent, pageable, filteredProducts.size());
        
        return new PageResult<>(products.map(this::convertToDTO));
    }
    
    /**
     * 根据分类和关键词搜索商品（分页）
     */
    @Override
    public PageResult<ProductDTO> searchProductsByCategory(Long categoryId, String keyword, Pageable pageable) {
        Page<Product> products = productRepository.searchByCategoryAndKeyword(categoryId, keyword, pageable);
        return new PageResult<>(products.map(this::convertToDTO));
    }
    
    /**
     * 多维度商品筛选（分页）
     */
    @Override
    public PageResult<ProductDTO> filterProducts(
            Long categoryId,
            Double minPrice,
            Double maxPrice,
            Long campusId,
            String transactionMethod,
            String newDegree,
            String brand,
            String sellerType,
            List<Integer> statusList,
            Pageable pageable) {
        
        // 构建动态查询条件
        org.springframework.data.jpa.domain.Specification<Product> spec = (root, query, criteriaBuilder) -> {
            java.util.List<jakarta.persistence.criteria.Predicate> predicates = new java.util.ArrayList<>();
            
            // 状态筛选
            if (statusList != null && !statusList.isEmpty()) {
                predicates.add(root.get("status").in(statusList));
            } else {
                // 默认返回可交易和已售出的商品
                predicates.add(root.get("status").in(java.util.Arrays.asList(1, 2)));
            }
            
            // 分类筛选
            if (categoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }
            
            // 价格区间筛选
            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            
            // 校区筛选
            if (campusId != null) {
                predicates.add(criteriaBuilder.equal(root.get("campusId"), campusId));
            }
            
            // 交易方式筛选
            if (transactionMethod != null && !transactionMethod.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("transactionMethod"), transactionMethod));
            }
            
            // 商品成色筛选
            if (newDegree != null && !newDegree.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("newDegree"), newDegree));
            }
            
            // 品牌筛选
            if (brand != null && !brand.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("brand"), brand));
            }
            
            // 卖家类型筛选
            if (sellerType != null && !sellerType.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("sellerType"), sellerType));
            }
            
            return criteriaBuilder.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        
        // 执行查询
        Page<Product> products = productRepository.findAll(spec, pageable);
        return new PageResult<>(products.map(this::convertToDTO));
    }
    
    /**
     * 获取待审核的商品（管理员功能）
     */
    @Override
    public java.util.List<ProductDTO> getPendingProducts() {
        List<Product> products = productRepository.findByStatus(0); // 0表示待审核状态
        return products.stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 审核通过商品（管理员功能）
     */
    @Override
    public void approveProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        product.setStatus(1); // 1表示审核通过状态
        product.setUpdatedAt(new Date());
        
        productRepository.save(product);
    }
    
    /**
     * 拒绝商品（管理员功能）
     */
    @Override
    public void rejectProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        product.setStatus(-1); // -1表示拒绝状态
        product.setUpdatedAt(new Date());
        
        productRepository.save(product);
    }
    
    /**
     * 获取已通过的商品（管理员功能）
     */
    @Override
    public java.util.List<ProductDTO> getApprovedProducts() {
        List<Product> products = productRepository.findByStatus(1); // 1表示已通过状态
        return products.stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取已拒绝的商品（管理员功能）
     */
    @Override
    public java.util.List<ProductDTO> getRejectedProducts() {
        List<Product> products = productRepository.findByStatus(-1); // -1表示已拒绝状态
        return products.stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取所有商品（管理员功能）
     */
    @Override
    public java.util.List<ProductDTO> getAllProducts() {
        List<Product> products = productRepository.findAll(); // 获取所有商品
        return products.stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 将Product实体转换为ProductDTO
     */
    @Override
    public ProductDTO convertToDTO(Product product) {
        ProductDTO productDTO = new ProductDTO();
        BeanUtils.copyProperties(product, productDTO);
        
        // 设置分类信息
        if (product.getCategory() != null) {
            productDTO.setCategoryId(product.getCategory().getId());
            productDTO.setCategoryName(product.getCategory().getName());
        }
        
        // 设置用户信息
        if (product.getUser() != null) {
            productDTO.setUserId(product.getUser().getId());
            productDTO.setUserName(product.getUser().getUsername());
            productDTO.setUserAvatar(product.getUser().getAvatar());
        }
        
        // 设置校区信息
        if (product.getCampusId() != null) {
            productDTO.setCampusId(product.getCampusId());
            // 获取校区名称
            try {
                com.campuscycle.entity.Campus campus = campusService.getCampusById(product.getCampusId());
                if (campus != null) {
                    productDTO.setCampusName(campus.getName());
                }
            } catch (Exception e) {
                // 忽略异常，保持系统稳定
            }
        }
        
        // 设置交易方式
        productDTO.setTransactionMethod(product.getTransactionMethod());
        
        // 设置品牌
        productDTO.setBrand(product.getBrand());
        
        // 设置卖家类型
        productDTO.setSellerType(product.getSellerType());
        
        // 设置浏览量
        productDTO.setViewCount(product.getViewCount() != null ? product.getViewCount() : 0);
        
        // 设置预订相关信息
        productDTO.setReservedBy(product.getReservedBy());
        productDTO.setReservedAt(product.getReservedAt());
        productDTO.setReservedUntil(product.getReservedUntil());
        productDTO.setSoldTo(product.getSoldTo());
        productDTO.setSoldAt(product.getSoldAt());
        
        // 如果有预订用户，获取预订用户名
        if (product.getReservedBy() != null) {
            try {
                User reservedUser = userRepository.findById(product.getReservedBy()).orElse(null);
                if (reservedUser != null) {
                    productDTO.setReservedByUsername(reservedUser.getUsername());
                }
            } catch (Exception e) {
                // 忽略异常
            }
        }
        
        // 处理多张图片
        List<String> imageList = new ArrayList<>();
        boolean hasValidImages = false;
        
        // 首先尝试解析images字段
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            try {
                imageList = objectMapper.readValue(product.getImages(), new TypeReference<List<String>>() {});
                hasValidImages = !imageList.isEmpty();
            } catch (Exception e) {
                // 解析失败，清空列表
                imageList.clear();
            }
        }
        
        // 如果images字段无效，尝试使用image字段
        if (!hasValidImages && product.getImage() != null) {
            imageList.clear();
            imageList.add(product.getImage());
            hasValidImages = true;
        }
        
        productDTO.setImages(imageList);
        
        return productDTO;
    }
    
    /**
     * 获取商品统计数据（管理员功能）
     */
    @Override
    public java.util.Map<String, Object> getProductStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        // 总商品数
        long totalProducts = productRepository.count();
        stats.put("totalProducts", totalProducts);
        
        // 获取所有商品
        List<Product> allProducts = productRepository.findAll();
        
        // 今日新增商品数
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);
        calendar.set(java.util.Calendar.MILLISECOND, 0);
        Date today = calendar.getTime();
        
        long todayNewProducts = 0;
        long pendingProducts = 0;
        long approvedProducts = 0;
        long rejectedProducts = 0;
        
        for (Product product : allProducts) {
            // 计算今日新增商品
            if (product.getCreatedAt().after(today)) {
                todayNewProducts++;
            }
            
            // 计算不同状态的商品数量
            switch (product.getStatus()) {
                case 0:
                    pendingProducts++;
                    break;
                case 1:
                    approvedProducts++;
                    break;
                case -1:
                    rejectedProducts++;
                    break;
            }
        }
        
        stats.put("todayNewProducts", todayNewProducts);
        stats.put("pendingProducts", pendingProducts);
        stats.put("approvedProducts", approvedProducts);
        stats.put("rejectedProducts", rejectedProducts);
        
        return stats;
    }
    
    /**
     * 获取最近发布的商品（管理员功能）
     */
    @Override
    public List<Product> getRecentProducts(int limit) {
        List<Product> allProducts = productRepository.findAll();
        // 按创建时间倒序排序
        allProducts.sort((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()));
        // 限制返回数量
        return allProducts.stream().limit(limit).collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 根据用户ID获取商品列表
     */
    @Override
    public List<Product> getProductsByUserId(Long userId) {
        List<Product> allProducts = productRepository.findAll();
        // 筛选出指定用户的商品并按创建时间倒序排序
        return allProducts.stream()
                .filter(product -> product.getUser() != null && product.getUser().getId().equals(userId))
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取商品历史数据（管理员功能）
     */
    @Override
    public java.util.Map<String, Object> getProductHistory(int days) {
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
            
            int count = productRepository.countByCreatedAtBetween(startDate, endDate);
            dates.add((calendar.get(java.util.Calendar.MONTH) + 1) + "/" + calendar.get(java.util.Calendar.DAY_OF_MONTH));
            counts.add(count);
        }
        
        result.put("dates", dates);
        result.put("counts", counts);
        
        return result;
    }
    
    /**
     * 批量审核通过商品
     */
    @Override
    public void batchApproveProducts(List<Long> productIds) {
        for (Long productId : productIds) {
            approveProduct(productId);
        }
    }
    
    /**
     * 批量拒绝商品
     */
    @Override
    public void batchRejectProducts(List<Long> productIds) {
        for (Long productId : productIds) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new BusinessException("商品不存在"));
            product.setStatus(-1); // -1表示拒绝状态
            product.setUpdatedAt(new Date());
            productRepository.save(product);
        }
    }
    
    /**
     * 批量更新商品状态
     */
    @Override
    public void batchDeleteProducts(List<Long> productIds) {
        for (Long productId : productIds) {
            deleteProduct(productId, null); // null表示管理员操作，跳过权限检查
        }
    }
    
    /**
     * 批量更新商品状态
     */
    @Override
    public void batchUpdateProductStatus(List<Long> productIds, int status) {
        for (Long productId : productIds) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new BusinessException("商品不存在"));
            product.setStatus(status);
            product.setUpdatedAt(new Date());
            productRepository.save(product);
        }
    }
    
    /**
     * 设置商品推荐状态
     */
    @Override
    public void setProductFeatured(Long productId, Integer isFeatured) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        product.setIsFeatured(isFeatured);
        product.setUpdatedAt(new Date());
        productRepository.save(product);
    }
    
    /**
     * 批量设置商品推荐状态
     */
    @Override
    public void batchSetProductFeatured(List<Long> productIds, Integer isFeatured) {
        for (Long productId : productIds) {
            Product product = productRepository.findById(productId).orElse(null);
            if (product != null) {
                product.setIsFeatured(isFeatured);
                product.setUpdatedAt(new Date());
                productRepository.save(product);
            }
        }
    }

    @Override
    public void incrementViewCount(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            int currentCount = product.getViewCount() != null ? product.getViewCount() : 0;
            product.setViewCount(currentCount + 1);
            productRepository.save(product);
        }
    }
}