package com.campuscycle.controller;

import com.campuscycle.service.PricingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.math.BigDecimal;

/**
 * 定价推荐控制器API测试
 */
@WebMvcTest(PricingController.class)
class PricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PricingService pricingService;

    /**
     * 测试获取商品推荐价格API
     * @throws Exception 异常
     */
    @Test
    void testGetSuggestedPrice() throws Exception {
        // 模拟服务层返回
        Mockito.when(pricingService.suggestPrice(1L)).thenReturn(BigDecimal.valueOf(35.50));

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.get("/api/pricing/suggest/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.suggestedPrice").value(35.50))
                .andExpect(MockMvcResultMatchers.jsonPath("$.confidence").value(0.85))
                .andExpect(MockMvcResultMatchers.jsonPath("$.factors").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$.factors[0]").value("market_demand"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.factors[1]").value("depreciation"));
    }

    /**
     * 测试商品不存在时的API响应
     * @throws Exception 异常
     */
    @Test
    void testGetSuggestedPriceForNonExistentProduct() throws Exception {
        // 模拟服务层抛出异常
        Mockito.when(pricingService.suggestPrice(999L)).thenThrow(new RuntimeException("商品不存在"));

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.get("/api/pricing/suggest/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isInternalServerError());
    }
}