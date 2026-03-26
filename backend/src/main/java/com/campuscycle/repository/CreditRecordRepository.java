package com.campuscycle.repository;

import com.campuscycle.entity.CreditRecord;
import com.campuscycle.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 信用记录仓库
 */
public interface CreditRecordRepository extends JpaRepository<CreditRecord, Long> {
    
    /**
     * 根据用户获取信用记录列表
     */
    List<CreditRecord> findByUserOrderByCreateTimeDesc(User user);
    
    /**
     * 根据用户获取信用记录列表（分页）
     */
    @Query("SELECT cr FROM CreditRecord cr WHERE cr.user = :user ORDER BY cr.createTime DESC")
    List<CreditRecord> findByUserWithPagination(@Param("user") User user, 
                                               org.springframework.data.domain.Pageable pageable);
    
    /**
     * 获取所有信用记录（分页）
     */
    @Query("SELECT cr FROM CreditRecord cr ORDER BY cr.createTime DESC")
    List<CreditRecord> findAllWithPagination(org.springframework.data.domain.Pageable pageable);
    
    /**
     * 根据用户名搜索信用记录（分页）
     */
    @Query("SELECT cr FROM CreditRecord cr WHERE cr.user.username LIKE :username% ORDER BY cr.createTime DESC")
    List<CreditRecord> findByUsernameWithPagination(@Param("username") String username, 
                                               org.springframework.data.domain.Pageable pageable);
    
    /**
     * 根据用户名精确搜索信用记录（分页）
     */
    @Query("SELECT cr FROM CreditRecord cr WHERE cr.user.username = :username ORDER BY cr.createTime DESC")
    List<CreditRecord> findByUsernameExact(@Param("username") String username, 
                                               org.springframework.data.domain.Pageable pageable);
}