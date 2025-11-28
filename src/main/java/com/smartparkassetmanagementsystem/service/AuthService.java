package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.ChangePasswordRequest;
import com.smartparkassetmanagementsystem.dto.LoginRequest;
import com.smartparkassetmanagementsystem.dto.LoginResponse;
import com.smartparkassetmanagementsystem.dto.UpdateProfileRequest;
import com.smartparkassetmanagementsystem.entity.SysUser;

/**
 * 认证服务接口
 */
public interface AuthService {
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 获取当前登录用户信息
     */
    SysUser getCurrentUser(Long userId);

    /**
     * 更新个人资料
     */
    SysUser updateProfile(Long userId, UpdateProfileRequest request);

    /**
     * 修改密码
     */
    void changePassword(Long userId, ChangePasswordRequest request);
}

