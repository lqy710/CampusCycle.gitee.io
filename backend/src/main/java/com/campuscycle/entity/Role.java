package com.campuscycle.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * 角色实体类
 */
@Data
@Entity
@Table(name = "role")
public class Role {

    /**
     * 角色ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 角色名称
     */
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /**
     * 角色编码
     */
    @Column(name = "code", nullable = false, length = 50, unique = true)
    private String code;

    /**
     * 角色描述
     */
    @Column(name = "description", length = 200)
    private String description;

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
     * 角色拥有的权限列表
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "role_permission",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private List<Permission> permissions;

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