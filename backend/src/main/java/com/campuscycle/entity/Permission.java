package com.campuscycle.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 权限实体类
 */
@Data
@Entity
@Table(name = "permission")
public class Permission {

    /**
     * 权限ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 权限名称
     */
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /**
     * 权限编码
     */
    @Column(name = "code", nullable = false, length = 50, unique = true)
    private String code;

    /**
     * 权限描述
     */
    @Column(name = "description", length = 200)
    private String description;

    /**
     * 权限类型（1:菜单, 2:按钮）
     */
    @Column(name = "type", nullable = false)
    private Integer type;

    /**
     * 父权限ID
     */
    @Column(name = "parent_id")
    private Long parentId;

    /**
     * 菜单路径
     */
    @Column(name = "path", length = 100)
    private String path;

    /**
     * 组件路径
     */
    @Column(name = "component", length = 100)
    private String component;

    /**
     * 菜单图标
     */
    @Column(name = "icon", length = 50)
    private String icon;

    /**
     * 排序值
     */
    @Column(name = "sort")
    private Integer sort;

    /**
     * 状态（0:禁用, 1:启用）
     */
    @Column(name = "status")
    private Integer status;

    /**
     * 创建时间
     */
    @Column(name = "create_time", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createTime;

    /**
     * 更新时间
     */
    @Column(name = "update_time", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date updateTime;

    /**
     * 子权限列表（非数据库字段，用于构建权限树）
     */
    @Transient
    private List<Permission> permissions;

    /**
     * 获取子权限列表
     */
    public List<Permission> getPermissions() {
        if (permissions == null) {
            permissions = new ArrayList<>();
        }
        return permissions;
    }

    /**
     * 设置子权限列表
     */
    public void setPermissions(List<Permission> permissions) {
        this.permissions = permissions;
    }

    /**
     * 设置创建时间和更新时间
     */
    @PrePersist
    public void prePersist() {
        Date now = new Date();
        createTime = now;
        updateTime = now;
    }

    /**
     * 更新更新时间
     */
    @PreUpdate
    public void preUpdate() {
        updateTime = new Date();
    }
}