package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 员工档案
 */
@Data
@TableName("sys_employee")
public class SysEmployee {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联用户ID
     */
    private Long userId;

    /**
     * 所属部门
     */
    private Long deptId;

    /**
     * 职位ID
     */
    private Long positionId;

    /**
     * 职级编码
     */
    private String gradeCode;

    /**
     * 直属上级员工ID
     */
    private Long directLeaderId;

    /**
     * 入职日期
     */
    private LocalDate entryDate;

    /**
     * 在职状态：1-在职，0-离职
     */
    private Integer employmentStatus;

    /**
     * 月薪
     */
    private BigDecimal monthlySalary;

    /**
     * 薪资币种
     */
    private String currency;

    /**
     * 备注
     */
    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

