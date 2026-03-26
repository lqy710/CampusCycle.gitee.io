package com.campuscycle.repository;

import com.campuscycle.entity.AiChatHistory;
import com.campuscycle.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AI聊天历史Repository
 */
@Repository
public interface AiChatHistoryRepository extends JpaRepository<AiChatHistory, Long> {
    
    /**
     * 根据用户ID查询聊天历史
     */
    List<AiChatHistory> findByUserOrderByCreatedAtDesc(User user);
    
    /**
     * 根据用户ID查询聊天历史
     */
    List<AiChatHistory> findByUserId(Long userId);
    
    /**
     * 根据用户ID删除聊天历史
     */
    void deleteByUser(User user);
}