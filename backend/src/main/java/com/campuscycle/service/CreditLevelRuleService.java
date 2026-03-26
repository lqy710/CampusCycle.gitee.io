package com.campuscycle.service;

import java.util.List;
import java.util.Map;

public interface CreditLevelRuleService {
    
    List<Map<String, Object>> getAllCreditLevelRules();
    
    void updateCreditLevelRules(List<Map<String, Object>> rules);
    
    void deleteCreditLevelRule(Long id);
}
