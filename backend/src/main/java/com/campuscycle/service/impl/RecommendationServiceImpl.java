package com.campuscycle.service.impl;

import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.User;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.service.ProductService;
import com.campuscycle.service.RecommendationService;
import com.campuscycle.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 推荐系统服务层实现类
 */
@Service
public class RecommendationServiceImpl implements RecommendationService {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private SystemConfigService systemConfigService;
    
    /**
     * 获取首页推荐商品
     */
    @Override
    public PageResult<ProductDTO> getHomeRecommendations(Pageable pageable, User user) {
        if (user != null) {
            // 对登录用户，使用个性化推荐
            return getPersonalizedRecommendations(pageable, user);
        } else {
            // 对未登录用户，使用热门商品推荐
            return getHotProductsRecommendations(pageable);
        }
    }
    
    /**
     * 获取相关商品推荐
     */
    @Override
    public List<ProductDTO> getRelatedRecommendations(Long productId, int limit, User user) {
        List<ProductDTO> relatedProducts = new ArrayList<>();
        
        // 1. 获取当前商品信息
        Product currentProduct = productRepository.findById(productId).orElse(null);
        if (currentProduct == null) {
            // 如果商品不存在，返回热门商品
            return getHotProductsList(limit);
        }
        
        // 2. 基于分类推荐
        if (currentProduct.getCategory() != null) {
            List<Product> categoryProducts = productRepository.findByCategoryIdAndIdNotOrderByCreatedAtDesc(
                    currentProduct.getCategory().getId(), productId, Pageable.ofSize(limit)
            );
            for (Product product : categoryProducts) {
                relatedProducts.add(productService.convertToDTO(product));
            }
        }
        
        // 3. 如果推荐不足，使用热门商品补充
        if (relatedProducts.size() < limit) {
            List<ProductDTO> hotProducts = getHotProductsList(limit - relatedProducts.size());
            for (ProductDTO hotProduct : hotProducts) {
                if (!hotProduct.getId().equals(productId)) {
                    relatedProducts.add(hotProduct);
                    if (relatedProducts.size() >= limit) {
                        break;
                    }
                }
            }
        }
        
        return relatedProducts;
    }
    
    /**
     * 获取猜你喜欢商品
     */
    @Override
    public PageResult<ProductDTO> getRecommendedForYou(Pageable pageable, User user) {
        if (user != null) {
            // 对登录用户，使用个性化推荐
            return getPersonalizedRecommendations(pageable, user);
        } else {
            // 对未登录用户，使用热门商品推荐
            return getHotProductsRecommendations(pageable);
        }
    }
    
    /**
     * 获取个性化推荐商品
     */
    private PageResult<ProductDTO> getPersonalizedRecommendations(Pageable pageable, User user) {
        int personalizationWeight = getConfigValue("recommendation.personalization_weight", 60);
        int hotWeight = getConfigValue("recommendation.hot_weight", 25);
        int newWeight = getConfigValue("recommendation.new_weight", 10);
        int recommendCount = getConfigValue("recommendation.count", 20);
        
        int totalWeight = personalizationWeight + hotWeight + newWeight;
        if (totalWeight == 0) totalWeight = 1;
        
        int personalizedCount = (int) Math.ceil((double) personalizationWeight / totalWeight * recommendCount);
        int hotCount = (int) Math.ceil((double) hotWeight / totalWeight * recommendCount);
        int newCount = recommendCount - personalizedCount - hotCount;
        
        List<ProductDTO> recommendations = new ArrayList<>();
        
        List<ProductDTO> hotProducts = getHotProductsList(hotCount);
        recommendations.addAll(hotProducts);
        
        List<ProductDTO> newProducts = getNewProductsList(newCount);
        for (ProductDTO newProduct : newProducts) {
            if (recommendations.stream().noneMatch(p -> p.getId().equals(newProduct.getId()))) {
                recommendations.add(newProduct);
            }
        }
        
        List<ProductDTO> randomProducts = getRandomProductsList(personalizedCount);
        for (ProductDTO randomProduct : randomProducts) {
            if (recommendations.stream().noneMatch(p -> p.getId().equals(randomProduct.getId()))) {
                recommendations.add(randomProduct);
            }
        }
        
        recommendations = recommendations.stream()
                .limit(recommendCount)
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), recommendations.size());
        if (start >= recommendations.size()) {
            start = 0;
            end = 0;
        }
        List<ProductDTO> pageContent = start < end ? recommendations.subList(start, end) : new ArrayList<>();
        
        int pages = (int) Math.ceil((double) recommendations.size() / pageable.getPageSize());
        return new PageResult<>(recommendations.size(), pages, pageable.getPageNumber() + 1, pageable.getPageSize(), pageContent);
    }
    
    /**
     * 获取配置值
     */
    private int getConfigValue(String key, int defaultValue) {
        try {
            String value = systemConfigService.getConfigValue(key);
            if (value != null && !value.isEmpty()) {
                return Integer.parseInt(value);
            }
        } catch (Exception e) {
        }
        return defaultValue;
    }
    
    /**
     * 获取热门商品推荐
     */
    private PageResult<ProductDTO> getHotProductsRecommendations(Pageable pageable) {
        List<ProductDTO> hotProducts = getHotProductsList((int) pageable.getOffset() + pageable.getPageSize());
        
        // 分页处理
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), hotProducts.size());
        List<ProductDTO> pageContent = hotProducts.subList(start, end);
        
        int pages = (int) Math.ceil((double) hotProducts.size() / pageable.getPageSize());
        return new PageResult<>(hotProducts.size(), pages, pageable.getPageNumber() + 1, pageable.getPageSize(), pageContent);
    }
    
    /**
     * 获取热门商品列表
     */
    private List<ProductDTO> getHotProductsList(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Product> hotProducts = productRepository.findAll(pageable).getContent();
        
        List<ProductDTO> hotProductDTOs = new ArrayList<>();
        for (Product product : hotProducts) {
            hotProductDTOs.add(productService.convertToDTO(product));
        }
        
        return hotProductDTOs;
    }
    
    /**
     * 获取新品列表
     */
    private List<ProductDTO> getNewProductsList(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Product> newProducts = productRepository.findAll(pageable).getContent();
        
        List<ProductDTO> newProductDTOs = new ArrayList<>();
        for (Product product : newProducts) {
            newProductDTOs.add(productService.convertToDTO(product));
        }
        
        return newProductDTOs;
    }
    
    /**
     * 获取随机商品列表
     */
    private List<ProductDTO> getRandomProductsList(int limit) {
        List<Product> allProducts = productRepository.findAll();
        
        // 随机排序
        java.util.Collections.shuffle(allProducts);
        
        // 取前limit个
        List<Product> randomProducts = allProducts.stream()
                .limit(limit)
                .collect(Collectors.toList());
        
        List<ProductDTO> randomProductDTOs = new ArrayList<>();
        for (Product product : randomProducts) {
            randomProductDTOs.add(productService.convertToDTO(product));
        }
        
        return randomProductDTOs;
    }
}
