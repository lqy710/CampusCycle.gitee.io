package com.campuscycle.service;

import com.campuscycle.entity.SystemLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.Map;

/**
 * 系统日志服务层接口
 */
public interface SystemLogService {

    /**
     * 保存系统日志
     * @param log 系统日志对象
     * @return 保存后的系统日志
     */
    SystemLog saveLog(SystemLog log);

    /**
     * 批量保存系统日志
     * @param logs 系统日志列表
     * @return 保存后的系统日志列表
     */
    Iterable<SystemLog> saveLogs(Iterable<SystemLog> logs);

    /**
     * 根据ID获取系统日志
     * @param id 日志ID
     * @return 系统日志对象
     */
    SystemLog getLogById(Long id);

    /**
     * 分页获取所有系统日志
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> getAllLogs(Pageable pageable);

    /**
     * 获取所有系统日志（不分页）
     * @return 日志列表
     */
    Iterable<SystemLog> getAllLogs();

    /**
     * 根据条件获取系统日志（不分页）
     * @param logType 日志类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param keyword 关键字
     * @return 日志列表
     */
    Iterable<SystemLog> getLogsByConditions(String logType, Date startTime, Date endTime, String keyword);

    /**
     * 根据日志类型分页查询日志
     * @param logType 日志类型
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> getLogsByType(String logType, Pageable pageable);

    /**
     * 根据日期范围分页查询日志
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> getLogsByDateRange(Date startTime, Date endTime, Pageable pageable);

    /**
     * 根据日志类型和日期范围查询日志
     * @param logType 日志类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> getLogsByTypeAndDateRange(String logType, Date startTime, Date endTime, Pageable pageable);

    /**
     * 根据用户名分页查询日志
     * @param userName 用户名
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> getLogsByUserName(String userName, Pageable pageable);

    /**
     * 根据关键字搜索日志
     * @param keyword 关键字
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    Page<SystemLog> searchLogs(String keyword, Pageable pageable);

    /**
     * 统计日志类型分布
     * @return 日志类型统计结果
     */
    Map<String, Long> countByLogType();

    /**
     * 删除指定日期之前的日志
     * @param beforeDate 指定日期
     * @return 删除的日志数量
     */
    long deleteLogsBefore(Date beforeDate);

    /**
     * 删除指定类型的日志
     * @param logType 日志类型
     * @return 删除的日志数量
     */
    long deleteLogsByType(String logType);

    /**
     * 删除指定ID的日志
     * @param id 日志ID
     */
    void deleteLogById(Long id);

    /**
     * 记录操作日志
     * @param userId 用户ID
     * @param userName 用户名
     * @param content 日志内容
     * @param ip IP地址
     * @param method 操作方法
     * @param params 操作参数
     */
    void recordOperationLog(Long userId, String userName, String content, String ip, String method, String params);

    /**
     * 记录错误日志
     * @param content 日志内容
     * @param ip IP地址
     * @param method 操作方法
     * @param params 操作参数
     * @param errorDetail 错误详情
     */
    void recordErrorLog(String content, String ip, String method, String params, String errorDetail);

    /**
     * 记录系统日志
     * @param content 日志内容
     */
    void recordSystemLog(String content);
}
