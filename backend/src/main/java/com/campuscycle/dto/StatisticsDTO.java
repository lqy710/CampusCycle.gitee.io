package com.campuscycle.dto;

import lombok.Data;
import java.util.List;

/**
 * 统计数据DTO
 */
@Data
public class StatisticsDTO {
    
    /**
     * 交易统计
     */
    private TransactionStats transactionStats;
    
    /**
     * 用户统计
     */
    private UserStats userStats;
    
    /**
     * 商品统计
     */
    private ProductStats productStats;
    
    /**
     * 校园统计
     */
    private CampusStats campusStats;
    
    @Data
    public static class TransactionStats {
        /**
         * 总交易量
         */
        private Long totalTransactions;
        
        /**
         * 总交易额
         */
        private Double totalAmount;
        
        /**
         * 今日交易量
         */
        private Long todayTransactions;
        
        /**
         * 今日交易额
         */
        private Double todayAmount;
        
        /**
         * 交易成功率
         */
        private Double successRate;
        
        /**
         * 交易趋势（最近7天）
         */
        private List<TrendData> transactionTrend;
        
        /**
         * 交易额趋势（最近7天）
         */
        private List<TrendData> amountTrend;
    }
    
    @Data
    public static class UserStats {
        /**
         * 总用户数
         */
        private Long totalUsers;
        
        /**
         * 今日新增用户
         */
        private Long todayNewUsers;
        
        /**
         * 日活跃用户
         */
        private Long dailyActiveUsers;
        
        /**
         * 周活跃用户
         */
        private Long weeklyActiveUsers;
        
        /**
         * 月活跃用户
         */
        private Long monthlyActiveUsers;
        
        /**
         * 用户增长趋势（最近7天）
         */
        private List<TrendData> userGrowthTrend;
        
        /**
         * 活跃度分布
         */
        private List<DistributionData> activityDistribution;
    }
    
    @Data
    public static class ProductStats {
        /**
         * 总商品数
         */
        private Long totalProducts;
        
        /**
         * 在售商品数
         */
        private Long activeProducts;
        
        /**
         * 今日发布商品
         */
        private Long todayNewProducts;
        
        /**
         * 热门分类 TOP10
         */
        private List<CategoryRank> hotCategories;
        
        /**
         * 商品发布趋势（最近7天）
         */
        private List<TrendData> productTrend;
        
        /**
         * 浏览量排行 TOP10
         */
        private List<ProductRank> viewRank;
        
        /**
         * 收藏量排行 TOP10
         */
        private List<ProductRank> favoriteRank;
    }
    
    @Data
    public static class CampusStats {
        /**
         * 各校区交易分布
         */
        private List<CampusDistribution> campusDistribution;
        
        /**
         * 活动参与统计
         */
        private List<ActivityStats> activityStats;
    }
    
    @Data
    public static class TrendData {
        private String date;
        private Long value;
    }
    
    @Data
    public static class DistributionData {
        private String name;
        private Long value;
    }
    
    @Data
    public static class CategoryRank {
        private Long categoryId;
        private String categoryName;
        private Long productCount;
        private Long transactionCount;
    }
    
    @Data
    public static class ProductRank {
        private Long productId;
        private String productName;
        private Long value;
    }
    
    @Data
    public static class CampusDistribution {
        private Long campusId;
        private String campusName;
        private Long userCount;
        private Long productCount;
        private Long transactionCount;
    }
    
    @Data
    public static class ActivityStats {
        private Long activityId;
        private String activityName;
        private Integer participantCount;
        private Integer viewCount;
    }
}
