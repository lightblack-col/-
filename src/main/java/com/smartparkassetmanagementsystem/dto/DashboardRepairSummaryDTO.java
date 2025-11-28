package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

/**
 * 仪表盘维修统计 DTO
 */
@Data
public class DashboardRepairSummaryDTO {

    /** 待审批数量 */
    private Long pendingApprove;

    /** 待派单数量 */
    private Long pendingAssign;

    /** 正在处理中数量 */
    private Long inProgress;

    /** 已完成数量 */
    private Long completed;
}

