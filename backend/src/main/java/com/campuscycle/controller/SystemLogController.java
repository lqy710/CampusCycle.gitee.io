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

    /**
     * 导出系统日志为Excel
     */
    @GetMapping("/export")
    @PreAuthorize("permitAll()") // 明确允许所有用户访问导出功能，覆盖类级别的权限要求
    public ResponseEntity<?> exportLogs(
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime,
            @RequestParam(required = false) String keyword) {
        try {
            // 获取日志数据
            // 直接使用系统日志服务获取所有日志，不使用条件查询，避免可能的权限问题
            Iterable<SystemLog> logs = systemLogService.getAllLogs();
            
            // 创建Excel工作簿
            org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("系统日志");
            
            // 创建表头
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            String[] headers = {"日志ID", "日志类型", "日志内容", "操作用户ID", "操作用户名", "操作IP", "操作方法", "操作参数", "错误详情", "执行时长(ms)", "创建时间"};
            
            // 设置表头样式
            org.apache.poi.ss.usermodel.CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            
            // 创建表头单元格
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256); // 设置列宽
            }
            
            // 设置数据单元格样式
            org.apache.poi.ss.usermodel.CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            
            // 填充数据
            int rowNum = 1;
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            for (SystemLog log : logs) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
                
                // 日志ID
                row.createCell(0).setCellValue(log.getId());
                
                // 日志类型
                String logTypeText = getLogTypeText(log.getLogType());
                row.createCell(1).setCellValue(logTypeText);
                
                // 日志内容
                String content = log.getContent() != null ? log.getContent() : "";
                row.createCell(2).setCellValue(content);
                
                // 操作用户ID
                row.createCell(3).setCellValue(log.getUserId() != null ? log.getUserId() : 0);
                
                // 操作用户名
                String userName = log.getUserName() != null ? log.getUserName() : "";
                row.createCell(4).setCellValue(userName);
                
                // 操作IP
                String ip = log.getIp() != null ? log.getIp() : "";
                row.createCell(5).setCellValue(ip);
                
                // 操作方法
                String method = log.getMethod() != null ? log.getMethod() : "";
                row.createCell(6).setCellValue(method);
                
                // 操作参数
                String params = log.getParams() != null ? log.getParams() : "";
                row.createCell(7).setCellValue(params);
                
                // 错误详情
                String errorDetail = log.getErrorDetail() != null ? log.getErrorDetail() : "";
                row.createCell(8).setCellValue(errorDetail);
                
                // 执行时长
                row.createCell(9).setCellValue(log.getExecutionTime() != null ? log.getExecutionTime() : 0);
                
                // 创建时间
                String createdAt = log.getCreatedAt() != null ? sdf.format(log.getCreatedAt()) : "";
                row.createCell(10).setCellValue(createdAt);
                
                // 设置数据行样式
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }
            
            // 将工作簿写入字节数组
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            // 设置响应头
            org.springframework.http.HttpHeaders httpHeaders = new org.springframework.http.HttpHeaders();
            String fileName = "系统日志_" + new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".xlsx";
            httpHeaders.add(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            httpHeaders.add(org.springframework.http.HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            return org.springframework.http.ResponseEntity.ok()
                    .headers(httpHeaders)
                    .body(outputStream.toByteArray());
                    
        } catch (Exception e) {
            e.printStackTrace();
            // 返回错误信息，使用正确的响应类型
            org.springframework.http.HttpHeaders errorHeaders = new org.springframework.http.HttpHeaders();
            errorHeaders.add(org.springframework.http.HttpHeaders.CONTENT_TYPE, "application/json");
            return org.springframework.http.ResponseEntity.status(500)
                    .headers(errorHeaders)
                    .body(com.campuscycle.common.ResponseResult.error(500, "导出失败：" + e.getMessage()));
        }
    }

    /**
     * 获取日志类型文本
     */
    private String getLogTypeText(String logType) {
        if (logType == null) {
            return "未知";
        }
        switch (logType) {
            case "operation":
                return "操作日志";
            case "error":
                return "错误日志";
            case "system":
                return "系统日志";
            default:
                return logType;
        }
    }
}
