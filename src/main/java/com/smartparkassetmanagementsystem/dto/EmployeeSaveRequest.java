package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 员工档案保存请求
 */
@Data
public class EmployeeSaveRequest {
    private Long id;
    private Long userId;
    private Long deptId;
    private Long positionId;
    private String gradeCode;
    private Long directLeaderId;
    private LocalDate entryDate;
    private Integer employmentStatus;
    private BigDecimal monthlySalary;
    private String currency;
    private String remark;
}

