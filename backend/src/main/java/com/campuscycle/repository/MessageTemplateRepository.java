package com.campuscycle.repository;

import com.campuscycle.entity.MessageTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 消息模板Repository
 */
@Repository
public interface MessageTemplateRepository extends JpaRepository<MessageTemplate, Long> {
    
    /**
     * 根据模板编码查询模板
     */
    MessageTemplate findByCode(String code);
    
    /**
     * 根据类型查询模板列表
     */
    List<MessageTemplate> findByType(String type);
    
    /**
     * 检查模板编码是否存在
     */
    boolean existsByCode(String code);
}
