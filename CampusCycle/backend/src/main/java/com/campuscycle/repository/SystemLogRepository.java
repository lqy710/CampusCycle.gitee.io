package com.campuscycle.repository;

import com.campuscycle.entity.SystemLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

/**
 * 系统日志数据访问层
 */
@Repository
public interface SystemLogRepository extends JpaRepository<SystemLog, Long>, JpaSpecificationExecutor<SystemLog> {

    /**
     * 根据日志类型分页查询日志
     * @param logType 日志类型
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> findByLogType(String logType, Pageable pageable);

    /**
     * 根据日期范围查询日志
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> findByCreatedAtBetween(Date startTime, Date endTime, Pageable pageable);

    /**
     * 根据日志类型和日期范围查询日志
     * @param logType 日志类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> findByLogTypeAndCreatedAtBetween(String logType, Date startTime, Date endTime, Pageable pageable);

    /**
     * 根据操作用户名查询日志
     * @param userName 用户名
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> findByUserName(String userName, Pageable pageable);

    /**
     * 按日志类型统计日志数量
     * @return 日志类型统计结果
     */
    @Query("SELECT l.logType, COUNT(l) FROM SystemLog l GROUP BY l.logType")
    java.util.List<Object[]> countByLogType();

    /**
     * 搜索日志内容包含关键字的日志
     * @param keyword 关键字
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    @Query("SELECT l FROM SystemLog l WHERE l.content LIKE %:keyword%")
    Page<SystemLog> searchByContent(@Param("keyword") String keyword, Pageable pageable);
}