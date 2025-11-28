package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.entity.SysPermission;
import com.smartparkassetmanagementsystem.service.PermissionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 */
@RestController
@RequestMapping("/api/system/permission")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    /**
     * 获取权限树
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:permission:list')")
    public Result<List<SysPermission>> getPermissionTree() {
        return Result.success(permissionService.getPermissionTree());
    }

    /**
     * 获取权限列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:permission:list')")
    public Result<List<SysPermission>> getPermissionList() {
        return Result.success(permissionService.getPermissionList());
    }

    /**
     * 获取权限详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:list')")
    public Result<SysPermission> getPermissionById(@PathVariable Long id) {
        return Result.success(permissionService.getPermissionById(id));
    }

    /**
     * 新增权限
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:permission:add')")
    public Result<?> addPermission(@RequestBody SysPermission permission) {
        permissionService.addPermission(permission);
        return Result.success("新增权限成功");
    }

    /**
     * 更新权限
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:edit')")
    public Result<?> updatePermission(@PathVariable Long id, @RequestBody SysPermission permission) {
        permission.setId(id);
        permissionService.updatePermission(permission);
        return Result.success("更新权限成功");
    }

    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:delete')")
    public Result<?> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success("删除权限成功");
    }
}


