package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.dto.ChangePasswordRequest;
import com.smartparkassetmanagementsystem.dto.LoginRequest;
import com.smartparkassetmanagementsystem.dto.LoginResponse;
import com.smartparkassetmanagementsystem.dto.UpdateProfileRequest;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success(response);
    }

    /**
     * 用户退出登录
     */
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public Result<?> logout() {
        return Result.success("退出登录成功");
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    @PreAuthorize("isAuthenticated()")
    public Result<SysUser> getInfo() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "登录状态已过期，请重新登录");
        }
        SysUser user = authService.getCurrentUser(userId);
        return Result.success(user);
    }

    /**
     * 更新个人资料
     */
    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public Result<SysUser> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "登录状态已过期，请重新登录");
        }
        SysUser user = authService.updateProfile(userId, request);
        return Result.success(user);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    @PreAuthorize("isAuthenticated()")
    public Result<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "登录状态已过期，请重新登录");
        }
        authService.changePassword(userId, request);
        return Result.success("密码修改成功");
    }
}

