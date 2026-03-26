package com.campuscycle.controller;

import com.campuscycle.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 商品控制器测试
 */
@WebMvcTest(ProductController.class)
public class ProductControllerTest extends BaseControllerTest {

    @MockBean
    private ProductService productService;

    @Test
    public void testGetAllProducts() throws Exception {
        Mockito.when(productService.getAllProducts(null)).thenReturn(null);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetProductsByCategory() throws Exception {
        Mockito.when(productService.getProductsByCategoryId(1L, null, null, null, null)).thenReturn(null);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/products/category/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
