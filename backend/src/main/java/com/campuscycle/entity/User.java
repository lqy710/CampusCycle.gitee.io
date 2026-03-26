package com.campuscycle.entity;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;


/**
 * 用户实体类
 */
@Data
@Entity
@Table(name = "user")
public class User implements UserDetails {
    
    /**
     * 用户ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 学号/用户名
     */
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;
    
    /**
     * 密码
     */
    @Column(name = "password", nullable = false, length = 100)
    private String password;
    
    /**
     * 邮箱
     */
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;
    
    /**
     * 手机号
     */
    @Column(name = "phone", length = 20)
    private String phone;
    
    /**
     * 头像
     */
    @Column(name = "avatar", length = 200)
    private String avatar;
    
    /**
     * 角色：兼容旧数据，后续将移除
     */
    @Column(name = "role", length = 20)
    private String role;
    
    /**
     * 状态：0-禁用 1-启用
     */
    @Column(name = "status", nullable = false)
    private Integer status;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;
    
    /**
     * 最后登录时间
     */
    @Column(name = "last_login", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastLogin;
    
    /**
     * 在线状态：0-离线 1-在线
     */
    @Column(name = "online_status")
    private Integer onlineStatus = 0;
    
    /**
     * 用户拥有的角色列表
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<Role> roles;
    
    /**
     * 重写UserDetails接口方法，返回用户权限
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        
        // 从角色中获取权限
        if (roles != null && !roles.isEmpty()) {
            for (Role role : roles) {
                // 添加角色权限
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getCode()));
                
                // 添加角色拥有的具体权限
                if (role.getPermissions() != null && !role.getPermissions().isEmpty()) {
                    for (Permission permission : role.getPermissions()) {
                        authorities.add(new SimpleGrantedAuthority(permission.getCode()));
                    }
                }
            }
        } else if (role != null) {
            // 兼容旧数据，将角色名转换为大写，确保与@PreAuthorize("hasRole('ADMIN')")匹配
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
        }
        
        return authorities;
    }
    
    /**
     * 重写UserDetails接口方法，返回账户是否未过期
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    /**
     * 重写UserDetails接口方法，返回账户是否未锁定
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    /**
     * 重写UserDetails接口方法，返回凭证是否未过期
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    /**
     * 重写UserDetails接口方法，返回账户是否启用
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
    
    /**
     * 设置创建时间和更新时间
     */
    @PrePersist
    public void prePersist() {
        Date now = new Date();
        createdAt = now;
        updatedAt = now;
    }
    
    /**
     * 更新更新时间
     */
    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }
}