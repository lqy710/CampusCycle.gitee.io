package com.campuscycle.repository;

import com.campuscycle.entity.UserCredit;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 用户信用仓库
 */
public interface UserCreditRepository extends JpaRepository<UserCredit, Long> {
    
    /**
     * 根据用户ID获取信用信息
     */
    UserCredit findByUserId(Long userId);
    
    /**
     * 根据用户ID删除信用信息
     */
    void deleteByUserId(Long userId);
}