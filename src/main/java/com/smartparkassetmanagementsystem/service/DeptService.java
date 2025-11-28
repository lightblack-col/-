package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.entity.SysDept;

import java.util.List;

/**
 * 部门管理服务接口
 */
public interface DeptService {

    /**
     * 获取部门树
     */
    List<SysDept> getDeptTree();

    /**
     * 获取部门列表
     */
    List<SysDept> getDeptList();

    /**
     * 获取部门详情
     */
    SysDept getDeptById(Long id);

    /**
     * 新增部门
     */
    void addDept(SysDept dept);

    /**
     * 更新部门
     */
    void updateDept(SysDept dept);

    /**
     * 删除部门（包含子部门）
     */
    void deleteDept(Long id);
}


