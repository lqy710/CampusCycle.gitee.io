package com.campuscycle.repository;

import com.campuscycle.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    
    // 分页查询活动（支持筛选）
    @Query("SELECT a FROM Activity a WHERE " +
           "(:status IS NULL OR :status = '' OR a.status = :status) AND " +
           "(:type IS NULL OR :type = '' OR a.type = :type) AND " +
           "(:keyword IS NULL OR :keyword = '' OR a.name LIKE %:keyword% OR a.description LIKE %:keyword%)")
    Page<Activity> findActivitiesWithFilters(
        @Param("status") String status,
        @Param("type") String type,
        @Param("keyword") String keyword,
        Pageable pageable
    );
    
    // 查询即将开始的活动
    @Query("SELECT a FROM Activity a WHERE a.status = 'published' AND a.startTime > :now ORDER BY a.startTime ASC")
    List<Activity> findUpcomingActivities(@Param("now") LocalDateTime now);
    
    // 查询进行中的活动
    @Query("SELECT a FROM Activity a WHERE a.status = 'published' AND a.startTime <= :now AND a.endTime >= :now ORDER BY a.startTime ASC")
    List<Activity> findOngoingActivities(@Param("now") LocalDateTime now);
    
    // 查询已结束的活动
    @Query("SELECT a FROM Activity a WHERE a.status = 'published' AND a.endTime < :now ORDER BY a.endTime DESC")
    List<Activity> findEndedActivities(@Param("now") LocalDateTime now);
    
    // 搜索活动
    @Query("SELECT a FROM Activity a WHERE a.status = 'published' AND (a.name LIKE %:keyword% OR a.description LIKE %:keyword%) ORDER BY a.createTime DESC")
    List<Activity> searchActivities(@Param("keyword") String keyword);
    
    // 查询热门活动（根据参与人数和点赞数，只返回未结束的活动）
    @Query("SELECT a FROM Activity a WHERE a.status = 'published' AND a.endTime >= :now ORDER BY (a.participantCount + a.likeCount) DESC")
    List<Activity> findPopularActivities(@Param("now") LocalDateTime now);
    
    // 查询最新活动
    List<Activity> findByStatusOrderByCreateTimeDesc(String status);
}
