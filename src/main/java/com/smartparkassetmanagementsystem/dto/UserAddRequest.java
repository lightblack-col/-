package com.smartparkassetmanagementsystem.dto;

import lombok.Data;
import java.util.List;

/**
 * 新增用户请求DTO
 */
@Data
public class UserAddRequest {
    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 密码
     */
    private String password;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 职级编码（A1-A7）
     */
    private String gradeCode;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 角色ID列表
     */
    private List<Long> roleIds;
}

