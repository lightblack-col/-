package com.smartparkassetmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.PageResult;
import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.ApproveDTO;
import com.smartparkassetmanagementsystem.entity.BizPurchaseRequest;
import com.smartparkassetmanagementsystem.service.PurchaseRequestService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资产申购控制器
 */
@RestController
@RequestMapping("/api/asset/purchase")
public class PurchaseRequestController {

    private final PurchaseRequestService purchaseRequestService;

    public PurchaseRequestController(PurchaseRequestService purchaseRequestService) {
        this.purchaseRequestService = purchaseRequestService;
    }

    /**
     * 分页查询申购单列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:purchase:list')")
    public Result<PageResult<BizPurchaseRequest>> getPurchaseRequestList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String requestNo,
            @RequestParam(required = false) String assetName) {
        Page<BizPurchaseRequest> page = purchaseRequestService.getPurchaseRequestPage(pageNum, pageSize, status, deptId, requestNo, assetName);
        PageResult<BizPurchaseRequest> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    /**
     * 获取申购单详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:purchase:detail')")
    public Result<BizPurchaseRequest> getPurchaseRequestById(@PathVariable Long id) {
        BizPurchaseRequest request = purchaseRequestService.getPurchaseRequestById(id);
        return Result.success(request);
    }

    /**
     * 提交申购单
     */
    @PostMapping("/request")
    @PreAuthorize("hasAuthority('asset:purchase:add')")
    public Result<?> submitPurchaseRequest(@RequestBody BizPurchaseRequest request) {
        purchaseRequestService.submitPurchaseRequest(request);
        return Result.success("提交申购单成功");
    }

    /**
     * 审批申购单
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('asset:purchase:approve')")
    public Result<?> approvePurchaseRequest(@PathVariable Long id, @RequestBody ApproveDTO approveDTO) {
        purchaseRequestService.approvePurchaseRequest(id, approveDTO.getApproved(), approveDTO.getRemark());
        return Result.success(approveDTO.getApproved() ? "审批通过" : "审批拒绝");
    }

    /**
     * 采购入库
     */
    @PutMapping("/{id}/purchase")
    @PreAuthorize("hasAuthority('asset:purchase:purchase')")
    public Result<?> purchaseAndStock(@PathVariable Long id) {
        purchaseRequestService.purchaseAndStock(id);
        return Result.success("采购入库成功");
    }
}

