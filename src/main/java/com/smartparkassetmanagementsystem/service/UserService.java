package com.smartparkassetmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.SysUser;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 用户管理服务接口
 */
public interface UserService {
    /**
     * 分页查询用户列表
     */
    Page<SysUser> getUserPage(Integer pageNum, Integer pageSize, String username, String realName, Long deptId);

    /**
     * 根据ID获取用户详情
     */
    SysUser getUserById(Long id);

    /**
     * 新增用户
     */
    void addUser(SysUser user);

    /**
     * 新增用户（带职级和角色）
     */
    void addUser(com.smartparkassetmanagementsystem.dto.UserAddRequest request);

    /**
     * 更新用户
     */
    void updateUser(SysUser user);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 批量导入用户
     */
    void importUsers(MultipartFile file);

    /**
     * 导出用户数据
     */
    void exportUsers(HttpServletResponse response);

    /**
     * 为用户分配角色
     */
    void assignRoles(Long userId, List<Long> roleIds);
}

