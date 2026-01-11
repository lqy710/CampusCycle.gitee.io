package com.campuscycle.controller;

import com.campuscycle.service.PricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 定价推荐控制器
 */
@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
public class PricingController {

    private final PricingService pricingService;

    /**
     * 获取商品推荐价格
     * @param productId 商品ID
     * @return 推荐价格响应
     */
    @GetMapping("/suggest/{productId}")
    public ResponseEntity<Map<String, Object>> getSuggestedPrice(@PathVariable Long productId) {
        // 获取推荐价格和详细信息
        PricingService.PriceSuggestion suggestion = pricingService.suggestPriceWithDetails(productId);

        // 构建响应数据
        Map<String, Object> response = new HashMap<>();
        response.put("suggestedPrice", suggestion.getSuggestedPrice());
        response.put("priceRangeMin", suggestion.getPriceRangeMin());
        response.put("priceRangeMax", suggestion.getPriceRangeMax());
        response.put("confidence", suggestion.getConfidence());
        response.put("factors", suggestion.getFactors());
        response.put("reason", suggestion.getReason());

        return ResponseEntity.ok(response);
    }
}
