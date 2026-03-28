package com.campuscycle.repository;

import com.campuscycle.entity.Statistics;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 统计数据Repository
 */
public interface StatisticsRepository extends JpaRepository<Statistics, Long> {
}
