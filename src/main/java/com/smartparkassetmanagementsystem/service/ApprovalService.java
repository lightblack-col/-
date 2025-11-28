package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.ApprovalActionRequest;
import com.smartparkassetmanagementsystem.dto.ApprovalSummaryDTO;

/**
 * 审批中心服务接口
 */
public interface ApprovalService {
    /**
     * 获取待审批任务汇总
     */
    ApprovalSummaryDTO getPendingSummary();

    /**
     * 执行审批操作
     */
    void handleApproval(ApprovalActionRequest request);
}

