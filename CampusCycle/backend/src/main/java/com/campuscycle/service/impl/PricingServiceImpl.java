package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.entity.Category;
import com.campuscycle.entity.Product;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.TransactionRepository;
import com.campuscycle.service.AiCustomerService;
import com.campuscycle.service.PricingService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 智能动态定价服务实现类（基于智谱AI）
 */
@Service
@Slf4j
public class PricingServiceImpl implements PricingService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AiCustomerService aiCustomerService;

    private ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 为商品推荐价格（基于智谱AI智能分析）
     * @param productId 商品ID
     * @return 推荐价格
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal suggestPrice(Long productId) {
        PriceSuggestion suggestion = suggestPriceWithDetails(productId);
        return suggestion.getSuggestedPrice();
    }

    /**
     * 为商品推荐价格（详细版，包含原因）
     * @param productId 商品ID
     * @return 定价建议详情
     */
    @Override
    @Transactional(readOnly = true)
    public PriceSuggestion suggestPriceWithDetails(Long productId) {
        // 查询商品信息
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));

        // 构建智谱AI的定价分析请求
        try {
            // 获取同类商品的历史成交均价
            BigDecimal avgPrice = getAveragePriceByCategory(product.getCategory().getId());
            String categoryName = getCategoryName(product.getCategory());

            // 构建详细的商品信息
            String productInfo = buildProductInfo(product, categoryName, avgPrice);

            // 构建定价分析prompt
            String systemPrompt = "你是一个专业的二手商品定价分析师，专注于校园二手交易市场。你的任务是根据商品的各种因素，给出合理的价格推荐建议。";

            String userPrompt = buildPricingPrompt(productInfo);

            // 调用智谱AI
            AiCustomerService.ChatMessage message = new AiCustomerService.ChatMessage();
            message.setRole("user");
            message.setContent(userPrompt);

            List<AiCustomerService.ChatMessage> history = new ArrayList<>();
            history.add(message);

            String result = aiCustomerService.chat(systemPrompt + "\n\n" + userPrompt, history);
            log.info("智谱AI定价分析结果: {}", result);
            
            // 解析AI返回的结果，提取推荐价格和原因
            return parseAISuggestion(result, product);

        } catch (Exception e) {
            log.warn("智谱AI定价分析失败，使用传统算法: {}", e.getMessage());
            // 如果AI调用失败，回退到传统算法
            return calculateFallbackPriceWithReason(product);
        }
    }

    /**
     * 构建商品信息字符串
     */
    private String buildProductInfo(Product product, String categoryName, BigDecimal avgPrice) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        double monthsOnSale = calculateMonthsSinceCreated(product.getCreatedAt());

        StringBuilder info = new StringBuilder();
        info.append("【商品基本信息】\n");
        info.append("- 商品名称: ").append(product.getName()).append("\n");
        info.append("- 商品描述: ").append(product.getDescription() != null ? product.getDescription() : "无").append("\n");
        info.append("- 商品类目: ").append(categoryName).append("\n");
        info.append("- 当前售价: ¥").append(product.getPrice()).append("\n");
        if (product.getOriginalPrice() != null) {
            info.append("- 原价: ¥").append(product.getOriginalPrice()).append("\n");
        }
        info.append("- 新旧程度: ").append(product.getNewDegree() != null ? product.getNewDegree() : "未填写").append("\n");
        info.append("- 上架时间: ").append(sdf.format(product.getCreatedAt())).append("\n");
        info.append("- 上架时长: ").append(String.format("%.1f", monthsOnSale)).append("个月\n");

        if (avgPrice != null && avgPrice.doubleValue() > 0) {
            info.append("- 同类商品均价: ¥").append(avgPrice.setScale(2, RoundingMode.HALF_UP)).append("\n");
        }

        return info.toString();
    }

    /**
     * 构建定价分析prompt
     */
    private String buildPricingPrompt(String productInfo) {
        return """
            请分析以下二手商品，给出合理的价格推荐建议。

            """ + productInfo + """

            【分析要求】
            请综合考虑以下因素进行分析：
            1. 商品的新旧程度和使用磨损情况
            2. 商品的原始价格和折旧情况
            3. 同类商品的市场均价
            4. 商品在校园二手市场的需求热度
            5. 商品的上架时间（越久可能需要降价促进成交）
            6. 商品的独特性和稀缺性

            【输出要求】
            请严格按照以下JSON格式返回分析结果，不要包含任何其他内容：
            {
                "recommended_price": 35.50,
                "price_range_min": 30.00,
                "price_range_max": 40.00,
                "confidence": 0.85,
                "factors": ["market_demand", "depreciation", "condition", "urgency"],
                "reason": "简要说明定价理由（50字以内）"
            }

            说明：
            - recommended_price: 推荐价格（必须包含两位小数）
            - price_range_min: 最低可接受价格
            - price_range_max: 最高可接受价格
            - confidence: 置信度（0-1之间）
            - factors: 影响定价的主要因素数组，可选值：market_demand(市场需求), depreciation(折旧), condition(新旧程度), urgency(急于出手), scarcity(稀缺性)
            - reason: 定价理由简述（非常重要，必须填写，50字以内，清晰说明为什么给出这个价格）
            """;
    }

    /**
     * 解析AI返回的推荐价格和原因
     */
    private PriceSuggestion parseAISuggestion(String aiResult, Product product) {
        try {
            // 尝试解析JSON格式的结果
            if (aiResult.contains("{")) {
                int start = aiResult.indexOf("{");
                int end = aiResult.lastIndexOf("}") + 1;
                String jsonStr = aiResult.substring(start, end);

                JsonNode jsonNode = objectMapper.readTree(jsonStr);

                PriceSuggestion suggestion = new PriceSuggestion();

                if (jsonNode.has("recommended_price")) {
                    double price = jsonNode.get("recommended_price").asDouble();
                    suggestion.setSuggestedPrice(BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP));
                }

                if (jsonNode.has("price_range_min")) {
                    double minPrice = jsonNode.get("price_range_min").asDouble();
                    suggestion.setPriceRangeMin(BigDecimal.valueOf(minPrice).setScale(2, RoundingMode.HALF_UP));
                }

                if (jsonNode.has("price_range_max")) {
                    double maxPrice = jsonNode.get("price_range_max").asDouble();
                    suggestion.setPriceRangeMax(BigDecimal.valueOf(maxPrice).setScale(2, RoundingMode.HALF_UP));
                }

                if (jsonNode.has("confidence")) {
                    suggestion.setConfidence(jsonNode.get("confidence").asDouble());
                }

                if (jsonNode.has("factors")) {
                    List<String> factors = new ArrayList<>();
                    var factorsNode = jsonNode.get("factors");
                    if (factorsNode.isArray()) {
                        for (var factor : factorsNode) {
                            factors.add(factor.asText());
                        }
                    }
                    suggestion.setFactors(factors);
                }

                if (jsonNode.has("reason")) {
                    suggestion.setReason(jsonNode.get("reason").asText());
                } else {
                    suggestion.setReason("基于商品信息和市场分析给出的推荐价格");
                }

                log.info("AI推荐价格: ¥{}, 原因: {}", suggestion.getSuggestedPrice(), suggestion.getReason());
                return suggestion;
            }

            // 如果无法解析，回退到传统算法
            log.warn("无法解析AI返回结果，回退到传统算法");
            return calculateFallbackPriceWithReason(product);

        } catch (Exception e) {
            log.error("解析AI推荐价格失败: {}", e.getMessage());
            return calculateFallbackPriceWithReason(product);
        }
    }

    /**
     * 传统回退算法（带原因）
     */
    private PriceSuggestion calculateFallbackPriceWithReason(Product product) {
        BigDecimal originalPrice = product.getOriginalPrice() != null
                ? BigDecimal.valueOf(product.getOriginalPrice())
                : BigDecimal.valueOf(product.getPrice());

        double months = calculateMonthsSinceCreated(product.getCreatedAt());
        double years = months / 12;

        BigDecimal depreciatedPrice = calculateDepreciation(originalPrice, product.getCategory().getId(), months, years);

        BigDecimal suggestedPrice = depreciatedPrice.setScale(2, RoundingMode.HALF_UP);
        BigDecimal priceRangeMin = suggestedPrice.multiply(BigDecimal.valueOf(0.8)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal priceRangeMax = suggestedPrice.multiply(BigDecimal.valueOf(1.2)).setScale(2, RoundingMode.HALF_UP);

        // 生成原因
        String reason = generateFallbackReason(product, months);

        PriceSuggestion suggestion = new PriceSuggestion();
        suggestion.setSuggestedPrice(suggestedPrice);
        suggestion.setPriceRangeMin(priceRangeMin);
        suggestion.setPriceRangeMax(priceRangeMax);
        suggestion.setConfidence(0.7);
        suggestion.setFactors(Arrays.asList("depreciation"));
        suggestion.setReason(reason);

        return suggestion;
    }

    /**
     * 生成回退原因
     */
    private String generateFallbackReason(Product product, double months) {
        StringBuilder reason = new StringBuilder();
        reason.append("根据").append(getCategoryName(product.getCategory())).append("类商品");

        if (product.getNewDegree() != null) {
            reason.append(product.getNewDegree()).append("，");
        }

        if (months > 3) {
            reason.append("已上架").append((int)months).append("个月，建议适当降价");
        } else {
            reason.append("上架").append(String.format("%.1f", months)).append("个月，价格适中");
        }

        return reason.toString();
    }

    /**
     * 计算商品上架时长（月）
     */
    private double calculateMonthsSinceCreated(Date createdAt) {
        Calendar now = Calendar.getInstance();
        Calendar createCal = Calendar.getInstance();
        createCal.setTime(createdAt);

        int yearsDiff = now.get(Calendar.YEAR) - createCal.get(Calendar.YEAR);
        int monthsDiff = now.get(Calendar.MONTH) - createCal.get(Calendar.MONTH);
        int daysDiff = now.get(Calendar.DAY_OF_MONTH) - createCal.get(Calendar.DAY_OF_MONTH);

        double totalMonths = yearsDiff * 12 + monthsDiff;
        if (daysDiff > 0) {
            totalMonths += (double) daysDiff / 30;
        }

        return Math.max(totalMonths, 0.1);
    }

    /**
     * 根据商品类别计算折旧价格
     */
    private BigDecimal calculateDepreciation(BigDecimal originalPrice, Long categoryId, double months, double years) {
        BigDecimal depreciationFactor;

        if (categoryId == 1 || categoryId == 2 || categoryId == 3) {
            double factor = Math.exp(-0.2 * months);
            depreciationFactor = BigDecimal.valueOf(factor);
        } else if (categoryId == 4) {
            double factor = Math.max(0.1, 1 - 0.1 * years);
            depreciationFactor = BigDecimal.valueOf(factor);
        } else if (categoryId == 5) {
            double factor;
            if (months <= 1) {
                factor = 0.5;
            } else {
                factor = Math.max(0.2, 0.5 - 0.05 * (months - 1));
            }
            depreciationFactor = BigDecimal.valueOf(factor);
        } else {
            double factor = Math.exp(-0.1 * months);
            depreciationFactor = BigDecimal.valueOf(factor);
        }

        return originalPrice.multiply(depreciationFactor);
    }

    /**
     * 获取类目名称
     */
    private String getCategoryName(Category category) {
        if (category == null) return "未知类别";
        return category.getName() != null ? category.getName() : "类别" + category.getId();
    }

    /**
     * 获取类目平均价格
     */
    private BigDecimal getAveragePriceByCategory(Long categoryId) {
        try {
            BigDecimal avgPrice = transactionRepository.findAveragePriceByCategory(categoryId);
            return avgPrice;
        } catch (Exception e) {
            log.warn("获取类目平均价格失败: {}", e.getMessage());
            return null;
        }
    }
}
