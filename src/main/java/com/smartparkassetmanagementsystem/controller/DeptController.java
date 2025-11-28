package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.entity.SysDept;
import com.smartparkassetmanagementsystem.service.DeptService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理控制器
 */
@RestController
@RequestMapping("/api/system/dept")
public class DeptController {

    private final DeptService deptService;

    public DeptController(DeptService deptService) {
        this.deptService = deptService;
    }

    /**
     * 获取部门树
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:dept:list')")
    public Result<List<SysDept>> getDeptTree() {
        return Result.success(deptService.getDeptTree());
    }

    /**
     * 获取部门列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:dept:list')")
    public Result<List<SysDept>> getDeptList() {
        return Result.success(deptService.getDeptList());
    }

    /**
     * 获取部门详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:list')")
    public Result<SysDept> getDeptById(@PathVariable Long id) {
        return Result.success(deptService.getDeptById(id));
    }

    /**
     * 新增部门
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:dept:add')")
    public Result<?> addDept(@RequestBody SysDept dept) {
        deptService.addDept(dept);
        return Result.success("新增部门成功");
    }

    /**
     * 更新部门
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:edit')")
    public Result<?> updateDept(@PathVariable Long id, @RequestBody SysDept dept) {
        dept.setId(id);
        deptService.updateDept(dept);
        return Result.success("更新部门成功");
    }

    /**
     * 删除部门
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:delete')")
    public Result<?> deleteDept(@PathVariable Long id) {
        deptService.deleteDept(id);
        return Result.success("删除部门成功");
    }
}


