package com.campuscycle.service.impl;

import com.campuscycle.entity.Permission;
import com.campuscycle.repository.PermissionRepository;
import com.campuscycle.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 权限服务实现类
 */
@Service
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Override
    public Permission getPermissionById(Long id) {
        Optional<Permission> optional = permissionRepository.findById(id);
        return optional.orElse(null);
    }

    @Override
    public Permission getPermissionByCode(String code) {
        return permissionRepository.findByCode(code);
    }

    @Override
    public Permission createPermission(Permission permission) {
        return permissionRepository.save(permission);
    }

    @Override
    public Permission updatePermission(Long id, Permission permission) {
        Optional<Permission> optional = permissionRepository.findById(id);
        if (optional.isPresent()) {
            Permission existingPermission = optional.get();
            existingPermission.setName(permission.getName());
            existingPermission.setCode(permission.getCode());
            existingPermission.setDescription(permission.getDescription());
            existingPermission.setType(permission.getType());
            existingPermission.setParentId(permission.getParentId());
            existingPermission.setPath(permission.getPath());
            existingPermission.setComponent(permission.getComponent());
            existingPermission.setIcon(permission.getIcon());
            existingPermission.setSort(permission.getSort());
            existingPermission.setStatus(permission.getStatus());
            return permissionRepository.save(existingPermission);
        }
        return null;
    }

    @Override
    public void deletePermission(Long id) {
        // 检查是否有子权限
        List<Permission> children = permissionRepository.findByParentId(id);
        if (!children.isEmpty()) {
            throw new RuntimeException("该权限下存在子权限，无法删除");
        }
        permissionRepository.deleteById(id);
    }

    @Override
    public List<Permission> getPermissionsByParentId(Long parentId) {
        return permissionRepository.findByParentId(parentId);
    }

    @Override
    public List<Permission> getAllEnabledMenus() {
        return permissionRepository.findAllEnabledMenus();
    }

    @Override
    public List<Permission> buildPermissionTree(List<Permission> permissions) {
        List<Permission> tree = new ArrayList<>();
        // 先构建权限映射
        for (Permission permission : permissions) {
            if (permission.getParentId() == 0) {
                // 根节点
                tree.add(permission);
            } else {
                // 子节点，找到父节点并添加
                for (Permission parent : permissions) {
                    if (parent.getId().equals(permission.getParentId())) {
                        List<Permission> children = parent.getPermissions();
                        if (children == null) {
                            children = new ArrayList<>();
                            parent.setPermissions(children);
                        }
                        children.add(permission);
                        break;
                    }
                }
            }
        }
        return tree;
    }
}