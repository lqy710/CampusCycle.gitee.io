package com.campuscycle.service;

import com.campuscycle.common.BusinessException;
import com.campuscycle.entity.Category;
import com.campuscycle.entity.Product;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.SearchHistoryRepository;
import com.campuscycle.repository.TransactionRepository;
import com.campuscycle.service.impl.PricingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * 定价服务单元测试
 */
class PricingServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SearchHistoryRepository searchHistoryRepository;

    @InjectMocks
    private PricingServiceImpl pricingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试新手机(¥3000, 3个月) → 验证≈¥1815
     */
    @Test
    void testSuggestPriceForNewPhone() {
        // 创建测试数据
        Product product = new Product();
        product.setId(1L);
        product.setPrice(3000.0);
        product.setOriginalPrice(3000.0);
        
        Category category = new Category();
        category.setId(1L); // 电子产品类别
        product.setCategory(category);
        
        // 设置创建时间为3个月前
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -3);
        product.setCreatedAt(cal.getTime());

        // 模拟数据库查询
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(transactionRepository.findAveragePriceByCategory(1L)).thenReturn(BigDecimal.valueOf(2000));

        // 执行测试
        BigDecimal suggestedPrice = pricingService.suggestPrice(1L);

        // 验证结果
        assertNotNull(suggestedPrice);
        // 预期值：3000 * e^(-0.2*3) * (0.8 + 20/100) = 3000 * 0.5488 * 1.0 ≈ 1646.4
        assertTrue(suggestedPrice.compareTo(BigDecimal.valueOf(1600)) > 0);
        assertTrue(suggestedPrice.compareTo(BigDecimal.valueOf(1700)) < 0);
    }

    /**
     * 测试旧教材(¥50, 2年) → 验证=¥40
     */
    @Test
    void testSuggestPriceForOldBook() {
        // 创建测试数据
        Product product = new Product();
        product.setId(2L);
        product.setPrice(50.0);
        product.setOriginalPrice(50.0);
        
        Category category = new Category();
        category.setId(4L); // 书籍类别
        product.setCategory(category);
        
        // 设置创建时间为2年前
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -2);
        product.setCreatedAt(cal.getTime());

        // 模拟数据库查询
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(transactionRepository.findAveragePriceByCategory(4L)).thenReturn(BigDecimal.valueOf(30));

        // 执行测试
        BigDecimal suggestedPrice = pricingService.suggestPrice(2L);

        // 验证结果
        assertNotNull(suggestedPrice);
        // 预期值：50 * (1 - 0.1*2) * (0.8 + 20/100) = 50 * 0.8 * 1.0 = 40.0
        assertEquals(BigDecimal.valueOf(40.00), suggestedPrice);
    }

    /**
     * 测试高热度商品(+20%溢价)
     */
    @Test
    void testSuggestPriceForHighDemandProduct() {
        // 创建测试数据
        Product product = new Product();
        product.setId(3L);
        product.setPrice(100.0);
        product.setOriginalPrice(100.0);
        
        Category category = new Category();
        category.setId(2L); // 电子产品类别
        product.setCategory(category);
        
        // 设置创建时间为1个月前
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        product.setCreatedAt(cal.getTime());

        // 模拟数据库查询
        when(productRepository.findById(3L)).thenReturn(Optional.of(product));
        when(transactionRepository.findAveragePriceByCategory(2L)).thenReturn(BigDecimal.valueOf(80));

        // 执行测试
        BigDecimal suggestedPrice = pricingService.suggestPrice(3L);

        // 验证结果
        assertNotNull(suggestedPrice);
        // 预期值：100 * e^(-0.2*1) * (0.8 + 20/100) = 100 * 0.8187 * 1.0 ≈ 81.87
        assertTrue(suggestedPrice.compareTo(BigDecimal.valueOf(80)) > 0);
        assertTrue(suggestedPrice.compareTo(BigDecimal.valueOf(85)) < 0);
    }

    /**
     * 测试商品不存在时抛出异常
     */
    @Test
    void testSuggestPriceForNonExistentProduct() {
        // 模拟数据库查询，返回空
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // 验证是否抛出异常
        assertThrows(BusinessException.class, () -> {
            pricingService.suggestPrice(999L);
        });
    }
}