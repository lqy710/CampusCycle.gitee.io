package com.campuscycle.repository;

import com.campuscycle.entity.SearchHistory;
import com.campuscycle.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * 搜索历史Repository
 */
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    
    /**
     * 根据用户获取搜索历史
     * @param user 用户
     * @return 搜索历史列表
     */
    List<SearchHistory> findByUserOrderBySearchTimeDesc(User user);
    
    /**
     * 删除用户的搜索历史
     * @param user 用户
     */
    void deleteByUser(User user);
    
    /**
     * 获取热门搜索关键词
     * @param limit 数量限制
     * @return 热门搜索关键词列表
     */
    @Query(value = "SELECT keyword, COUNT(*) as count FROM t_search_history GROUP BY keyword ORDER BY count DESC LIMIT ?1", nativeQuery = true)
    List<Object[]> findHotKeywords(int limit);
    
    /**
     * 查找用户是否已经搜索过某个关键词
     * @param user 用户
     * @param keyword 搜索关键词
     * @return 搜索历史记录
     */
    SearchHistory findByUserAndKeyword(User user, String keyword);
    
    /**
     * 获取用户最近的搜索历史记录
     * @param user 用户
     * @param limit 数量限制
     * @return 搜索历史记录列表
     */
    List<SearchHistory> findTop10ByUserOrderBySearchTimeDesc(User user);
    
    /**
     * 根据关键词前缀查找搜索建议
     * @param keyword 关键词前缀
     * @param limit 数量限制
     * @return 搜索建议列表
     */
    @Query(value = "SELECT keyword, COUNT(*) as count FROM t_search_history WHERE keyword LIKE ?1 || '%' GROUP BY keyword ORDER BY count DESC LIMIT ?2", nativeQuery = true)
    List<Object[]> findSuggestionsByKeyword(String keyword, int limit);
}
