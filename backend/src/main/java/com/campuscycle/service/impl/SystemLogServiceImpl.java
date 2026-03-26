package com.campuscycle.service.impl;

import com.campuscycle.entity.SystemLog;
import com.campuscycle.repository.SystemLogRepository;
import com.campuscycle.service.SystemLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统日志服务层实现类
 */
@Service
public class SystemLogServiceImpl implements SystemLogService {

    @Autowired
    private SystemLogRepository systemLogRepository;

    /**
     * 保存系统日志
     * @param log 系统日志对象
     * @return 保存后的系统日志
     */
    @Override
    public SystemLog saveLog(SystemLog log) {
        return systemLogRepository.save(log);
    }

    /**
     * 批量保存系统日志
     * @param logs 系统日志列表
     * @return 保存后的系统日志列表
     */
    @Override
    public Iterable<SystemLog> saveLogs(Iterable<SystemLog> logs) {
        return systemLogRepository.saveAll(logs);
    }

    /**
     * 根据ID获取系统日志
     * @param id 日志ID
     * @return 系统日志对象
     */
    @Override
    public SystemLog getLogById(Long id) {
        return systemLogRepository.findById(id).orElse(null);
    }

    /**
     * 分页获取所有系统日志
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    @Override
    public Page<SystemLog> getAllLogs(Pageable pageable) {
        return systemLogRepository.findAll(pageable);
    }

    /**
     * 获取所有系统日志（不分页）
     * @return 日志列表
     */
    @Override
    public Iterable<SystemLog> getAllLogs() {
        return systemLogRepository.findAll();
    }

    /**
     * 根据条件获取系统日志（不分页）
     * @param logType 日志类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param keyword 关键字
     * @return 日志列表
     */
    @Override
    public Iterable<SystemLog> getLogsByConditions(String logType, Date startTime, Date endTime, String keyword) {
        // 这里需要根据条件组合查询日志
        // 由于JpaRepository没有直接提供这些方法，我们需要使用JpaSpecificationExecutor
        // 暂时使用分页查询的方式，设置一个较大的页大小
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 10000);
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 搜索关键字
            return systemLogRepository.searchByContent(keyword, pageable).getContent();
        } else if (logType != null && !logType.trim().isEmpty()) {
            if (startTime != null && endTime != null) {
                // 按日志类型和日期范围查询
                return systemLogRepository.findByLogTypeAndCreatedAtBetween(logType, startTime, endTime, pageable).getContent();
            } else {
                // 只按日志类型查询
                return systemLogRepository.findByLogType(logType, pageable).getContent();
            }
        } else if (startTime != null && endTime != null) {
            // 只按日期范围查询
            return systemLogRepository.findByCreatedAtBetween(startTime, endTime, pageable).getContent();
        } else {
            // 获取所有日志
            return systemLogRepository.findAll(pageable).getContent();
        }
    }

    /**
     * 根据日志类型分页查询日志
     * @param logType 日志类型
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    @Override
    public Page<SystemLog> getLogsByType(String logType, Pageable pageable) {
        return systemLogRepository.findByLogType(logType, pageable);
    }

    /**
     * 根据日期范围分页查询日志
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    @Override
    public Page<SystemLog> getLogsByDateRange(Date startTime, Date endTime, Pageable pageable) {
        return systemLogRepository.findByCreatedAtBetween(startTime, endTime, pageable);
    }

    /**
     * 根据日志类型和日期范围查询日志
     * @param logType 日志类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    @Override
    public Page<SystemLog> getLogsByTypeAndDateRange(String logType, Date startTime, Date endTime, Pageable pageable) {
        return systemLogRepository.findByLogTypeAndCreatedAtBetween(logType, startTime, endTime, pageable);
    }

    /**
     * 根据用户名分页查询日志
     * @param userName 用户名
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    @Override
    public Page<SystemLog> getLogsByUserName(String userName, Pageable pageable) {
        return systemLogRepository.findByUserName(userName, pageable);
    }

    /**
     * 根据关键字搜索日志
     * @param keyword 关键字
     * @param pageable 分页参数
     * @return 分页日志列表
     */
    @Override
    public Page<SystemLog> searchLogs(String keyword, Pageable pageable) {
        return systemLogRepository.searchByContent(keyword, pageable);
    }

    /**
     * 统计日志类型分布
     * @return 日志类型统计结果
     */
    @Override
    public Map<String, Long> countByLogType() {
        Map<String, Long> result = new HashMap<>();
        for (Object[] obj : systemLogRepository.countByLogType()) {
            String logType = (String) obj[0];
            Long count = (Long) obj[1];
            result.put(logType, count);
        }
        return result;
    }

    /**
     * 删除指定日期之前的日志
     * @param beforeDate 指定日期
     * @return 删除的日志数量
     */
    @Override
    public long deleteLogsBefore(Date beforeDate) {
        // 这里需要实现删除指定日期之前的日志
        // 由于JPA Repository没有直接提供此方法，我们需要使用自定义查询
        // 暂时返回0，表示未实现
        return 0;
    }

    /**
     * 删除指定类型的日志
     * @param logType 日志类型
     * @return 删除的日志数量
     */
    @Override
    public long deleteLogsByType(String logType) {
        // 这里需要实现删除指定类型的日志
        // 由于JPA Repository没有直接提供此方法，我们需要使用自定义查询
        // 暂时返回0，表示未实现
        return 0;
    }

    /**
     * 删除指定ID的日志
     * @param id 日志ID
     */
    @Override
    public void deleteLogById(Long id) {
        systemLogRepository.deleteById(id);
    }

    /**
     * 记录操作日志
     * @param userId 用户ID
     * @param userName 用户名
     * @param content 日志内容
     * @param ip IP地址
     * @param method 操作方法
     * @param params 操作参数
     */
    @Override
    public void recordOperationLog(Long userId, String userName, String content, String ip, String method, String params) {
        SystemLog log = new SystemLog();
        log.setLogType("operation");
        log.setContent(content);
        log.setUserId(userId);
        log.setUserName(userName);
        log.setIp(ip);
        log.setMethod(method);
        log.setParams(params);
        systemLogRepository.save(log);
    }

    /**
     * 记录错误日志
     * @param content 日志内容
     * @param ip IP地址
     * @param method 操作方法
     * @param params 操作参数
     * @param errorDetail 错误详情
     */
    @Override
    public void recordErrorLog(String content, String ip, String method, String params, String errorDetail) {
        SystemLog log = new SystemLog();
        log.setLogType("error");
        log.setContent(content);
        log.setIp(ip);
        log.setMethod(method);
        log.setParams(params);
        log.setErrorDetail(errorDetail);
        systemLogRepository.save(log);
    }

    /**
     * 记录系统日志
     * @param content 日志内容
     */
    @Override
    public void recordSystemLog(String content) {
        SystemLog log = new SystemLog();
        log.setLogType("system");
        log.setContent(content);
        log.setUserName("system");
        systemLogRepository.save(log);
    }
}
