package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.ApprovalActionRequest;
import com.smartparkassetmanagementsystem.dto.ApprovalSummaryDTO;
import com.smartparkassetmanagementsystem.service.ApprovalService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 审批中心控制器
 */
@RestController
@RequestMapping("/api/approval")
@Validated
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    /**
     * 获取待审批任务列表
     */
    @GetMapping("/tasks")
    @PreAuthorize("hasAuthority('workflow:approval:view')")
    public Result<ApprovalSummaryDTO> getPendingTasks() {
        return Result.success(approvalService.getPendingSummary());
    }

    /**
     * 执行审批操作
     */
    @PostMapping("/handle")
    @PreAuthorize("hasAuthority('workflow:approval:handle')")
    public Result<Void> handleApproval(@Valid @RequestBody ApprovalActionRequest request) {
        approvalService.handleApproval(request);
        return Result.success();
    }
}

