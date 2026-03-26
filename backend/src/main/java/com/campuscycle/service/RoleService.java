package com.campuscycle.service;

import com.campuscycle.entity.Role;
import com.campuscycle.entity.Permission;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {

    /**
     * 获取所有角色
     * @return 角色列表
     */
    List<Role> getAllRoles();

    /**
     * 根据ID获取角色
     * @param id 角色ID
     * @return 角色对象
     */
    Role getRoleById(Long id);

    /**
     * 根据编码获取角色
     * @param code 角色编码
     * @return 角色对象
     */
    Role getRoleByCode(String code);

    /**
     * 创建角色
     * @param role 角色对象
     * @return 创建后的角色
     */
    Role createRole(Role role);

    /**
     * 更新角色
     * @param id 角色ID
     * @param role 角色对象
     * @return 更新后的角色
     */
    Role updateRole(Long id, Role role);

    /**
     * 删除角色
     * @param id 角色ID
     */
    void deleteRole(Long id);

    /**
     * 分配权限给角色
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 获取角色的权限列表
     * @param roleId 角色ID
     * @return 权限列表
     */
    List<Permission> getRolePermissions(Long roleId);

    /**
     * 获取所有启用的角色
     * @return 角色列表
     */
    List<Role> getAllEnabledRoles();
}