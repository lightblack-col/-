package com.smartparkassetmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.PageResult;
import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.ApproveDTO;
import com.smartparkassetmanagementsystem.dto.ReturnDTO;
import com.smartparkassetmanagementsystem.entity.BizAssetBorrow;
import com.smartparkassetmanagementsystem.service.AssetBorrowService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资产领用控制器
 */
@RestController
@RequestMapping("/api/asset/borrow")
public class AssetBorrowController {

    private final AssetBorrowService borrowService;

    public AssetBorrowController(AssetBorrowService borrowService) {
        this.borrowService = borrowService;
    }

    /**
     * 分页查询领用单列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:borrow:list')")
    public Result<PageResult<BizAssetBorrow>> getBorrowList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String borrowNo,
            @RequestParam(required = false) String assetName) {
        Page<BizAssetBorrow> page = borrowService.getBorrowPage(pageNum, pageSize, status, deptId, borrowNo, assetName);
        PageResult<BizAssetBorrow> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    /**
     * 获取领用单详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:borrow:detail')")
    public Result<BizAssetBorrow> getBorrowById(@PathVariable Long id) {
        BizAssetBorrow borrow = borrowService.getBorrowById(id);
        return Result.success(borrow);
    }

    /**
     * 提交领用申请
     */
    @PostMapping
    @PreAuthorize("hasAuthority('asset:borrow:add')")
    public Result<?> submitBorrowRequest(@RequestBody BizAssetBorrow borrow) {
        borrowService.submitBorrowRequest(borrow);
        return Result.success("提交领用申请成功");
    }

    /**
     * 审批领用申请
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('asset:borrow:approve')")
    public Result<?> approveBorrowRequest(@PathVariable Long id, @RequestBody ApproveDTO approveDTO) {
        borrowService.approveBorrowRequest(id, approveDTO.getApproved(), approveDTO.getRemark());
        return Result.success(approveDTO.getApproved() ? "审批通过" : "审批拒绝");
    }

    /**
     * 归还资产
     */
    @PutMapping("/{id}/return")
    @PreAuthorize("hasAuthority('asset:borrow:return')")
    public Result<?> returnAsset(@PathVariable Long id, @RequestBody ReturnDTO returnDTO) {
        borrowService.returnAsset(id, returnDTO.getRemark());
        return Result.success("归还资产成功");
    }
}

