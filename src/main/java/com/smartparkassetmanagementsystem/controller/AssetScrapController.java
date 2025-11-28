package com.smartparkassetmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.PageResult;
import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.ApproveDTO;
import com.smartparkassetmanagementsystem.entity.BizAssetScrap;
import com.smartparkassetmanagementsystem.service.AssetScrapService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资产报废控制器
 */
@RestController
@RequestMapping("/api/asset/scrap")
public class AssetScrapController {

    private final AssetScrapService scrapService;

    public AssetScrapController(AssetScrapService scrapService) {
        this.scrapService = scrapService;
    }

    /**
     * 分页查询报废单列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:scrap:list')")
    public Result<PageResult<BizAssetScrap>> getScrapList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String scrapNo,
            @RequestParam(required = false) String assetName) {
        Page<BizAssetScrap> page = scrapService.getScrapPage(pageNum, pageSize, status, deptId, scrapNo, assetName);
        PageResult<BizAssetScrap> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    /**
     * 获取报废单详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:scrap:detail')")
    public Result<BizAssetScrap> getScrapById(@PathVariable Long id) {
        BizAssetScrap scrap = scrapService.getScrapById(id);
        return Result.success(scrap);
    }

    /**
     * 提交报废申请
     */
    @PostMapping
    @PreAuthorize("hasAuthority('asset:scrap:add')")
    public Result<?> submitScrapRequest(@RequestBody BizAssetScrap scrap) {
        scrapService.submitScrapRequest(scrap);
        return Result.success("提交报废申请成功");
    }

    /**
     * 审批报废申请
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('asset:scrap:approve')")
    public Result<?> approveScrapRequest(@PathVariable Long id, @RequestBody ApproveDTO approveDTO) {
        scrapService.approveScrapRequest(id, approveDTO.getApproved(), approveDTO.getRemark());
        return Result.success(approveDTO.getApproved() ? "审批通过" : "审批拒绝");
    }

    /**
     * 执行报废
     */
    @PutMapping("/{id}/execute")
    @PreAuthorize("hasAuthority('asset:scrap:execute')")
    public Result<?> executeScrap(@PathVariable Long id) {
        scrapService.executeScrap(id);
        return Result.success("执行报废成功");
    }
}

