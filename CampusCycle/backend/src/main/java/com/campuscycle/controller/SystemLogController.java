package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.SystemLog;
import com.campuscycle.service.SystemLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

/**
 * 系统日志控制器
 */
@RestController
@RequestMapping("/api/admin/logs")
@PreAuthorize("hasRole('ADMIN')") // 只有管理员可以访问这些接口
public class SystemLogController {

    @Autowired
    private SystemLogService systemLogService;

    /**
     * 分页获取系统日志
     * @param page 页码，从0开始
     * @param size 每页大小
     * @param logType 日志类型，可选
     * @param startTime 开始时间，可选
     * @param endTime 结束时间，可选
     * @param keyword 搜索关键字，可选
     * @return 分页日志列表
     */
    @GetMapping
    public ResponseEntity<ResponseResult<Page<SystemLog>>> getSystemLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime,
            @RequestParam(required = false) String keyword) {

        // 构建分页参数，按创建时间倒序排序
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<SystemLog> logs;

        // 根据不同的查询条件获取日志
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 搜索关键字
            logs = systemLogService.searchLogs(keyword, pageable);
        } else if (logType != null && !logType.trim().isEmpty()) {
            if (startTime != null && endTime != null) {
                // 按日志类型和日期范围查询
                logs = systemLogService.getLogsByTypeAndDateRange(logType, startTime, endTime, pageable);
            } else {
                // 只按日志类型查询
                logs = systemLogService.getLogsByType(logType, pageable);
            }
        } else if (startTime != null && endTime != null) {
            // 只按日期范围查询
            logs = systemLogService.getLogsByDateRange(startTime, endTime, pageable);
        } else {
            // 获取所有日志
            logs = systemLogService.getAllLogs(pageable);
        }

        return ResponseEntity.ok(ResponseResult.success(logs));
    }

    /**
     * 获取日志类型统计
     * @return 日志类型统计结果
     */
    @GetMapping("/stats")
    public ResponseEntity<ResponseResult<Map<String, Long>>> getLogStats() {
        Map<String, Long> stats = systemLogService.countByLogType();
        return ResponseEntity.ok(ResponseResult.success(stats));
    }

    /**
     * 根据ID获取日志详情
     * @param id 日志ID
     * @return 日志详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ResponseResult<SystemLog>> getLogById(@PathVariable Long id) {
        SystemLog log = systemLogService.getLogById(id);
        return ResponseEntity.ok(ResponseResult.success(log));
    }

    /**
     * 删除日志
     * @param id 日志ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseResult<String>> deleteLog(@PathVariable Long id) {
        systemLogService.deleteLogById(id);
        return ResponseEntity.ok(ResponseResult.success("日志删除成功"));
    }

    /**
     * 批量删除日志
     * @param ids 日志ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    public ResponseEntity<ResponseResult<String>> batchDeleteLogs(@RequestBody Long[] ids) {
        for (Long id : ids) {
            systemLogService.deleteLogById(id);
        }
        return ResponseEntity.ok(ResponseResult.success("日志批量删除成功"));
    }

    /**
     * 清理指定日期之前的日志
     * @param beforeDate 指定日期
     * @return 清理结果
     */
    @DeleteMapping("/clean")
    public ResponseEntity<ResponseResult<String>> cleanLogs(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date beforeDate) {
        long deletedCount = systemLogService.deleteLogsBefore(beforeDate);
        return ResponseEntity.ok(ResponseResult.success("成功清理" + deletedCount + "条日志"));
    }
}
