package com.campuscycle.service.impl;

import com.campuscycle.dto.StatisticsDTO;
import com.campuscycle.entity.Activity;
import com.campuscycle.entity.Campus;
import com.campuscycle.entity.Category;
import com.campuscycle.repository.*;
import com.campuscycle.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private CampusRepository campusRepository;
    
    @Autowired
    private ActivityRepository activityRepository;
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Override
    public StatisticsDTO getStatistics() {
        StatisticsDTO dto = new StatisticsDTO();
        
        dto.setTransactionStats(getTransactionStats());
        dto.setUserStats(getUserStats());
        dto.setProductStats(getProductStats());
        dto.setCampusStats(getCampusStats());
        
        return dto;
    }
    
    @Override
    public StatisticsDTO.TransactionStats getTransactionStats() {
        StatisticsDTO.TransactionStats stats = new StatisticsDTO.TransactionStats();
        
        Date today = getToday();
        Date sevenDaysAgo = getDaysAgo(7);
        
        // 总交易量和交易额
        stats.setTotalTransactions(transactionRepository.count());
        stats.setTotalAmount(transactionRepository.findAll().stream()
                .filter(t -> t.getStatus() == 2)
                .mapToDouble(t -> t.getPrice() != null ? t.getPrice() : 0.0)
                .sum());
        
        // 今日交易量和交易额
        List<com.campuscycle.entity.Transaction> todayTransactions = transactionRepository.findAll().stream()
                .filter(t -> t.getCreatedAt() != null && t.getCreatedAt().after(today))
                .collect(Collectors.toList());
        stats.setTodayTransactions((long) todayTransactions.size());
        stats.setTodayAmount(todayTransactions.stream()
                .filter(t -> t.getStatus() == 2)
                .mapToDouble(t -> t.getPrice() != null ? t.getPrice() : 0.0)
                .sum());
        
        // 交易成功率
        Long completedCount = transactionRepository.findAll().stream()
                .filter(t -> t.getStatus() == 2)
                .count();
        Long totalCount = transactionRepository.count();
        stats.setSuccessRate(totalCount > 0 ? (double) completedCount / totalCount : 0.0);
        
        // 交易趋势（最近7天）
        stats.setTransactionTrend(getTransactionTrend(sevenDaysAgo, today));
        stats.setAmountTrend(getAmountTrend(sevenDaysAgo, today));
        
        return stats;
    }
    
    @Override
    public StatisticsDTO.UserStats getUserStats() {
        StatisticsDTO.UserStats stats = new StatisticsDTO.UserStats();
        
        Date today = getToday();
        Date sevenDaysAgo = getDaysAgo(7);
        Date thirtyDaysAgo = getDaysAgo(30);
        
        // 总用户数
        stats.setTotalUsers(userRepository.count());
        
        // 今日新增用户
        stats.setTodayNewUsers(userRepository.findAll().stream()
                .filter(u -> u.getCreatedAt() != null && u.getCreatedAt().after(today))
                .count());
        
        // 活跃用户（根据最后登录时间）
        stats.setDailyActiveUsers(userRepository.findAll().stream()
                .filter(u -> u.getLastLogin() != null && u.getLastLogin().after(today))
                .count());
        stats.setWeeklyActiveUsers(userRepository.findAll().stream()
                .filter(u -> u.getLastLogin() != null && u.getLastLogin().after(sevenDaysAgo))
                .count());
        stats.setMonthlyActiveUsers(userRepository.findAll().stream()
                .filter(u -> u.getLastLogin() != null && u.getLastLogin().after(thirtyDaysAgo))
                .count());
        
        // 用户增长趋势
        stats.setUserGrowthTrend(getUserGrowthTrend(sevenDaysAgo, today));
        
        // 活跃度分布
        stats.setActivityDistribution(getActivityDistribution());
        
        return stats;
    }
    
    @Override
    public StatisticsDTO.ProductStats getProductStats() {
        StatisticsDTO.ProductStats stats = new StatisticsDTO.ProductStats();
        
        Date today = getToday();
        Date sevenDaysAgo = getDaysAgo(7);
        
        // 总商品数
        stats.setTotalProducts(productRepository.count());
        
        // 在售商品数
        stats.setActiveProducts(productRepository.findAll().stream()
                .filter(p -> p.getStatus() != null && p.getStatus() == 1)
                .count());
        
        // 今日发布商品
        stats.setTodayNewProducts(productRepository.findAll().stream()
                .filter(p -> p.getCreatedAt() != null && p.getCreatedAt().after(today))
                .count());
        
        // 热门分类 TOP10
        stats.setHotCategories(getHotCategories());
        
        // 商品发布趋势
        stats.setProductTrend(getProductTrend(sevenDaysAgo, today));
        
        // 浏览量排行
        stats.setViewRank(getViewRank());
        
        // 收藏量排行
        stats.setFavoriteRank(getFavoriteRank());
        
        return stats;
    }
    
    @Override
    public StatisticsDTO.CampusStats getCampusStats() {
        StatisticsDTO.CampusStats stats = new StatisticsDTO.CampusStats();
        
        // 各校区交易分布
        stats.setCampusDistribution(getCampusDistribution());
        
        // 活动参与统计
        stats.setActivityStats(getActivityStats());
        
        return stats;
    }
    
    // 辅助方法
    private Date getToday() {
        return Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
    
    private Date getDaysAgo(int days) {
        return Date.from(LocalDate.now().minusDays(days).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
    
    private List<StatisticsDTO.TrendData> getTransactionTrend(Date start, Date end) {
        List<StatisticsDTO.TrendData> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            Date dayStart = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date dayEnd = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
            
            long count = transactionRepository.findAll().stream()
                    .filter(t -> t.getCreatedAt() != null 
                            && t.getCreatedAt().after(dayStart) 
                            && t.getCreatedAt().before(dayEnd))
                    .count();
            
            StatisticsDTO.TrendData data = new StatisticsDTO.TrendData();
            data.setDate(date.format(formatter));
            data.setValue(count);
            trend.add(data);
        }
        
        return trend;
    }
    
    private List<StatisticsDTO.TrendData> getAmountTrend(Date start, Date end) {
        List<StatisticsDTO.TrendData> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            Date dayStart = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date dayEnd = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
            
            double amount = transactionRepository.findAll().stream()
                    .filter(t -> t.getCreatedAt() != null 
                            && t.getCreatedAt().after(dayStart) 
                            && t.getCreatedAt().before(dayEnd)
                            && t.getStatus() == 2)
                    .mapToDouble(t -> t.getPrice() != null ? t.getPrice() : 0.0)
                    .sum();
            
            StatisticsDTO.TrendData data = new StatisticsDTO.TrendData();
            data.setDate(date.format(formatter));
            data.setValue((long) amount);
            trend.add(data);
        }
        
        return trend;
    }
    
    private List<StatisticsDTO.TrendData> getUserGrowthTrend(Date start, Date end) {
        List<StatisticsDTO.TrendData> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            Date dayStart = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date dayEnd = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
            
            long count = userRepository.findAll().stream()
                    .filter(u -> u.getCreatedAt() != null 
                            && u.getCreatedAt().after(dayStart) 
                            && u.getCreatedAt().before(dayEnd))
                    .count();
            
            StatisticsDTO.TrendData data = new StatisticsDTO.TrendData();
            data.setDate(date.format(formatter));
            data.setValue(count);
            trend.add(data);
        }
        
        return trend;
    }
    
    private List<StatisticsDTO.DistributionData> getActivityDistribution() {
        List<StatisticsDTO.DistributionData> distribution = new ArrayList<>();
        
        Date sevenDaysAgo = getDaysAgo(7);
        Date thirtyDaysAgo = getDaysAgo(30);
        Date ninetyDaysAgo = getDaysAgo(90);
        
        // 高活跃（最近7天登录）
        Long highActive = userRepository.findAll().stream()
                .filter(u -> u.getLastLogin() != null && u.getLastLogin().after(sevenDaysAgo))
                .count();
        distribution.add(createDistributionData("高活跃", highActive));
        
        // 中活跃（最近30天登录）
        Long mediumActive = userRepository.findAll().stream()
                .filter(u -> u.getLastLogin() != null 
                        && u.getLastLogin().after(thirtyDaysAgo)
                        && !u.getLastLogin().after(sevenDaysAgo))
                .count();
        distribution.add(createDistributionData("中活跃", mediumActive));
        
        // 低活跃（最近90天登录）
        Long lowActive = userRepository.findAll().stream()
                .filter(u -> u.getLastLogin() != null 
                        && u.getLastLogin().after(ninetyDaysAgo)
                        && !u.getLastLogin().after(thirtyDaysAgo))
                .count();
        distribution.add(createDistributionData("低活跃", lowActive));
        
        // 不活跃（超过90天未登录）
        Long inactive = userRepository.count() - highActive - mediumActive - lowActive;
        distribution.add(createDistributionData("不活跃", Math.max(0, inactive)));
        
        return distribution;
    }
    
    private List<StatisticsDTO.CategoryRank> getHotCategories() {
        List<Category> categories = categoryRepository.findAll();
        
        return categories.stream()
                .map(category -> {
                    StatisticsDTO.CategoryRank rank = new StatisticsDTO.CategoryRank();
                    rank.setCategoryId(category.getId());
                    rank.setCategoryName(category.getName());
                    
                    long productCount = productRepository.findAll().stream()
                            .filter(p -> p.getCategory() != null 
                                    && p.getCategory().getId().equals(category.getId()))
                            .count();
                    rank.setProductCount(productCount);
                    
                    long transactionCount = transactionRepository.findAll().stream()
                            .filter(t -> t.getProduct() != null 
                                    && t.getProduct().getCategory() != null
                                    && t.getProduct().getCategory().getId().equals(category.getId())
                                    && t.getStatus() == 2)
                            .count();
                    rank.setTransactionCount(transactionCount);
                    
                    return rank;
                })
                .sorted((a, b) -> Long.compare(b.getProductCount(), a.getProductCount()))
                .limit(10)
                .collect(Collectors.toList());
    }
    
    private List<StatisticsDTO.TrendData> getProductTrend(Date start, Date end) {
        List<StatisticsDTO.TrendData> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            Date dayStart = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date dayEnd = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
            
            long count = productRepository.findAll().stream()
                    .filter(p -> p.getCreatedAt() != null 
                            && p.getCreatedAt().after(dayStart) 
                            && p.getCreatedAt().before(dayEnd))
                    .count();
            
            StatisticsDTO.TrendData data = new StatisticsDTO.TrendData();
            data.setDate(date.format(formatter));
            data.setValue(count);
            trend.add(data);
        }
        
        return trend;
    }
    
    private List<StatisticsDTO.ProductRank> getViewRank() {
        return productRepository.findAll().stream()
                .filter(p -> p.getViewCount() != null)
                .sorted((a, b) -> Integer.compare(
                        b.getViewCount() != null ? b.getViewCount() : 0,
                        a.getViewCount() != null ? a.getViewCount() : 0))
                .limit(10)
                .map(p -> {
                    StatisticsDTO.ProductRank rank = new StatisticsDTO.ProductRank();
                    rank.setProductId(p.getId());
                    rank.setProductName(p.getName());
                    rank.setValue(p.getViewCount().longValue());
                    return rank;
                })
                .collect(Collectors.toList());
    }
    
    private List<StatisticsDTO.ProductRank> getFavoriteRank() {
        return productRepository.findAll().stream()
                .map(p -> {
                    long favoriteCount = favoriteRepository.findAll().stream()
                            .filter(f -> f.getProduct() != null && f.getProduct().getId().equals(p.getId()))
                            .count();
                    
                    StatisticsDTO.ProductRank rank = new StatisticsDTO.ProductRank();
                    rank.setProductId(p.getId());
                    rank.setProductName(p.getName());
                    rank.setValue(favoriteCount);
                    return rank;
                })
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(10)
                .collect(Collectors.toList());
    }
    
    private List<StatisticsDTO.CampusDistribution> getCampusDistribution() {
        List<Campus> campuses = campusRepository.findAll();
        
        return campuses.stream()
                .map(campus -> {
                    StatisticsDTO.CampusDistribution dist = new StatisticsDTO.CampusDistribution();
                    dist.setCampusId(campus.getId());
                    dist.setCampusName(campus.getName());
                    
                    long userCount = userRepository.findAll().stream()
                            .filter(u -> u.getId() != null)
                            .count();
                    dist.setUserCount(userCount);
                    
                    long productCount = productRepository.findAll().stream()
                            .filter(p -> p.getCampusId() != null && p.getCampusId().equals(campus.getId()))
                            .count();
                    dist.setProductCount(productCount);
                    
                    long transactionCount = transactionRepository.findAll().stream()
                            .filter(t -> t.getProduct() != null 
                                    && t.getProduct().getCampusId() != null
                                    && t.getProduct().getCampusId().equals(campus.getId())
                                    && t.getStatus() == 2)
                            .count();
                    dist.setTransactionCount(transactionCount);
                    
                    return dist;
                })
                .collect(Collectors.toList());
    }
    
    private List<StatisticsDTO.ActivityStats> getActivityStats() {
        List<Activity> activities = activityRepository.findAll();
        
        return activities.stream()
                .map(activity -> {
                    StatisticsDTO.ActivityStats stats = new StatisticsDTO.ActivityStats();
                    stats.setActivityId(activity.getId());
                    stats.setActivityName(activity.getName());
                    stats.setParticipantCount(activity.getParticipantCount() != null ? activity.getParticipantCount() : 0);
                    stats.setViewCount(activity.getViewCount() != null ? activity.getViewCount() : 0);
                    return stats;
                })
                .collect(Collectors.toList());
    }
    
    private StatisticsDTO.DistributionData createDistributionData(String name, Long value) {
        StatisticsDTO.DistributionData data = new StatisticsDTO.DistributionData();
        data.setName(name);
        data.setValue(value);
        return data;
    }
}
