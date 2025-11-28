package com.smartparkassetmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.PageResult;
import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.dto.ApproveDTO;
import com.smartparkassetmanagementsystem.dto.AssignDTO;
import com.smartparkassetmanagementsystem.dto.CompleteRepairDTO;
import com.smartparkassetmanagementsystem.entity.BizAssetRepair;
import com.smartparkassetmanagementsystem.service.AssetRepairService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资产维修控制器
 */
@RestController
@RequestMapping("/api/asset/repair")
public class AssetRepairController {

    private final AssetRepairService repairService;

    public AssetRepairController(AssetRepairService repairService) {
        this.repairService = repairService;
    }

    /**
     * 分页查询维修单列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:repair:list')")
    public Result<PageResult<BizAssetRepair>> getRepairList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String repairNo,
            @RequestParam(required = false) String assetName) {
        Page<BizAssetRepair> page = repairService.getRepairPage(pageNum, pageSize, status, deptId, repairNo, assetName);
        PageResult<BizAssetRepair> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    /**
     * 获取维修单详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:repair:detail')")
    public Result<BizAssetRepair> getRepairById(@PathVariable Long id) {
        BizAssetRepair repair = repairService.getRepairById(id);
        return Result.success(repair);
    }

    /**
     * 提交维修申请
     */
    @PostMapping
    @PreAuthorize("hasAuthority('asset:repair:add')")
    public Result<?> submitRepairRequest(@RequestBody BizAssetRepair repair) {
        repairService.submitRepairRequest(repair);
        return Result.success("提交维修申请成功");
    }

    /**
     * 审批维修申请
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('asset:repair:approve')")
    public Result<?> approveRepairRequest(@PathVariable Long id, @RequestBody ApproveDTO approveDTO) {
        repairService.approveRepairRequest(id, approveDTO.getApproved(), approveDTO.getRemark());
        return Result.success(approveDTO.getApproved() ? "审批通过" : "审批拒绝");
    }

    /**
     * 派单给维修人员
     */
    @PutMapping("/{id}/assign")
    @PreAuthorize("hasAuthority('asset:repair:assign')")
    public Result<?> assignRepair(@PathVariable Long id, @RequestBody AssignDTO assignDTO) {
        repairService.assignRepair(id, assignDTO.getAssigneeId());
        return Result.success("派单成功");
    }

    /**
     * 完成维修
     */
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('asset:repair:complete')")
    public Result<?> completeRepair(@PathVariable Long id, @RequestBody CompleteRepairDTO completeDTO) {
        repairService.completeRepair(id, completeDTO.getRepairResult(), completeDTO.getRepairCost());
        return Result.success("完成维修");
    }

    /**
     * 确认维修结果
     */
    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('asset:repair:confirm')")
    public Result<?> confirmRepair(@PathVariable Long id) {
        repairService.confirmRepair(id);
        return Result.success("确认维修结果成功");
    }

    /**
     * 维修人员接单
     */
    @PutMapping("/{id}/accept")
    @PreAuthorize("hasAuthority('asset:repair:accept')")
    public Result<?> acceptRepair(@PathVariable Long id) {
        repairService.acceptRepair(id);
        return Result.success("接单成功");
    }

    /**
     * 查询我的维修任务列表（维修人员）
     */
    @GetMapping("/my/list")
    @PreAuthorize("hasAuthority('asset:repair:my')")
    public Result<PageResult<BizAssetRepair>> getMyRepairList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Page<BizAssetRepair> page = repairService.getMyRepairPage(pageNum, pageSize, status);
        PageResult<BizAssetRepair> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    /**
     * 查询待接单列表（已派单但未接单的，分配给当前用户的）
     */
    @GetMapping("/pending/list")
    @PreAuthorize("hasAuthority('asset:repair:accept')")
    public Result<PageResult<BizAssetRepair>> getPendingRepairList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<BizAssetRepair> page = repairService.getPendingRepairPage(pageNum, pageSize);
        PageResult<BizAssetRepair> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }
}

