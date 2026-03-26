package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.UserCreditDTO;
import com.campuscycle.entity.CreditRecord;
import com.campuscycle.entity.Review;
import com.campuscycle.entity.User;
import com.campuscycle.entity.UserCredit;
import com.campuscycle.repository.CreditRecordRepository;
import com.campuscycle.repository.UserCreditRepository;
import com.campuscycle.service.CreditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 信用服务实现
 */
@Service
public class CreditServiceImpl implements CreditService {
    
    @Autowired
    private UserCreditRepository userCreditRepository;
    
    @Autowired
    private CreditRecordRepository creditRecordRepository;
    
    @Override
    public UserCreditDTO getUserCredit(User user) throws BusinessException {
        UserCredit userCredit = userCreditRepository.findByUserId(user.getId());
        if (userCredit == null) {
            // 为新用户创建默认信用记录
            userCredit = createDefaultUserCredit(user);
        }
        return convertToDTO(userCredit, user);
    }
    
    @Override
    public UserCreditDTO getUserCreditById(Long userId) throws BusinessException {
        UserCredit userCredit = userCreditRepository.findByUserId(userId);
        if (userCredit == null) {
            // 为新用户创建默认信用记录
            User user = new User();
            user.setId(userId);
            user.setUsername("用户" + userId); // 实际项目中应该从数据库查询
            userCredit = createDefaultUserCredit(user);
        }
        // 这里需要获取用户信息，实际项目中可能需要从数据库查询
        User user = new User();
        user.setId(userId);
        user.setUsername("用户" + userId); // 实际项目中应该从数据库查询
        return convertToDTO(userCredit, user);
    }
    
    @Override
    @Transactional
    public void updateCreditByReview(Review review) throws BusinessException {
        User reviewee = review.getReviewee();
        UserCredit userCredit = userCreditRepository.findByUserId(reviewee.getId());
        
        if (userCredit == null) {
            userCredit = createDefaultUserCredit(reviewee);
        }
        
        // 计算信用分变化
        int rating = review.getRating();
        int scoreChange = calculateScoreChange(rating, review);
        
        // 更新信用分
        int newScore = userCredit.getCurrentScore() + scoreChange;
        newScore = Math.max(0, Math.min(100, newScore)); // 信用分范围限制在0-100
        
        // 计算新的信用等级
        String newLevel = calculateCreditLevel(newScore);
        
        // 更新评价统计
        userCredit.setTotalEvaluations(userCredit.getTotalEvaluations() + 1);
        if (rating >= 4) {
            userCredit.setPositiveEvaluations(userCredit.getPositiveEvaluations() + 1);
        } else if (rating <= 2) {
            userCredit.setNegativeEvaluations(userCredit.getNegativeEvaluations() + 1);
        }
        
        // 更新信用信息
        userCredit.setCurrentScore(newScore);
        userCredit.setCurrentLevel(newLevel);
        userCredit.setLastUpdateTime(new Date());
        userCreditRepository.save(userCredit);
        
        // 创建信用记录
        CreditRecord creditRecord = new CreditRecord();
        creditRecord.setUser(reviewee);
        creditRecord.setCreditScore(newScore);
        creditRecord.setCreditLevel(newLevel);
        creditRecord.setChangeReason("交易评价：" + rating + "星评价");
        creditRecord.setChangeAmount(scoreChange);
        creditRecordRepository.save(creditRecord);
    }
    
    @Override
    public String calculateCreditLevel(int score) {
        if (score >= 90) {
            return "优秀";
        } else if (score >= 80) {
            return "良好";
        } else if (score >= 60) {
            return "一般";
        } else if (score >= 40) {
            return "较差";
        } else {
            return "差";
        }
    }
    
    @Override
    public List<Object> getUserCreditRecords(User user, int page, int size) throws BusinessException {
        Pageable pageable = PageRequest.of(page - 1, size);
        List<CreditRecord> records = creditRecordRepository.findByUserWithPagination(user, pageable);
        
        List<Object> result = new ArrayList<>();
        for (CreditRecord record : records) {
            Map<String, Object> recordMap = new HashMap<>();
            recordMap.put("id", record.getId());
            recordMap.put("creditScore", record.getCreditScore());
            recordMap.put("creditLevel", record.getCreditLevel());
            recordMap.put("changeReason", record.getChangeReason());
            recordMap.put("changeAmount", record.getChangeAmount());
            recordMap.put("createTime", record.getCreateTime());
            result.add(recordMap);
        }
        
        return result;
    }
    
    @Override
    public List<Object> getCreditLevelRules() {
        List<Object> rules = new ArrayList<>();
        
        Map<String, Object> rule1 = new HashMap<>();
        rule1.put("minScore", 90);
        rule1.put("maxScore", 100);
        rule1.put("level", "优秀");
        rule1.put("description", "信用极好，值得信赖");
        rules.add(rule1);
        
        Map<String, Object> rule2 = new HashMap<>();
        rule2.put("minScore", 80);
        rule2.put("maxScore", 89);
        rule2.put("level", "良好");
        rule2.put("description", "信用良好，交易安全");
        rules.add(rule2);
        
        Map<String, Object> rule3 = new HashMap<>();
        rule3.put("minScore", 60);
        rule3.put("maxScore", 79);
        rule3.put("level", "一般");
        rule3.put("description", "信用一般，建议谨慎交易");
        rules.add(rule3);
        
        Map<String, Object> rule4 = new HashMap<>();
        rule4.put("minScore", 40);
        rule4.put("maxScore", 59);
        rule4.put("level", "较差");
        rule4.put("description", "信用较差，需注意交易风险");
        rules.add(rule4);
        
        Map<String, Object> rule5 = new HashMap<>();
        rule5.put("minScore", 0);
        rule5.put("maxScore", 39);
        rule5.put("level", "差");
        rule5.put("description", "信用极差，建议避免交易");
        rules.add(rule5);
        
        return rules;
    }
    
