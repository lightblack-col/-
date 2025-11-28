package com.smartparkassetmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.SysRole;

import java.util.List;

/**
 * 角色管理服务接口
 */
public interface RoleService {
    /**
     * 分页查询角色列表
     */
    Page<SysRole> getRolePage(Integer pageNum, Integer pageSize, String roleName);

    /**
     * 获取所有角色列表
     */
    List<SysRole> getAllRoles();

    /**
     * 根据ID获取角色详情
     */
    SysRole getRoleById(Long id);

    /**
     * 新增角色
     */
    void addRole(SysRole role);

    /**
     * 更新角色
     */
    void updateRole(SysRole role);

    /**
     * 删除角色
     */
    void deleteRole(Long id);

    /**
     * 为角色分配权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);
}

