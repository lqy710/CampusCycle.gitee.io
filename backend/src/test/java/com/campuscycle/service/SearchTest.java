package com.campuscycle.service;

import com.campuscycle.entity.Product;
import com.campuscycle.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@SpringBootTest
public class SearchTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    public void testSearch() {
        // 测试搜索"手机"
        String keyword = "手机";
        Pageable pageable = PageRequest.of(0, 10);
        
        System.out.println("Testing search for keyword: " + keyword);
        
        // 直接查询所有商品，看看它们的名称和分类
        Page<Product> allProducts = productRepository.findAll(pageable);
        System.out.println("All products:");
        for (Product product : allProducts.getContent()) {
            System.out.println("Product: " + product.getName() + ", Category: " + product.getCategory().getName() + ", Status: " + product.getStatus());
        }
        
        // 测试搜索方法
        Page<Product> searchResults = productRepository.searchByKeyword(keyword, pageable);
        System.out.println("\nSearch results for '" + keyword + "':");
        System.out.println("Total elements: " + searchResults.getTotalElements());
        for (Product product : searchResults.getContent()) {
            System.out.println("Product: " + product.getName() + ", Category: " + product.getCategory().getName() + ", Status: " + product.getStatus());
        }
        
        // 测试搜索"小米"
        keyword = "小米";
        searchResults = productRepository.searchByKeyword(keyword, pageable);
        System.out.println("\nSearch results for '" + keyword + "':");
        System.out.println("Total elements: " + searchResults.getTotalElements());
        for (Product product : searchResults.getContent()) {
            System.out.println("Product: " + product.getName() + ", Category: " + product.getCategory().getName() + ", Status: " + product.getStatus());
        }
    }
}
