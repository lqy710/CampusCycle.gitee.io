package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.ReservationDTO;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.User;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.NotificationService;
import com.campuscycle.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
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
    
    /**
     * 预订有效期（小时）
     */
    private static final int RESERVATION_HOURS = 24;
    
    @Override
    @Transactional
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
        }
        
        // 构建返回DTO
        ReservationDTO dto = new ReservationDTO();
        dto.setProductId(productId);
        dto.setProductName(product.getName());
        dto.setUserId(userId);
        dto.setUsername(buyer != null ? buyer.getUsername() : null);
        dto.setReservedAt(now);
        dto.setReservedUntil(calendar.getTime());
        dto.setStatus("SUCCESS");
        dto.setRemainingSeconds((long) RESERVATION_HOURS * 3600);
        
        return dto;
    }
    
    @Override
    @Transactional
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
            dto.setProductId(product.getId());
            dto.setProductName(product.getName());
            dto.setUserId(userId);
            dto.setReservedAt(product.getReservedAt());
            dto.setReservedUntil(product.getReservedUntil());
            
            // 计算剩余时间
            if (product.getReservedUntil() != null && product.getReservedUntil().after(now)) {
                long remainingMs = product.getReservedUntil().getTime() - now.getTime();
                dto.setRemainingSeconds(remainingMs / 1000);
                dto.setStatus("ACTIVE");
            } else {
                dto.setRemainingSeconds(0L);
                dto.setStatus("EXPIRED");
            }
            
            reservations.add(dto);
        }
        
        return reservations;
    }
}
