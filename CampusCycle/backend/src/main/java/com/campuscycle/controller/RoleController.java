package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.Permission;
import com.campuscycle.entity.Role;
import com.campuscycle.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器
 */
@RestController
@RequestMapping("/api/admin/roles")
@PreAuthorize("hasRole('ADMIN')") // 只有管理员可以访问这些接口
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 获取所有角色
     */
    @GetMapping
    public ResponseEntity<ResponseResult<List<Role>>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return ResponseEntity.ok(ResponseResult.success(roles));
    }

    /**
     * 根据ID获取角色
     */
    @GetMapping("/{id}")
    public ResponseEntity<ResponseResult<Role>> getRoleById(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        return ResponseEntity.ok(ResponseResult.success(role));
    }

    /**
     * 创建角色
     */
    @PostMapping
    public ResponseEntity<ResponseResult<Role>> createRole(@RequestBody Role role) {
        Role createdRole = roleService.createRole(role);
        return ResponseEntity.ok(ResponseResult.success(createdRole));
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    public ResponseEntity<ResponseResult<Role>> updateRole(@PathVariable Long id, @RequestBody Role role) {
        Role updatedRole = roleService.updateRole(id, role);
        return ResponseEntity.ok(ResponseResult.success(updatedRole));
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseResult<String>> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return ResponseEntity.ok(ResponseResult.success("角色删除成功"));
    }

    /**
     * 为角色分配权限
     */
    @PostMapping("/{id}/permissions")
    public ResponseEntity<ResponseResult<String>> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        roleService.assignPermissions(id, permissionIds);
        return ResponseEntity.ok(ResponseResult.success("权限分配成功"));
    }

    /**
     * 获取角色的权限列表
     */
    @GetMapping("/{id}/permissions")
    public ResponseEntity<ResponseResult<List<Permission>>> getRolePermissions(@PathVariable Long id) {
        List<Permission> permissions = roleService.getRolePermissions(id);
        return ResponseEntity.ok(ResponseResult.success(permissions));
    }

    /**
     * 获取所有启用的角色
     */
    @GetMapping("/enabled")
    public ResponseEntity<ResponseResult<List<Role>>> getAllEnabledRoles() {
        List<Role> roles = roleService.getAllEnabledRoles();
        return ResponseEntity.ok(ResponseResult.success(roles));
    }
}