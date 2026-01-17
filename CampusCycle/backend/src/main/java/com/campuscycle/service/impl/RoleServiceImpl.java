package com.campuscycle.service.impl;

import com.campuscycle.entity.Role;
import com.campuscycle.entity.Permission;
import com.campuscycle.repository.RoleRepository;
import com.campuscycle.repository.PermissionRepository;
import com.campuscycle.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 角色服务实现类
 */
@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public Role getRoleById(Long id) {
        Optional<Role> optional = roleRepository.findById(id);
        return optional.orElse(null);
    }

    @Override
    public Role getRoleByCode(String code) {
        return roleRepository.findByCode(code);
    }

    @Override
    public Role createRole(Role role) {
        return roleRepository.save(role);
    }

    @Override
    public Role updateRole(Long id, Role role) {
        Optional<Role> optional = roleRepository.findById(id);
        if (optional.isPresent()) {
            Role existingRole = optional.get();
            existingRole.setName(role.getName());
            existingRole.setCode(role.getCode());
            existingRole.setDescription(role.getDescription());
            existingRole.setStatus(role.getStatus());
            return roleRepository.save(existingRole);
        }
        return null;
    }

    @Override
    public void deleteRole(Long id) {
        roleRepository.deleteById(id);
    }

    @Override
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        Optional<Role> optional = roleRepository.findById(roleId);
        if (optional.isPresent()) {
            Role role = optional.get();
            // 获取所有要分配的权限
            List<Permission> permissions = permissionRepository.findAllById(permissionIds);
            // 更新角色的权限列表
            role.setPermissions(permissions);
            roleRepository.save(role);
        }
    }

    @Override
    public List<Permission> getRolePermissions(Long roleId) {
        Optional<Role> optional = roleRepository.findById(roleId);
        if (optional.isPresent()) {
            Role role = optional.get();
            return role.getPermissions() != null ? role.getPermissions() : new ArrayList<>();
        }
        return new ArrayList<>();
    }

    @Override
    public List<Role> getAllEnabledRoles() {
        return roleRepository.findAllEnabledRoles();
    }
}