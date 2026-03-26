package com.campuscycle.repository;

import com.campuscycle.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 系统配置数据访问层
 */
@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, Long> {
    
    /**
     * 根据配置键查询配置
     * @param configKey 配置键
     * @return 配置对象
     */
    Optional<SystemConfig> findByConfigKey(String configKey);
    
    /**
     * 根据配置键删除配置
     * @param configKey 配置键
     */
    void deleteByConfigKey(String configKey);
    
    /**
     * 根据状态查询配置列表
     * @param status 状态：0-禁用 1-启用
     * @return 配置列表
     */
    Iterable<SystemConfig> findByStatusOrderBySortAsc(Integer status);
}