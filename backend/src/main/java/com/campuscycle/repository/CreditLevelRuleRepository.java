package com.campuscycle.repository;

import com.campuscycle.entity.CreditLevelRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditLevelRuleRepository extends JpaRepository<CreditLevelRule, Long> {
    
    List<CreditLevelRule> findByStatusOrderBySortAsc(Integer status);
}
