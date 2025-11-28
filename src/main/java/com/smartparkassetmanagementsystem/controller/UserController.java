package com.smartparkassetmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.PageResult;
import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/system/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:user:list')")
    public Result<PageResult<SysUser>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Long deptId) {
        Page<SysUser> page = userService.getUserPage(pageNum, pageSize, username, realName, deptId);
        PageResult<SysUser> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:list')")
    public Result<SysUser> getUserById(@PathVariable Long id) {
        SysUser user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:user:add')")
    public Result<?> addUser(@RequestBody com.smartparkassetmanagementsystem.dto.UserAddRequest request) {
        userService.addUser(request);
        return Result.success("新增用户成功");
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<?> updateUser(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        userService.updateUser(user);
        return Result.success("更新用户成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:delete')")
    public Result<?> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除用户成功");
    }

    /**
     * 批量导入用户
     */
    @PostMapping("/import")
    @PreAuthorize("hasAuthority('system:user:import')")
    public Result<?> importUsers(@RequestParam("file") MultipartFile file) {
        userService.importUsers(file);
        return Result.success("导入用户成功");
    }

    /**
     * 导出用户数据
     */
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('system:user:export')")
    public void exportUsers(HttpServletResponse response) {
        userService.exportUsers(response);
    }

    /**
     * 为用户分配角色
     */
    @PostMapping("/{id}/assignRole")
    @PreAuthorize("hasAuthority('system:user:assignRole')")
    public Result<?> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        userService.assignRoles(id, roleIds);
        return Result.success("分配角色成功");
    }
}

