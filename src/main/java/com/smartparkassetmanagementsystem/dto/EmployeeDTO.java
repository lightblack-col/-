package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 员工档案展示
 */
@Data
public class EmployeeDTO {
    private Long employeeId;
    private Long userId;
    private String username;
    private String realName;
    private Long deptId;
    private String deptName;
    private Long positionId;
    private String positionName;
    private String gradeCode;
    private Long directLeaderId;
    private String directLeaderName;
    private LocalDate entryDate;
    private Integer employmentStatus;
    private BigDecimal monthlySalary;
    private String currency;
    private String remark;
    private boolean salaryVisible;
}

