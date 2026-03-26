package com.campuscycle.service.impl;

import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.Favorite;
import com.campuscycle.repository.FavoriteRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.service.FavoriteService;
import com.campuscycle.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 收藏服务实现类
 * 实现收藏相关的业务逻辑
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private ProductRepository productRepository;
    
    /**
     * 添加收藏
     * @param productId 商品ID
     * @param userId 用户ID
     */
    @Override
    @Transactional
    public void addFavorite(Long productId, Long userId) {
        // 检查商品是否存在
        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("商品不存在");
        }
        
        // 检查是否已经收藏
        if (favoriteRepository.findByUserIdAndProductId(userId, productId).isPresent()) {
            throw new RuntimeException("已经收藏过该商品");
        }
        
        // 创建收藏记录
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favoriteRepository.save(favorite);
    }
    
    /**
     * 取消收藏
     * @param productId 商品ID
     * @param userId 用户ID
     */
    @Override
    @Transactional
    public void removeFavorite(Long productId, Long userId) {
        int deleted = favoriteRepository.deleteByUserIdAndProductId(userId, productId);
        if (deleted == 0) {
            throw new RuntimeException("未收藏该商品");
        }
    }
    
    /**
     * 检查用户是否已收藏指定商品
     * @param productId 商品ID
     * @param userId 用户ID
     * @return 是否已收藏
     */
    @Override
    public boolean isFavorited(Long productId, Long userId) {
        return favoriteRepository.findByUserIdAndProductId(userId, productId).isPresent();
    }
    
    /**
     * 获取用户的所有收藏商品
     * @param userId 用户ID
     * @return 收藏的商品列表
     */
    @Override
    public List<ProductDTO> getFavorites(Long userId) {
        List<Favorite> favorites = favoriteRepository.findByUserId(userId);
        return favorites.stream()
                .map(favorite -> productService.getProductById(favorite.getProductId()))
                .collect(Collectors.toList());
    }
    
    /**
     * 获取用户收藏的商品ID列表
     * @param userId 用户ID
     * @return 商品ID列表
     */
    @Override
    public List<Long> getFavoriteProductIds(Long userId) {
        return favoriteRepository.findProductIdsByUserId(userId);
    }
}
