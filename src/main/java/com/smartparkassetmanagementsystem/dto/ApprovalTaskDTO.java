package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批任务信息
 */
@Data
public class ApprovalTaskDTO {
    /**
     * 模块编码，如 purchase、borrow 等
     */
    private String moduleType;

    /**
     * 模块名称
     */
    private String moduleName;

    /**
     * 业务单号
     */
    private String businessNo;

    /**
     * 业务ID
     */
    private Long businessId;

    /**
     * 任务标题
     */
    private String title;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 申请部门名称
     */
    private String deptName;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 当前状态值
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusLabel;

    /**
     * 跳转路由
     */
    private String routePath;
}

