package com.campuscycle.service.impl;

import com.campuscycle.entity.CreditLevelRule;
import com.campuscycle.repository.CreditLevelRuleRepository;
import com.campuscycle.service.CreditLevelRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CreditLevelRuleServiceImpl implements CreditLevelRuleService {
    
    @Autowired
    private CreditLevelRuleRepository creditLevelRuleRepository;
    
    @Override
    public List<Map<String, Object>> getAllCreditLevelRules() {
        List<CreditLevelRule> rules = creditLevelRuleRepository.findByStatusOrderBySortAsc(1);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (CreditLevelRule rule : rules) {
            Map<String, Object> ruleMap = new HashMap<>();
            ruleMap.put("id", rule.getId());
            ruleMap.put("name", rule.getLevelName());
            ruleMap.put("minScore", rule.getMinScore());
            ruleMap.put("maxScore", rule.getMaxScore());
            ruleMap.put("description", rule.getDescription());
            result.add(ruleMap);
        }
        
        return result;
    }
    
    @Override
    @Transactional
    public void updateCreditLevelRules(List<Map<String, Object>> rules) {
        for (Map<String, Object> ruleData : rules) {
            Long id = ruleData.containsKey("id") ? ((Number) ruleData.get("id")).longValue() : null;
            String name = (String) ruleData.get("name");
            Integer minScore = ((Number) ruleData.get("minScore")).intValue();
            Integer maxScore = ((Number) ruleData.get("maxScore")).intValue();
            String description = (String) ruleData.get("description");
            
            CreditLevelRule rule;
            if (id != null) {
                rule = creditLevelRuleRepository.findById(id).orElse(null);
                if (rule != null) {
                    rule.setLevelName(name);
                    rule.setMinScore(minScore);
                    rule.setMaxScore(maxScore);
                    rule.setDescription(description);
                    creditLevelRuleRepository.save(rule);
                } else {
                    rule = new CreditLevelRule();
                    rule.setLevelName(name);
                    rule.setMinScore(minScore);
                    rule.setMaxScore(maxScore);
                    rule.setDescription(description);
                    rule.setSort(1);
                    rule.setStatus(1);
                    creditLevelRuleRepository.save(rule);
                }
            } else {
                rule = new CreditLevelRule();
                rule.setLevelName(name);
                rule.setMinScore(minScore);
                rule.setMaxScore(maxScore);
                rule.setDescription(description);
                rule.setSort(1);
                rule.setStatus(1);
                creditLevelRuleRepository.save(rule);
            }
        }
    }
    
    @Override
    public void deleteCreditLevelRule(Long id) {
        creditLevelRuleRepository.deleteById(id);
    }
}
