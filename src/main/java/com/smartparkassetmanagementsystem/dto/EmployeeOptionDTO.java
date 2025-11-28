package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

/**
 * 部门负责人选择用的员工选项
 */
@Data
public class EmployeeOptionDTO {
    private Long employeeId;
    private Long userId;
    private String username;
    private String realName;
    private Long deptId;
    private String deptName;
    private Long positionId;
    private String positionName;
    private String gradeCode;
    private String phone;
    private String email;
}

