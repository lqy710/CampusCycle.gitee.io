package com.campuscycle.service.impl;

import com.campuscycle.dto.CartItemDTO;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.CartItem;
import com.campuscycle.repository.CartItemRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.service.CartService;
import com.campuscycle.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现类
 * 实现购物车相关的业务逻辑
 */
@Service
public class CartServiceImpl implements CartService {
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private ProductRepository productRepository;
    
    /**
     * 添加商品到购物车
     * @param cartItemDTO 购物车项DTO
     * @param userId 用户ID
     */
    @Override
    @Transactional
    public void addToCart(CartItemDTO cartItemDTO, Long userId) {
        Long productId = cartItemDTO.getProductId();
        Integer quantity = cartItemDTO.getQuantity();
        
        // 检查商品是否存在
        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("商品不存在");
        }
        
        // 检查商品数量是否有效
        if (quantity <= 0) {
            throw new RuntimeException("商品数量必须大于0");
        }
        
        // 检查商品是否已在购物车中
        CartItem existingItem = cartItemRepository.findByUserIdAndProductId(userId, productId).orElse(null);
        
        if (existingItem != null) {
            // 如果商品已在购物车中，更新数量
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            existingItem.setUpdatedAt(LocalDateTime.now());
            cartItemRepository.save(existingItem);
        } else {
            // 如果商品不在购物车中，创建新的购物车项
            CartItem newItem = new CartItem();
            newItem.setUserId(userId);
            newItem.setProductId(productId);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
        }
    }
    
    /**
     * 从购物车移除商品
     * @param itemId 购物车项ID
     * @param userId 用户ID
     */
    @Override
    @Transactional
    public void removeFromCart(Long itemId, Long userId) {
        CartItem cartItem = cartItemRepository.findById(itemId).orElse(null);
        
        if (cartItem == null) {
            throw new RuntimeException("购物车项不存在");
        }
        
        // 检查是否是用户自己的购物车项
        if (!cartItem.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此购物车项");
        }
        
        cartItemRepository.delete(cartItem);
    }
    
    /**
     * 从购物车移除指定商品
     * @param productId 商品ID
     * @param userId 用户ID
     */
    @Override
    @Transactional
    public void removeProductFromCart(Long productId, Long userId) {
        int deleted = cartItemRepository.deleteByUserIdAndProductId(userId, productId);
        if (deleted == 0) {
            throw new RuntimeException("购物车中不存在该商品");
        }
    }
    
    /**
     * 更新购物车项数量
     * @param itemId 购物车项ID
     * @param quantity 新数量
     * @param userId 用户ID
     */
    @Override
    @Transactional
    public void updateCartItemQuantity(Long itemId, Integer quantity, Long userId) {
        CartItem cartItem = cartItemRepository.findById(itemId).orElse(null);
        
        if (cartItem == null) {
            throw new RuntimeException("购物车项不存在");
        }
        
        // 检查是否是用户自己的购物车项
        if (!cartItem.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此购物车项");
        }
        
        // 检查商品数量是否有效
        if (quantity <= 0) {
            throw new RuntimeException("商品数量必须大于0");
        }
        
        cartItem.setQuantity(quantity);
        cartItem.setUpdatedAt(LocalDateTime.now());
        cartItemRepository.save(cartItem);
    }
    
    /**
     * 获取用户的购物车
     * @param userId 用户ID
     * @return 购物车项列表
     */
    @Override
    public List<CartItemDTO> getCart(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        
        return cartItems.stream().map(cartItem -> {
            CartItemDTO cartItemDTO = new CartItemDTO();
            cartItemDTO.setId(cartItem.getId());
            cartItemDTO.setUserId(cartItem.getUserId());
            cartItemDTO.setProductId(cartItem.getProductId());
            cartItemDTO.setQuantity(cartItem.getQuantity());
            cartItemDTO.setCreatedAt(cartItem.getCreatedAt());
            cartItemDTO.setUpdatedAt(cartItem.getUpdatedAt());
            
            // 获取商品信息
            ProductDTO product = productService.getProductById(cartItem.getProductId());
            cartItemDTO.setProduct(product);
            
            // 计算商品总价
            if (product != null) {
                cartItemDTO.setTotalPrice(product.getPrice() * cartItem.getQuantity());
            }
            
            return cartItemDTO;
        }).collect(Collectors.toList());
    }
    
    /**
     * 清空购物车
     * @param userId 用户ID
     */
    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
    
    /**
     * 获取购物车商品总数
     * @param userId 用户ID
     * @return 商品总数
     */
    @Override
    public Integer getCartItemCount(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        return cartItems.stream().mapToInt(CartItem::getQuantity).sum();
    }
    
    /**
     * 获取购物车总价
     * @param userId 用户ID
     * @return 购物车总价
     */
    @Override
    public Double getCartTotalPrice(Long userId) {
        List<CartItemDTO> cartItems = getCart(userId);
        return cartItems.stream()
                .mapToDouble(CartItemDTO::getTotalPrice)
                .sum();
    }
}
