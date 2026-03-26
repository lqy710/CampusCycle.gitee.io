package com.campuscycle.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

/**
 * 系统日志实体类
 */
@Data
@Entity
@Table(name = "system_log")
public class SystemLog {

    /**
     * 日志ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 日志类型：operation(操作日志), error(错误日志), system(系统日志)
     */
    @Column(name = "log_type", nullable = false, length = 20)
    private String logType;

    /**
     * 日志内容
     */
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    /**
     * 操作用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 操作用户名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 操作IP
     */
    @Column(name = "ip", length = 50)
    private String ip;

    /**
     * 操作方法
     */
    @Column(name = "method", length = 100)
    private String method;

    /**
     * 操作参数
     */
    @Column(name = "params", columnDefinition = "TEXT")
    private String params;

    /**
     * 错误详情（仅错误日志使用）
     */
    @Column(name = "error_detail", columnDefinition = "TEXT")
    private String errorDetail;

    /**
     * 执行时长（毫秒）
     */
    @Column(name = "execution_time")
    private Long executionTime;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    /**
     * 设置创建时间
     */
    @PrePersist
    public void prePersist() {
        createdAt = new Date();
    }
}