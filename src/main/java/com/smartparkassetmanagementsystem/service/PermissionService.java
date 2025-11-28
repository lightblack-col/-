package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.entity.SysPermission;

import java.util.List;

/**
 * 权限管理服务接口
 */
public interface PermissionService {

    /**
     * 获取权限树
     */
    List<SysPermission> getPermissionTree();

    /**
     * 获取全部权限列表
     */
    List<SysPermission> getPermissionList();

    /**
     * 根据ID获取权限详情
     */
    SysPermission getPermissionById(Long id);

    /**
     * 新增权限
     */
    void addPermission(SysPermission permission);

    /**
     * 更新权限
     */
    void updatePermission(SysPermission permission);

    /**
     * 删除权限（包含子权限）
     */
    void deletePermission(Long id);
}


