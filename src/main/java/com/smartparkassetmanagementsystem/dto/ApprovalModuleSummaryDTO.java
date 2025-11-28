package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

/**
 * 审批模块统计信息
 */
@Data
public class ApprovalModuleSummaryDTO {
    /**
     * 模块编码
     */
    private String moduleType;

    /**
     * 模块名称
     */
    private String moduleName;

    /**
     * 待办数量
     */
    private Long pendingCount;
}

