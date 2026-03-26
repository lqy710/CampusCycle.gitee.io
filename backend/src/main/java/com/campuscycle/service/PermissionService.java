package com.campuscycle.service;

import com.campuscycle.entity.Permission;

import java.util.List;

/**
 * 权限服务接口
 */
public interface PermissionService {

    /**
     * 获取所有权限
     * @return 权限列表
     */
    List<Permission> getAllPermissions();

    /**
     * 根据ID获取权限
     * @param id 权限ID
     * @return 权限对象
     */
    Permission getPermissionById(Long id);

    /**
     * 根据编码获取权限
     * @param code 权限编码
     * @return 权限对象
     */
    Permission getPermissionByCode(String code);

    /**
     * 创建权限
     * @param permission 权限对象
     * @return 创建后的权限
     */
    Permission createPermission(Permission permission);

    /**
     * 更新权限
     * @param id 权限ID
     * @param permission 权限对象
     * @return 更新后的权限
     */
    Permission updatePermission(Long id, Permission permission);

    /**
     * 删除权限
     * @param id 权限ID
     */
    void deletePermission(Long id);

    /**
     * 根据父ID获取子权限
     * @param parentId 父权限ID
     * @return 子权限列表
     */
    List<Permission> getPermissionsByParentId(Long parentId);

    /**
     * 获取所有启用的菜单权限
     * @return 菜单权限列表
     */
    List<Permission> getAllEnabledMenus();

    /**
     * 构建权限树
     * @param permissions 权限列表
     * @return 权限树结构
     */
    List<Permission> buildPermissionTree(List<Permission> permissions);
}