package com.smartparkassetmanagementsystem.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 用户导入DTO
 */
@Data
public class UserImportDTO {
    @ExcelProperty("用户名")
    private String username;

    @ExcelProperty("真实姓名")
    private String realName;

    @ExcelProperty("密码")
    private String password;

    @ExcelProperty("部门名称")
    private String deptName;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("状态")
    private String status;
}

