package com.campuscycle.repository;

import com.campuscycle.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 权限数据访问接口
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    /**
     * 根据权限编码查询权限
     * @param code 权限编码
     * @return 权限对象
     */
    Permission findByCode(String code);

    /**
     * 根据父权限ID查询子权限
     * @param parentId 父权限ID
     * @return 子权限列表
     */
    List<Permission> findByParentId(Long parentId);

    /**
     * 根据状态查询权限
     * @param status 状态（0:禁用, 1:启用）
     * @return 权限列表
     */
    List<Permission> findByStatus(Integer status);

    /**
     * 查询所有启用的菜单权限
     * @return 菜单权限列表
     */
    @Query("select p from Permission p where p.status = 1 and p.type = 1 order by p.sort asc")
    List<Permission> findAllEnabledMenus();
}