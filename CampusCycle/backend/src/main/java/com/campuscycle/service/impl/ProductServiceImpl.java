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
import com.campuscycle.service.ProductService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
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
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 获取所有商品（分页）
     */
    @Override
    public PageResult<ProductDTO> getAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAll(pageable);
        return new PageResult<>(products.map(this::convertToDTO));
    }
    
    /**
     * 获取启用的商品（分页）
     */
    @Override
    public PageResult<ProductDTO> getEnabledProducts(Pageable pageable, Double minPrice, Double maxPrice) {
        Page<Product> products;
        if (minPrice != null && maxPrice != null) {
            products = productRepository.findByStatusAndPriceBetween(1, minPrice, maxPrice, pageable);
        } else if (minPrice != null) {
            products = productRepository.findByStatusAndPriceGreaterThanEqual(1, minPrice, pageable);
        } else if (maxPrice != null) {
            products = productRepository.findByStatusAndPriceLessThanEqual(1, maxPrice, pageable);
        } else {
            products = productRepository.findByStatus(1, pageable);
        }
        return new PageResult<>(products.map(this::convertToDTO));
    }
    
    /**
     * 根据状态获取商品（分页）
     */
    @Override
    public PageResult<ProductDTO> getProductsByStatus(Pageable pageable, Double minPrice, Double maxPrice, List<Integer> statusList) {
        Page<Product> products;
        
        // 根据需求，高级筛选不要有未审核，默认只返回可交易(1)和已售出(2)的商品
        List<Integer> actualStatusList = new ArrayList<>();
        
        // 处理状态列表
        if (statusList == null || statusList.isEmpty()) {
            // 默认返回可交易和已售出的商品
            actualStatusList.add(1);
            actualStatusList.add(2);
        } else {
            // 只包含可交易(1)和已售出(2)的商品
            if (statusList.contains(1)) {
                actualStatusList.add(1);
            }
            if (statusList.contains(2)) {
                actualStatusList.add(2);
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
        
        // 根据需求，高级筛选不要有未审核，默认只返回可交易(1)和已售出(2)的商品
        List<Integer> actualStatusList = new ArrayList<>();
        
        // 处理状态列表
        if (statusList == null || statusList.isEmpty()) {
            // 默认返回可交易和已售出的商品
            actualStatusList.add(1);
            actualStatusList.add(2);
        } else {
            // 只包含可交易(1)和已售出(2)的商品
            if (statusList.contains(1)) {
                actualStatusList.add(1);
            }
            if (statusList.contains(2)) {
                actualStatusList.add(2);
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
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        return convertToDTO(product);
    }
    
    /**
     * 创建商品
     */
    @Override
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
        if (productDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(productDTO.getCategoryId())
                    .orElseThrow(() -> new BusinessException("分类不存在"));
            product.setCategory(category);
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
        Page<Product> products = productRepository.searchByKeyword(keyword, pageable);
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
     * 保存图片文件
     * @param imageFile 图片文件
     * @return 保存的文件名
     * @throws IOException IO异常
     */

    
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
}