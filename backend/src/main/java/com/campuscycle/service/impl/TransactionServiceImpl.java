package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.CreateTransactionDTO;
import com.campuscycle.dto.TransactionDTO;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;
import com.campuscycle.repository.CartItemRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.TransactionRepository;
import com.campuscycle.service.MessageService;
import com.campuscycle.service.TransactionService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

import java.util.ArrayList;
import java.util.List;

/**
 * 交易服务层实现类
 */
@Service
public class TransactionServiceImpl implements TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private CartItemRepository cartItemRepository;
    

    
    /**
     * 创建交易（使用DTO）
     */
    @Override
    @Transactional
    @CacheEvict(value = "transactions", allEntries = true)
    public TransactionDTO createTransaction(CreateTransactionDTO createTransactionDTO, User buyer) throws BusinessException {
        // 获取商品
        Product product = productRepository.findById(createTransactionDTO.getProductId())
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        // 检查商品状态
        if (product.getStatus() != 1) {
            throw new BusinessException("商品已下架或不可用");
        }
        
        // 检查是否是自己的商品
        if (product.getUser().getId().equals(buyer.getId())) {
            throw new BusinessException("不能购买自己的商品");
        }
        
        if (product.getStock() != null && product.getStock() <= 0) {
            throw new BusinessException("商品库存不足");
        }
        
        // 检查商品是否被锁定
        if (product.getLocked() != null && product.getLocked() == 1) {
            // 检查锁定是否超时（30分钟）
            if (product.getLockedAt() != null) {
                long lockDuration = System.currentTimeMillis() - product.getLockedAt().getTime();
                if (lockDuration < 30 * 60 * 1000) {
                    // 未超时，不允许创建交易
                    throw new BusinessException("商品正在被其他用户交易中，请稍后再试");
                } else {
                    // 超时，自动解锁
                    product.setLocked(0);
                    product.setLockedAt(null);
                    product.setLockedBy(null);
                }
            } else {
                throw new BusinessException("商品正在被其他用户交易中，请稍后再试");
            }
        }
        
        // 锁定商品
        product.setLocked(1);
        product.setLockedAt(new Date());
        product.setLockedBy(buyer.getId());
        productRepository.save(product);
        
        // 创建交易
        Transaction transaction = new Transaction();
        transaction.setProduct(product);
        transaction.setBuyer(buyer);
        transaction.setSeller(product.getUser());
        transaction.setStatus(0);
        Double price = createTransactionDTO.getPrice() != null ? createTransactionDTO.getPrice() : product.getPrice();
        transaction.setPrice(price);
        transaction.setDeliveryMethod(createTransactionDTO.getDeliveryMethod());
        transaction.setDeliveryAddress(createTransactionDTO.getDeliveryAddress());
        transaction.setRemark(createTransactionDTO.getRemark());
        
        // 保存交易
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // 向卖家发送交易通知消息
        String messageContent = String.format("您有一个新的交易请求：商品 %s，买家 %s", 
                product.getName(), buyer.getUsername());
        messageService.sendMessage(buyer, product.getUser().getId(), messageContent, savedTransaction.getId());
        
        return convertToDTO(savedTransaction);
    }
    
    /**
     * 更新交易状态
     */
    @Override
    @Transactional
    @CacheEvict(value = {"transactions", "products"}, allEntries = true)
    public TransactionDTO updateTransactionStatus(Long transactionId, Integer status, User user) throws BusinessException {
        // 获取交易
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException("交易不存在"));
        
        // 检查权限
        if (!transaction.getBuyer().getId().equals(user.getId()) && !transaction.getSeller().getId().equals(user.getId())) {
            throw new BusinessException("没有权限操作此交易");
        }
        
        // 检查状态变更是否合法
        validateStatusChange(transaction.getStatus(), status, user, transaction);
        
        // 更新状态
        transaction.setStatus(status);
        
        // 保存交易
        Transaction updatedTransaction = transactionRepository.save(transaction);
        
        // 获取商品
        Product product = transaction.getProduct();
        
        // 如果交易完成，更新商品状态和库存
        if (status == 2) {
            // 扣减库存
            if (product.getStock() != null && product.getStock() > 0) {
                product.setStock(product.getStock() - 1);
            }
            // 更新商品状态为已售出
            product.setStatus(2);
            // 解除锁定
            product.setLocked(0);
            product.setLockedAt(null);
            product.setLockedBy(null);
            productRepository.save(product);
            
            // 交易完成，从买家购物车中移除该商品
            cartItemRepository.deleteByUserIdAndProductId(transaction.getBuyer().getId(), product.getId());
        }
        
        // 如果交易取消，解除商品锁定
        if (status == 3) {
            product.setLocked(0);
            product.setLockedAt(null);
            product.setLockedBy(null);
            productRepository.save(product);
        }
        
        // 发送交易状态变更消息
        String statusChangeMessage = getStatusChangeMessage(transaction, status, user);
        
        // 发送消息给交易对方
        User recipient = user.getId().equals(transaction.getBuyer().getId()) ? transaction.getSeller() : transaction.getBuyer();
        messageService.sendMessage(user, recipient.getId(), statusChangeMessage, transaction.getId());
        
        return convertToDTO(updatedTransaction);
    }
    
    /**
     * 生成状态变更消息
     */
    private String getStatusChangeMessage(Transaction transaction, Integer newStatus, User user) {
        String statusText = "";
        
        switch (newStatus) {
            case 0: statusText = "待确认";
                break;
            case 1: statusText = "进行中";
                break;
            case 2: statusText = "已完成";
                break;
            case 3: statusText = "已取消";
                break;
            default: statusText = "未知状态";
        }
        
        return String.format("交易 %s 状态已变更为 %s，操作人：%s", 
                transaction.getProduct().getName(), statusText, user.getUsername());
    }
    
    /**
     * 验证状态变更是否合法
     */
    private void validateStatusChange(Integer currentStatus, Integer newStatus, User user, Transaction transaction) throws BusinessException {
        // 状态流转：0-待确认 -> 1-进行中 -> 2-已完成
        // 或者 0-待确认 -> 3-已取消
        // 或者 1-进行中 -> 3-已取消
        
        // 待确认状态
        if (currentStatus == 0) {
            // 卖家可以确认或取消
            if (transaction.getSeller().getId().equals(user.getId())) {
                if (newStatus != 1 && newStatus != 3) {
                    throw new BusinessException("卖家只能将待确认状态的交易改为进行中或已取消");
                }
            } else {
                // 买家只能取消
                if (newStatus != 3) {
                    throw new BusinessException("买家只能将待确认状态的交易改为已取消");
                }
            }
        } 
        // 进行中状态
        else if (currentStatus == 1) {
            // 买卖双方都可以完成或取消
            if (newStatus != 2 && newStatus != 3) {
                throw new BusinessException("只能将进行中状态的交易改为已完成或已取消");
            }
        } 
        // 已完成或已取消状态不可变更
        else {
            throw new BusinessException("已完成或已取消的交易状态不可变更");
        }
    }
    
    /**
     * 获取交易详情
     */
    @Override
    @Cacheable(value = "transactions", key = "#transactionId")
    public TransactionDTO getTransactionById(Long transactionId, User user) throws BusinessException {
        // 获取交易
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new BusinessException("交易不存在"));
        
        // 检查权限
        if (!transaction.getBuyer().getId().equals(user.getId()) && !transaction.getSeller().getId().equals(user.getId())) {
            throw new BusinessException("没有权限查看此交易");
        }
        
        return convertToDTO(transaction);
    }
    
    /**
     * 获取买家的交易记录
     */
    @Override
    public List<TransactionDTO> getTransactionsByBuyer(User buyer) {
        List<Transaction> transactions = transactionRepository.findByBuyerOrderByCreatedAtDesc(buyer);
        return convertToDTOList(transactions);
    }
    
    /**
     * 获取卖家的交易记录
     */
    @Override
    public List<TransactionDTO> getTransactionsBySeller(User seller) {
        List<Transaction> transactions = transactionRepository.findBySellerOrderByCreatedAtDesc(seller);
        return convertToDTOList(transactions);
    }
    
    /**
     * 获取买家的交易记录（按状态）
     */
    @Override
    public List<TransactionDTO> getTransactionsByBuyerAndStatus(User buyer, Integer status) {
        List<Transaction> transactions = transactionRepository.findByBuyerAndStatusOrderByCreatedAtDesc(buyer, status);
        return convertToDTOList(transactions);
    }
    
    /**
     * 获取卖家的交易记录（按状态）
     */
    @Override
    public List<TransactionDTO> getTransactionsBySellerAndStatus(User seller, Integer status) {
        List<Transaction> transactions = transactionRepository.findBySellerAndStatusOrderByCreatedAtDesc(seller, status);
        return convertToDTOList(transactions);
    }
    
    /**
     * 将Transaction实体转换为TransactionDTO
     */
    @Override
    public TransactionDTO convertToDTO(Transaction transaction) {
        TransactionDTO transactionDTO = new TransactionDTO();
        BeanUtils.copyProperties(transaction, transactionDTO);
        
        // 设置商品信息
        if (transaction.getProduct() != null) {
            transactionDTO.setProductId(transaction.getProduct().getId());
            transactionDTO.setProductName(transaction.getProduct().getName());
            // 设置商品图片
            if (transaction.getProduct().getImage() != null && !transaction.getProduct().getImage().isEmpty()) {
                transactionDTO.setProductImage(transaction.getProduct().getImage());
            }
            // 设置分类名称
            if (transaction.getProduct().getCategory() != null) {
                transactionDTO.setCategoryName(transaction.getProduct().getCategory().getName());
            }
        } else {
            // 如果商品为null，设置默认商品名
            transactionDTO.setProductName("未知商品");
        }
        
        // 设置买家信息
        if (transaction.getBuyer() != null) {
            transactionDTO.setBuyerId(transaction.getBuyer().getId());
            transactionDTO.setBuyerName(transaction.getBuyer().getUsername());
            // 设置买家头像
            transactionDTO.setBuyerAvatar(transaction.getBuyer().getAvatar());
        }
        
        // 设置卖家信息
        if (transaction.getSeller() != null) {
            transactionDTO.setSellerId(transaction.getSeller().getId());
            transactionDTO.setSellerName(transaction.getSeller().getUsername());
            // 设置卖家头像
            transactionDTO.setSellerAvatar(transaction.getSeller().getAvatar());
        }
        
        return transactionDTO;
    }
    
    /**
     * 将Transaction实体列表转换为TransactionDTO列表
     */
    private List<TransactionDTO> convertToDTOList(List<Transaction> transactions) {
        List<TransactionDTO> transactionDTOs = new ArrayList<>();
        
        for (Transaction transaction : transactions) {
            transactionDTOs.add(convertToDTO(transaction));
        }
        
        return transactionDTOs;
    }
    
    /**
     * 获取交易统计数据（管理员功能）
     */
    @Override
    public java.util.Map<String, Object> getTransactionStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        // 获取当前时间
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        
        // 今日成交订单数（状态为2，且交易时间为今天）
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);
        calendar.set(java.util.Calendar.MILLISECOND, 0);
        Date today = calendar.getTime();
        
        // 获取所有已完成的交易
        List<Transaction> allCompletedTransactions = new ArrayList<>();
        List<Transaction> allTransactions = transactionRepository.findAll();
        for (Transaction transaction : allTransactions) {
            if (transaction.getStatus() == 2) {
                allCompletedTransactions.add(transaction);
            }
        }
        
        // 计算今日成交订单和成交额
        long todayCompletedOrders = 0;
        double todayTotalAmount = 0.0;
        for (Transaction transaction : allCompletedTransactions) {
            if (transaction.getTransactionTime() != null && transaction.getTransactionTime().after(today)) {
                todayCompletedOrders++;
                todayTotalAmount += transaction.getPrice();
            }
        }
        stats.put("todayCompletedOrders", todayCompletedOrders);
        stats.put("todayTotalAmount", todayTotalAmount);
        
        // 本月成交订单数和成交额
        calendar.set(java.util.Calendar.DAY_OF_MONTH, 1);
        Date thisMonth = calendar.getTime();
        long thisMonthCompletedOrders = 0;
        double thisMonthTotalAmount = 0.0;
        for (Transaction transaction : allCompletedTransactions) {
            if (transaction.getTransactionTime() != null && transaction.getTransactionTime().after(thisMonth)) {
                thisMonthCompletedOrders++;
                thisMonthTotalAmount += transaction.getPrice();
            }
        }
        stats.put("thisMonthCompletedOrders", thisMonthCompletedOrders);
        stats.put("thisMonthTotalAmount", thisMonthTotalAmount);
        
        // 总成交订单数和成交额
        long totalCompletedOrders = allCompletedTransactions.size();
        double totalAmount = 0.0;
        for (Transaction transaction : allCompletedTransactions) {
            totalAmount += transaction.getPrice();
        }
        stats.put("totalCompletedOrders", totalCompletedOrders);
        stats.put("totalAmount", totalAmount);
        
        return stats;
    }
    
    /**
     * 获取最近完成的交易（管理员功能）
     */
    @Override
    public List<Transaction> getRecentCompletedTransactions(int limit) {
        List<Transaction> allCompletedTransactions = new ArrayList<>();
        List<Transaction> allTransactions = transactionRepository.findAll();
        
        // 筛选出已完成的交易（状态为2）
        for (Transaction transaction : allTransactions) {
            if (transaction.getStatus() == 2 && transaction.getTransactionTime() != null) {
                allCompletedTransactions.add(transaction);
            }
        }
        
        // 按交易时间倒序排序
        allCompletedTransactions.sort((t1, t2) -> t2.getTransactionTime().compareTo(t1.getTransactionTime()));
        
        // 限制返回数量
        return allCompletedTransactions.stream().limit(limit).collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取交易历史数据（管理员功能）
     */
    @Override
    public java.util.Map<String, Object> getTransactionHistory(int days) {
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
            
            int count = transactionRepository.countByTransactionTimeBetween(startDate, endDate);
            dates.add((calendar.get(java.util.Calendar.MONTH) + 1) + "/" + calendar.get(java.util.Calendar.DAY_OF_MONTH));
            counts.add(count);
        }
        
        result.put("dates", dates);
        result.put("counts", counts);
        
        return result;
    }
    
    /**
     * 获取所有交易列表（管理员功能）
     */
    @Override
    public List<TransactionDTO> getAllTransactions(String search, Integer status, Integer deliveryMethod) {
        List<Transaction> allTransactions = transactionRepository.findAll();
        List<TransactionDTO> transactionDTOs = new ArrayList<>();
        
        for (Transaction transaction : allTransactions) {
            // 强制加载关联对象（避免Hibernate延迟加载问题）
            if (transaction.getProduct() != null) {
                transaction.getProduct().getId(); // 触发加载
                transaction.getProduct().getName(); // 触发加载
            }
            if (transaction.getBuyer() != null) {
                transaction.getBuyer().getId(); // 触发加载
                transaction.getBuyer().getUsername(); // 触发加载
            }
            if (transaction.getSeller() != null) {
                transaction.getSeller().getId(); // 触发加载
                transaction.getSeller().getUsername(); // 触发加载
            }
            
            // 按搜索关键词过滤
            if (search != null && !search.isEmpty()) {
                boolean matchesSearch = false;
                if (transaction.getId() != null && transaction.getId().toString().contains(search)) {
                    matchesSearch = true;
                }
                if (transaction.getProduct() != null && transaction.getProduct().getName() != null && 
                    transaction.getProduct().getName().toLowerCase().contains(search.toLowerCase())) {
                    matchesSearch = true;
                }
                if (transaction.getBuyer() != null && transaction.getBuyer().getUsername() != null && 
                    transaction.getBuyer().getUsername().toLowerCase().contains(search.toLowerCase())) {
                    matchesSearch = true;
                }
                if (transaction.getSeller() != null && transaction.getSeller().getUsername() != null && 
                    transaction.getSeller().getUsername().toLowerCase().contains(search.toLowerCase())) {
                    matchesSearch = true;
                }
                if (!matchesSearch) {
                    continue;
                }
            }
            
            // 按状态过滤
            if (status != null && transaction.getStatus() != status) {
                continue;
            }
            
            // 按交易方式过滤
            if (deliveryMethod != null && transaction.getDeliveryMethod() != deliveryMethod) {
                continue;
            }
            
            // 转换为DTO并添加到结果列表
            transactionDTOs.add(convertToDTO(transaction));
        }
        
        // 按创建时间倒序排序（添加空值检查）
        transactionDTOs.sort((t1, t2) -> {
            if (t1.getCreatedAt() == null && t2.getCreatedAt() == null) {
                return 0;
            } else if (t1.getCreatedAt() == null) {
                return 1; // null值排在后面
            } else if (t2.getCreatedAt() == null) {
                return -1; // 非null值排在前面
            } else {
                return t2.getCreatedAt().compareTo(t1.getCreatedAt());
            }
        });
        
        return transactionDTOs;
    }
    
    /**
     * 批量更新交易状态
     */
    @Override
    @CacheEvict(value = "transactions", allEntries = true)
    public void batchUpdateTransactionStatus(List<Long> transactionIds, Integer status) {
        for (Long transactionId : transactionIds) {
            Transaction transaction = transactionRepository.findById(transactionId)
                    .orElseThrow(() -> new BusinessException("交易不存在"));
            transaction.setStatus(status);
            transaction.setUpdatedAt(new Date());
            transactionRepository.save(transaction);
        }
    }
    
    /**
     * 批量删除交易
     */
    @Override
    @CacheEvict(value = "transactions", allEntries = true)
    public void batchDeleteTransactions(List<Long> transactionIds) {
        for (Long transactionId : transactionIds) {
            Transaction transaction = transactionRepository.findById(transactionId)
                    .orElseThrow(() -> new BusinessException("交易不存在"));
            transactionRepository.delete(transaction);
        }
    }
}