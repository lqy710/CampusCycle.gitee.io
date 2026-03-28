package com.campuscycle.service.impl;

import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.Favorite;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;
import com.campuscycle.repository.FavoriteRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.SearchHistoryRepository;
import com.campuscycle.repository.TransactionRepository;
import com.campuscycle.service.ProductService;
import com.campuscycle.service.RecommendationService;
import com.campuscycle.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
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
    
    @Autowired
    private SearchHistoryRepository searchHistoryRepository;
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    /**
     * 获取首页推荐商品
     */
    @Override
    public PageResult<ProductDTO> getHomeRecommendations(Pageable pageable, User user) {
        if (user != null) {
            return getPersonalizedRecommendations(pageable, user);
        } else {
            return getHotProductsRecommendations(pageable);
        }
    }
    
    /**
     * 获取相关商品推荐
     */
    @Override
    public List<ProductDTO> getRelatedRecommendations(Long productId, int limit, User user) {
        return getSimilarProducts(productId, limit);
    }
    
    /**
     * 获取猜你喜欢商品
     */
    @Override
    public PageResult<ProductDTO> getRecommendedForYou(Pageable pageable, User user) {
        if (user != null) {
            return getPersonalizedRecommendations(pageable, user);
        } else {
            return getHotProductsRecommendations(pageable);
        }
    }
    
    /**
     * 获取个性化推荐（综合推荐）
     */
    @Override
    public List<ProductDTO> getPersonalizedRecommendations(Long userId, int limit) {
        List<ProductDTO> recommendations = new ArrayList<>();
        Set<Long> addedProductIds = new HashSet<>();
        
        int viewBasedLimit = limit / 3;
        int favoriteBasedLimit = limit / 3;
        int purchaseBasedLimit = limit - viewBasedLimit - favoriteBasedLimit;
        
        List<ProductDTO> viewBased = getRecommendationsByViewHistory(userId, viewBasedLimit);
        for (ProductDTO dto : viewBased) {
            if (!addedProductIds.contains(dto.getId())) {
                recommendations.add(dto);
                addedProductIds.add(dto.getId());
            }
        }
        
        List<ProductDTO> favoriteBased = getRecommendationsByFavoriteHistory(userId, favoriteBasedLimit);
        for (ProductDTO dto : favoriteBased) {
            if (!addedProductIds.contains(dto.getId())) {
                recommendations.add(dto);
                addedProductIds.add(dto.getId());
            }
        }
        
        List<ProductDTO> purchaseBased = getRecommendationsByPurchaseHistory(userId, purchaseBasedLimit);
        for (ProductDTO dto : purchaseBased) {
            if (!addedProductIds.contains(dto.getId())) {
                recommendations.add(dto);
                addedProductIds.add(dto.getId());
            }
        }
        
        if (recommendations.size() < limit) {
            List<ProductDTO> hotProducts = getHotRecommendations(limit - recommendations.size());
            for (ProductDTO dto : hotProducts) {
                if (!addedProductIds.contains(dto.getId())) {
                    recommendations.add(dto);
                    addedProductIds.add(dto.getId());
                }
            }
        }
        
        return recommendations.stream().limit(limit).collect(Collectors.toList());
    }
    
    /**
     * 获取个性化推荐（分页版本）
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
        Set<Long> addedProductIds = new HashSet<>();
        
        if (user != null) {
            List<ProductDTO> personalized = getPersonalizedRecommendations(user.getId(), personalizedCount);
            for (ProductDTO dto : personalized) {
                if (!addedProductIds.contains(dto.getId())) {
                    recommendations.add(dto);
                    addedProductIds.add(dto.getId());
                }
            }
        }
        
        List<ProductDTO> hotProducts = getHotProductsList(hotCount);
        for (ProductDTO dto : hotProducts) {
            if (!addedProductIds.contains(dto.getId())) {
                recommendations.add(dto);
                addedProductIds.add(dto.getId());
            }
        }
        
        List<ProductDTO> newProducts = getNewProductsList(newCount);
        for (ProductDTO dto : newProducts) {
            if (!addedProductIds.contains(dto.getId())) {
                recommendations.add(dto);
                addedProductIds.add(dto.getId());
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
     * 基于浏览历史的推荐
     */
    @Override
    public List<ProductDTO> getRecommendationsByViewHistory(Long userId, int limit) {
        List<Object[]> categoryResults = searchHistoryRepository.findTopCategoriesByUserId(userId, PageRequest.of(0, 5));
        
        if (categoryResults == null || categoryResults.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Long> categoryIds = new ArrayList<>();
        for (Object[] result : categoryResults) {
            if (result[0] != null) {
                categoryIds.add(((Number) result[0]).longValue());
            }
        }
        
        if (categoryIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Product> products = productRepository.findByCategoryIdInAndStatusOrderByViewCountDesc(
                categoryIds, 1, PageRequest.of(0, limit));
        
        return products.stream()
                .map(productService::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 基于收藏历史的推荐
     */
    @Override
    public List<ProductDTO> getRecommendationsByFavoriteHistory(Long userId, int limit) {
        List<Favorite> favorites = favoriteRepository.findByUserId(userId);
        
        if (favorites == null || favorites.isEmpty()) {
            return Collections.emptyList();
        }
        
        Map<Long, Integer> categoryCount = new HashMap<>();
        for (Favorite favorite : favorites) {
            Product product = favorite.getProduct();
            if (product != null && product.getCategory() != null) {
                Long categoryId = product.getCategory().getId();
                categoryCount.merge(categoryId, 1, Integer::sum);
            }
        }
        
        List<Long> topCategoryIds = categoryCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        if (topCategoryIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Long> favoriteProductIds = favorites.stream()
                .map(Favorite::getProductId)
                .collect(Collectors.toList());
        
        List<Product> products = productRepository.findByCategoryIdInAndStatusAndIdNotInOrderByCreatedAtDesc(
                topCategoryIds, 1, favoriteProductIds, PageRequest.of(0, limit));
        
        return products.stream()
                .map(productService::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 基于购买历史的推荐
     */
    @Override
    public List<ProductDTO> getRecommendationsByPurchaseHistory(Long userId, int limit) {
        List<Transaction> transactions = transactionRepository.findByBuyerIdWithProduct(userId);
        
        if (transactions == null || transactions.isEmpty()) {
            return Collections.emptyList();
        }
        
        Map<Long, Integer> categoryCount = new HashMap<>();
        for (Transaction transaction : transactions) {
            Product product = transaction.getProduct();
            if (product != null && product.getCategory() != null) {
                Long categoryId = product.getCategory().getId();
                categoryCount.merge(categoryId, 1, Integer::sum);
            }
        }
        
        List<Long> topCategoryIds = categoryCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        if (topCategoryIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Long> purchasedProductIds = transactions.stream()
                .map(t -> t.getProduct().getId())
                .collect(Collectors.toList());
        
        List<Product> products = productRepository.findByCategoryIdInAndStatusAndIdNotInOrderByCreatedAtDesc(
                topCategoryIds, 1, purchasedProductIds, PageRequest.of(0, limit));
        
        return products.stream()
                .map(productService::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取热门商品推荐
     */
    @Override
    public List<ProductDTO> getHotRecommendations(int limit) {
        List<Product> products = productRepository.findByStatusOrderByViewCountDesc(1, PageRequest.of(0, limit));
        
        return products.stream()
                .map(productService::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取新品推荐
     */
    @Override
    public List<ProductDTO> getNewArrivals(int limit) {
        List<Product> products = productRepository.findByStatusOrderByCreatedAtDesc(1, PageRequest.of(0, limit));
        
        return products.stream()
                .map(productService::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取相似商品推荐
     */
    @Override
    public List<ProductDTO> getSimilarProducts(Long productId, int limit) {
        Product product = productRepository.findById(productId).orElse(null);
        
        if (product == null) {
            return getHotRecommendations(limit);
        }
        
        List<ProductDTO> similarProducts = new ArrayList<>();
        Set<Long> addedIds = new HashSet<>();
        addedIds.add(productId);
        
        if (product.getCategory() != null) {
            List<Product> categoryProducts = productRepository.findByCategoryIdAndStatusAndIdNotOrderByViewCountDesc(
                    product.getCategory().getId(), 1, productId, PageRequest.of(0, limit));
            
            for (Product p : categoryProducts) {
                if (!addedIds.contains(p.getId())) {
                    similarProducts.add(productService.convertToDTO(p));
                    addedIds.add(p.getId());
                }
            }
        }
        
        if (similarProducts.size() < limit && product.getPrice() != null) {
            double minPrice = product.getPrice() * 0.7;
            double maxPrice = product.getPrice() * 1.3;
            
            List<Product> priceSimilarProducts = productRepository.findByStatusAndPriceBetweenAndIdNot(
                    1, minPrice, maxPrice, productId, PageRequest.of(0, limit - similarProducts.size()));
            
            for (Product p : priceSimilarProducts) {
                if (!addedIds.contains(p.getId())) {
                    similarProducts.add(productService.convertToDTO(p));
                    addedIds.add(p.getId());
                }
            }
        }
        
        if (similarProducts.size() < limit) {
            List<ProductDTO> hotProducts = getHotRecommendations(limit - similarProducts.size());
            for (ProductDTO dto : hotProducts) {
                if (!addedIds.contains(dto.getId())) {
                    similarProducts.add(dto);
                    addedIds.add(dto.getId());
                }
            }
        }
        
        return similarProducts.stream().limit(limit).collect(Collectors.toList());
    }
    
    /**
     * 获取降价商品推荐
     */
    @Override
    public List<ProductDTO> getPriceDropRecommendations(int limit) {
        List<Product> products = productRepository.findPriceDropProducts(1, PageRequest.of(0, limit));
        
        return products.stream()
                .map(productService::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 协同过滤推荐（用户协同过滤）
     */
    @Override
    public List<ProductDTO> getUserCollaborativeFiltering(Long userId, int limit) {
        List<Long> similarUsers = findSimilarUsers(userId);
        
        if (similarUsers.isEmpty()) {
            return getHotRecommendations(limit);
        }
        
        List<Long> productIds = new ArrayList<>();
        for (Long similarUserId : similarUsers) {
            List<Transaction> transactions = transactionRepository.findByBuyerIdWithProduct(similarUserId);
            for (Transaction t : transactions) {
                if (t.getStatus() == 2) {
                    productIds.add(t.getProduct().getId());
                }
            }
        }
        
        List<Long> purchasedProductIds = new ArrayList<>();
        List<Transaction> userTransactions = transactionRepository.findByBuyerIdWithProduct(userId);
        for (Transaction t : userTransactions) {
            purchasedProductIds.add(t.getProduct().getId());
        }
        
        productIds.removeAll(purchasedProductIds);
        
        if (productIds.isEmpty()) {
            return getHotRecommendations(limit);
        }
        
        productIds = productIds.stream().distinct().limit(limit * 2).collect(Collectors.toList());
        
        List<Product> products = productRepository.findByIdInAndStatus(productIds, 1, PageRequest.of(0, limit));
        
        return products.stream()
                .map(productService::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 找到相似用户
     */
    private List<Long> findSimilarUsers(Long userId) {
        List<Transaction> userTransactions = transactionRepository.findByBuyerIdWithProduct(userId);
        
        if (userTransactions == null || userTransactions.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Long> purchasedProductIds = userTransactions.stream()
                .filter(t -> t.getStatus() == 2)
                .map(t -> t.getProduct().getId())
                .collect(Collectors.toList());
        
        if (purchasedProductIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Transaction> similarTransactions = transactionRepository.findByProductIdIn(purchasedProductIds);
        
        Map<Long, Integer> userSimilarity = new HashMap<>();
        for (Transaction t : similarTransactions) {
            if (!t.getBuyer().getId().equals(userId) && t.getStatus() == 2) {
                Long buyerId = t.getBuyer().getId();
                userSimilarity.merge(buyerId, 1, Integer::sum);
            }
        }
        
        return userSimilarity.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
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
     * 获取热门商品推荐（分页版本）
     */
    private PageResult<ProductDTO> getHotProductsRecommendations(Pageable pageable) {
        List<ProductDTO> hotProducts = getHotProductsList((int) pageable.getOffset() + pageable.getPageSize());
        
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
        List<Product> hotProducts = productRepository.findByStatusOrderByViewCountDesc(1, PageRequest.of(0, limit));
        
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
        List<Product> newProducts = productRepository.findByStatusOrderByCreatedAtDesc(1, PageRequest.of(0, limit));
        
        List<ProductDTO> newProductDTOs = new ArrayList<>();
        for (Product product : newProducts) {
            newProductDTOs.add(productService.convertToDTO(product));
        }
        
        return newProductDTOs;
    }
}
