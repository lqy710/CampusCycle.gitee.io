package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.Permission;
import com.campuscycle.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限控制器
 */
@RestController
@RequestMapping("/api/admin/permissions")
@PreAuthorize("hasRole('ADMIN')") // 只有管理员可以访问这些接口
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    /**
     * 获取所有权限
     */
    @GetMapping
    public ResponseEntity<ResponseResult<List<Permission>>> getAllPermissions() {
        List<Permission> permissions = permissionService.getAllPermissions();
        return ResponseEntity.ok(ResponseResult.success(permissions));
    }

    /**
     * 根据ID获取权限
     */
    @GetMapping("/{id}")
    public ResponseEntity<ResponseResult<Permission>> getPermissionById(@PathVariable Long id) {
        Permission permission = permissionService.getPermissionById(id);
        return ResponseEntity.ok(ResponseResult.success(permission));
    }

    /**
     * 创建权限
     */
    @PostMapping
    public ResponseEntity<ResponseResult<Permission>> createPermission(@RequestBody Permission permission) {
        Permission createdPermission = permissionService.createPermission(permission);
        return ResponseEntity.ok(ResponseResult.success(createdPermission));
    }

    /**
     * 更新权限
     */
    @PutMapping("/{id}")
    public ResponseEntity<ResponseResult<Permission>> updatePermission(@PathVariable Long id, @RequestBody Permission permission) {
        Permission updatedPermission = permissionService.updatePermission(id, permission);
        return ResponseEntity.ok(ResponseResult.success(updatedPermission));
    }

    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseResult<String>> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return ResponseEntity.ok(ResponseResult.success("权限删除成功"));
    }

    /**
     * 根据父ID获取子权限
     */
    @GetMapping("/parent/{parentId}")
    public ResponseEntity<ResponseResult<List<Permission>>> getPermissionsByParentId(@PathVariable Long parentId) {
        List<Permission> permissions = permissionService.getPermissionsByParentId(parentId);
        return ResponseEntity.ok(ResponseResult.success(permissions));
    }

    /**
     * 获取权限树
     */
    @GetMapping("/tree")
    public ResponseEntity<ResponseResult<List<Permission>>> getPermissionTree() {
        List<Permission> permissions = permissionService.getAllPermissions();
        List<Permission> tree = permissionService.buildPermissionTree(permissions);
        return ResponseEntity.ok(ResponseResult.success(tree));
    }

    /**
     * 获取所有启用的菜单
     */
    @GetMapping("/menus")
    public ResponseEntity<ResponseResult<List<Permission>>> getEnabledMenus() {
        List<Permission> menus = permissionService.getAllEnabledMenus();
        return ResponseEntity.ok(ResponseResult.success(menus));
    }
}