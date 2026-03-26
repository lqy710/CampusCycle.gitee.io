package com.campuscycle.service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 动态定价服务接口
 */
public interface PricingService {
    
    /**
     * 为商品推荐价格
     * @param productId 商品ID
     * @return 推荐价格
     */
    BigDecimal suggestPrice(Long productId);
    
    /**
     * 为商品推荐价格（详细版，包含原因）
     * @param productId 商品ID
     * @return 定价建议详情
     */
    PriceSuggestion suggestPriceWithDetails(Long productId);
    
    /**
     * 定价建议详情类
     */
    class PriceSuggestion {
        private BigDecimal suggestedPrice;
        private BigDecimal priceRangeMin;
        private BigDecimal priceRangeMax;
        private Double confidence;
        private List<String> factors;
        private String reason;
        
        public PriceSuggestion() {}
        
        public PriceSuggestion(BigDecimal suggestedPrice, BigDecimal priceRangeMin, BigDecimal priceRangeMax,
                              Double confidence, List<String> factors, String reason) {
            this.suggestedPrice = suggestedPrice;
            this.priceRangeMin = priceRangeMin;
            this.priceRangeMax = priceRangeMax;
            this.confidence = confidence;
            this.factors = factors;
            this.reason = reason;
        }
        
        // Getters and Setters
        public BigDecimal getSuggestedPrice() { return suggestedPrice; }
        public void setSuggestedPrice(BigDecimal suggestedPrice) { this.suggestedPrice = suggestedPrice; }
        
        public BigDecimal getPriceRangeMin() { return priceRangeMin; }
        public void setPriceRangeMin(BigDecimal priceRangeMin) { this.priceRangeMin = priceRangeMin; }
        
        public BigDecimal getPriceRangeMax() { return priceRangeMax; }
        public void setPriceRangeMax(BigDecimal priceRangeMax) { this.priceRangeMax = priceRangeMax; }
        
        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }
        
        public List<String> getFactors() { return factors; }
        public void setFactors(List<String> factors) { this.factors = factors; }
        
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
