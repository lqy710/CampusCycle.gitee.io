package com.campuscycle.repository;

import com.campuscycle.entity.ActivityData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ActivityDataRepository extends JpaRepository<ActivityData, Long> {
    
    // 根据活动ID查询数据
    List<ActivityData> findByActivityId(Long activityId);
    
    // 根据活动ID和日期范围查询数据
    List<ActivityData> findByActivityIdAndDateBetween(Long activityId, LocalDate startDate, LocalDate endDate);
    
    // 根据活动ID和日期查询数据
    ActivityData findByActivityIdAndDate(Long activityId, LocalDate date);
    
    // 根据活动ID删除数据
    void deleteByActivityId(Long activityId);
}