    @Override
    public UserCreditDTO convertToDTO(UserCredit userCredit, User user) {
        UserCreditDTO dto = new UserCreditDTO();
        dto.setUserId(userCredit.getUserId());
        dto.setUsername(user.getUsername());
        dto.setCurrentScore(userCredit.getCurrentScore());
        dto.setCurrentLevel(userCredit.getCurrentLevel());
        dto.setLastUpdateTime(userCredit.getLastUpdateTime());
        dto.setTotalEvaluations(userCredit.getTotalEvaluations());
        dto.setPositiveEvaluations(userCredit.getPositiveEvaluations());
        dto.setNegativeEvaluations(userCredit.getNegativeEvaluations());
        
        // 计算好评率
        if (userCredit.getTotalEvaluations() > 0) {
            double positiveRate = (double) userCredit.getPositiveEvaluations() / userCredit.getTotalEvaluations() * 100;
            dto.setPositiveRate(Math.round(positiveRate * 100) / 100.0);
        } else {
            dto.setPositiveRate(0.0);
        }
        
        return dto;
    }
    
    /**
     * 创建默认用户信用信息
     */
    private UserCredit createDefaultUserCredit(User user) {
        UserCredit userCredit = new UserCredit();
        userCredit.setUserId(user.getId());
        userCredit.setCurrentScore(100); // 默认初始信用分
        userCredit.setCurrentLevel("优秀"); // 默认初始信用等级
        userCredit.setLastUpdateTime(new Date());
        userCredit.setTotalEvaluations(0);
        userCredit.setPositiveEvaluations(0);
        userCredit.setNegativeEvaluations(0);
        return userCreditRepository.save(userCredit);
    }
    
    /**
     * 计算信用分变化
     */
    private int calculateScoreChange(int rating, Review review) {
        int scoreChange = 0;
        
        // 基础评分变化
        switch (rating) {
            case 5:
                scoreChange = 5;
                break;
            case 4:
                scoreChange = 3;
                break;
            case 3:
                scoreChange = 1;
                break;
            case 2:
                scoreChange = -3;
                break;
            case 1:
                scoreChange = -5;
                break;
        }
        
        // 额外加分因素
        // 评价内容详细程度（内容长度超过50字）
        if (review.getContent() != null && review.getContent().length() > 50) {
            scoreChange += 1;
        }
        
        // 评价图片（有图片）
        if (review.getImages() != null && !review.getImages().isEmpty()) {
            scoreChange += 1;
        }
        
        return scoreChange;
    }
    
    @Override
    public java.util.Map<String, Object> getCreditStats() {
        java.util.Map<String, Object> stats = new HashMap<>();
        
        List<UserCredit> allCredits = userCreditRepository.findAll();
        
        int totalUsers = allCredits.size();
        int excellentCount = 0;
        int goodCount = 0;
        int averageCount = 0;
        int poorCount = 0;
        int badCount = 0;
        double totalScore = 0;
        
        for (UserCredit credit : allCredits) {
            totalScore += credit.getCurrentScore();
            
            String level = credit.getCurrentLevel();
            switch (level) {
                case "优秀":
                    excellentCount++;
                    break;
                case "良好":
                    goodCount++;
                    break;
                case "一般":
                    averageCount++;
                    break;
                case "较差":
                    poorCount++;
                    break;
                case "差":
                    badCount++;
                    break;
            }
        }
        
        double avgScore = totalUsers > 0 ? totalScore / totalUsers : 0;
        
        stats.put("totalUsers", totalUsers);
        stats.put("averageScore", Math.round(avgScore * 100) / 100.0);
        stats.put("excellentCount", excellentCount);
        stats.put("goodCount", goodCount);
        stats.put("averageCount", averageCount);
        stats.put("poorCount", poorCount);
        stats.put("badCount", badCount);
        
        return stats;
    }
    
    @Override
    public java.util.Map<String, Object> getAllCreditRecords(int page, int size, String searchQuery) {
        Pageable pageable = PageRequest.of(page - 1, size);
        List<CreditRecord> records;
        
        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            records = creditRecordRepository.findByUsernameExact(searchQuery, pageable);
        } else {
            records = creditRecordRepository.findAllWithPagination(pageable);
        }
        
        List<java.util.Map<String, Object>> result = new ArrayList<>();
        for (CreditRecord record : records) {
            java.util.Map<String, Object> recordMap = new HashMap<>();
            recordMap.put("id", record.getId());
            recordMap.put("userId", record.getUser().getId());
            recordMap.put("username", record.getUser().getUsername());
            recordMap.put("userAvatar", record.getUser().getAvatar());
            recordMap.put("creditScore", record.getCreditScore());
            recordMap.put("creditLevel", record.getCreditLevel());
            recordMap.put("changeReason", record.getChangeReason());
            recordMap.put("changeAmount", record.getChangeAmount());
            recordMap.put("createTime", record.getCreateTime());
            result.add(recordMap);
        }
        
        java.util.Map<String, Object> response = new HashMap<>();
        response.put("list", result);
        response.put("total", result.size());
        
        return response;
    }
}