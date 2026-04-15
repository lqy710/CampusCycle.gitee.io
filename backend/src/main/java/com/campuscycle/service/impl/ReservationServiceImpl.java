package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.ReservationDTO;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.User;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.MessageService;
import com.campuscycle.service.NotificationService;
import com.campuscycle.service.ReservationService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 商品预订服务实现类
 */
@Service
public class ReservationServiceImpl implements ReservationService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private MessageService messageService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 预订有效期（小时）
     */
    private static final int RESERVATION_HOURS = 24;
    
    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#productId")
    public ReservationDTO reserveProduct(Long productId, Long userId) {
        // 查询商品
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 检查商品状态（只有状态为1的在售商品可以预订）
        if (product.getStatus() != 1) {
            throw new BusinessException("商品不在售，无法预订");
        }
        
        // 检查是否已被预订
        if (product.getReservedBy() != null) {
            throw new BusinessException("商品已被预订");
        }
        
        // 检查是否是自己的商品
        if (product.getUser().getId().equals(userId)) {
            throw new BusinessException("不能预订自己的商品");
        }
        
        // 设置预订信息
        Date now = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.HOUR, RESERVATION_HOURS);
        
        product.setStatus(2); // 已预订
        product.setReservedBy(userId);
        product.setReservedAt(now);
        product.setReservedUntil(calendar.getTime());
        
        productRepository.save(product);
        
        // 发送通知
        User buyer = userRepository.findById(userId).orElse(null);
        User seller = product.getUser();
        
        if (buyer != null && seller != null) {
            // 发送系统通知
            notificationService.sendSystemNotification(
                    seller.getId(),
                    "商品预订通知",
                    String.format("您的商品【%s】已被 %s 预订，请在24小时内完成交易",
                            product.getName(), buyer.getUsername())
            );
            
            notificationService.sendSystemNotification(
                    buyer.getId(),
                    "预订成功",
                    String.format("您已成功预订商品【%s】，请在24小时内联系卖家完成交易",
                            product.getName())
            );
            
            // 发送消息给卖家，方便卖家在消息界面看到并与买家沟通
            String messageContent = String.format("您好，我已预订您的商品【%s】，请在24小时内与我联系完成交易。", product.getName());
            messageService.sendMessage(buyer, seller.getId(), messageContent);
        }
        
        // 构建返回DTO
        ReservationDTO dto = new ReservationDTO();
        dto.setId(productId);
        dto.setProductId(productId);
        dto.setProductName(product.getName());
        dto.setUserId(userId);
        dto.setUsername(buyer != null ? buyer.getUsername() : null);
        dto.setReservedAt(now);
        dto.setCreatedAt(now);
        dto.setReservedUntil(calendar.getTime());
        dto.setStatus(0); // 待确认
        dto.setRemainingSeconds((long) RESERVATION_HOURS * 3600);
        
        // 设置商品信息
        ReservationDTO.ProductInfo productInfo = new ReservationDTO.ProductInfo();
        productInfo.setId(product.getId());
        productInfo.setTitle(product.getName());
        productInfo.setName(product.getName());
        productInfo.setPrice(product.getPrice());
        productInfo.setStatus(product.getStatus());
        
        // 处理商品图片
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            try {
                List<String> imageList = objectMapper.readValue(product.getImages(), new TypeReference<List<String>>() {});
                if (!imageList.isEmpty()) {
                    productInfo.setImage(imageList.get(0));
                    productInfo.setImages(imageList.toArray(new String[0]));
                }
            } catch (Exception e) {
                // 解析失败，尝试使用image字段
                if (product.getImage() != null) {
                    productInfo.setImage(product.getImage());
                    productInfo.setImages(new String[]{product.getImage()});
                }
            }
        } else if (product.getImage() != null) {
            productInfo.setImage(product.getImage());
            productInfo.setImages(new String[]{product.getImage()});
        }
        
        dto.setProduct(productInfo);
        
        return dto;
    }
    
    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#productId")
    public void cancelReservation(Long productId, Long userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 检查预订状态
        if (product.getStatus() != 2) {
            throw new BusinessException("商品未被预订");
        }
        
        // 检查权限（卖家或预订者可以取消）
        if (!product.getUser().getId().equals(userId) && 
            !product.getReservedBy().equals(userId)) {
            throw new BusinessException("无权取消预订");
        }
        
        Long reservedByUserId = product.getReservedBy();
        
        // 恢复商品状态
        product.setStatus(1); // 在售中
        product.setReservedBy(null);
        product.setReservedAt(null);
        product.setReservedUntil(null);
        
        productRepository.save(product);
        
        // 发送通知
        User operator = userRepository.findById(userId).orElse(null);
        User buyer = userRepository.findById(reservedByUserId).orElse(null);
        User seller = product.getUser();
        
        if (operator != null && buyer != null && seller != null) {
            if (operator.getId().equals(seller.getId())) {
                // 卖家取消
                notificationService.sendSystemNotification(
                        buyer.getId(),
                        "预订已取消",
                        String.format("卖家已取消商品【%s】的预订", product.getName())
                );
            } else {
                // 买家取消
                notificationService.sendSystemNotification(
                        seller.getId(),
                        "预订已取消",
                        String.format("买家已取消商品【%s】的预订", product.getName())
                );
            }
        }
    }
    
    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#productId")
    public void confirmTransaction(Long productId, Long sellerId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 检查权限
        if (!product.getUser().getId().equals(sellerId)) {
            throw new BusinessException("无权操作");
        }
        
        // 检查状态
        if (product.getStatus() != 2) {
            throw new BusinessException("商品未被预订");
        }
        
        // 更新状态为交易中
        product.setStatus(3);
        productRepository.save(product);
        
        // 发送通知
        User buyer = userRepository.findById(product.getReservedBy()).orElse(null);
        if (buyer != null) {
            notificationService.sendSystemNotification(
                    buyer.getId(),
                    "交易确认",
                    String.format("卖家已确认商品【%s】的交易，请尽快完成交易", product.getName())
            );
        }
    }
    
    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#productId")
    public void completeTransaction(Long productId, Long userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 检查权限（卖家或买家可以完成）
        if (!product.getUser().getId().equals(userId) && 
            !product.getReservedBy().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        
        // 检查状态
        if (product.getStatus() != 3) {
            throw new BusinessException("商品不在交易中");
        }
        
        // 更新状态为已售出
        Date now = new Date();
        product.setStatus(4); // 已售出
        product.setSoldTo(product.getReservedBy());
        product.setSoldAt(now);
        
        productRepository.save(product);
        
        // 发送通知
        User buyer = userRepository.findById(product.getReservedBy()).orElse(null);
        User seller = product.getUser();
        
        if (buyer != null && seller != null) {
            notificationService.sendSystemNotification(
                    buyer.getId(),
                    "交易完成",
                    String.format("商品【%s】交易已完成，请及时评价", product.getName())
            );
            
            notificationService.sendSystemNotification(
                    seller.getId(),
                    "交易完成",
                    String.format("商品【%s】交易已完成，请及时评价", product.getName())
            );
        }
    }
    
    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void releaseExpiredReservations() {
        Date now = new Date();
        List<Product> expiredProducts = productRepository
                .findByStatusAndReservedUntilBefore(2, now);
        
        for (Product product : expiredProducts) {
            Long reservedByUserId = product.getReservedBy();
            
            // 恢复商品状态
            product.setStatus(1);
            product.setReservedBy(null);
            product.setReservedAt(null);
            product.setReservedUntil(null);
            
            productRepository.save(product);
            
            // 发送通知
            User buyer = userRepository.findById(reservedByUserId).orElse(null);
            User seller = product.getUser();
            
            if (buyer != null && seller != null) {
                notificationService.sendSystemNotification(
                        buyer.getId(),
                        "预订已过期",
                        String.format("商品【%s】的预订已过期，已自动取消", product.getName())
                );
                
                notificationService.sendSystemNotification(
                        seller.getId(),
                        "预订已过期",
                        String.format("商品【%s】的预订已过期，已自动取消", product.getName())
                );
            }
        }
    }
    
    @Override
    public List<ReservationDTO> getUserReservations(Long userId) {
        List<Product> products = productRepository.findByReservedBy(userId);
        List<ReservationDTO> reservations = new ArrayList<>();
        
        Date now = new Date();
        for (Product product : products) {
            ReservationDTO dto = new ReservationDTO();
            dto.setId(product.getId());
            dto.setProductId(product.getId());
            dto.setProductName(product.getName());
            dto.setUserId(userId);
            dto.setReservedAt(product.getReservedAt());
            dto.setCreatedAt(product.getReservedAt());
            dto.setReservedUntil(product.getReservedUntil());
            
            // 根据商品状态设置预定状态
            // 商品状态：2=已预订，3=交易中，4=已售出
            if (product.getStatus() == 2) {
                dto.setStatus(0); // 待确认
            } else if (product.getStatus() == 3) {
                dto.setStatus(1); // 交易中
            } else if (product.getStatus() == 4) {
                dto.setStatus(2); // 已完成
            } else {
                dto.setStatus(3); // 已取消
            }
            
            // 计算剩余时间
            if (product.getReservedUntil() != null && product.getReservedUntil().after(now)) {
                long remainingMs = product.getReservedUntil().getTime() - now.getTime();
                dto.setRemainingSeconds(remainingMs / 1000);
            } else {
                dto.setRemainingSeconds(0L);
            }
            
            // 设置商品信息
            ReservationDTO.ProductInfo productInfo = new ReservationDTO.ProductInfo();
            productInfo.setId(product.getId());
            productInfo.setTitle(product.getName());
            productInfo.setName(product.getName());
            productInfo.setPrice(product.getPrice());
            productInfo.setStatus(product.getStatus());
            
            // 处理商品图片
            if (product.getImages() != null && !product.getImages().isEmpty()) {
                try {
                    List<String> imageList = objectMapper.readValue(product.getImages(), new TypeReference<List<String>>() {});
                    if (!imageList.isEmpty()) {
                        productInfo.setImage(imageList.get(0));
                        productInfo.setImages(imageList.toArray(new String[0]));
                    }
                } catch (Exception e) {
                    // 解析失败，尝试使用image字段
                    if (product.getImage() != null) {
                        productInfo.setImage(product.getImage());
                        productInfo.setImages(new String[]{product.getImage()});
                    }
                }
            } else if (product.getImage() != null) {
                productInfo.setImage(product.getImage());
                productInfo.setImages(new String[]{product.getImage()});
            }
            
            dto.setProduct(productInfo);
            
            reservations.add(dto);
        }
        
        return reservations;
    }
}
