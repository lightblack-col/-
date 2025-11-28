package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.util.List;

/**
 * 审批中心概览
 */
@Data
public class ApprovalSummaryDTO {
    /**
     * 总待办数量
     */
    private Long totalPending;

    /**
     * 各模块待办统计
     */
    private List<ApprovalModuleSummaryDTO> moduleStats;

    /**
     * 待办任务列表
     */
    private List<ApprovalTaskDTO> tasks;
}

