package com.smartparkassetmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.PageResult;
import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.service.AssetService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 资产管理控制器
 */
@RestController
@RequestMapping("/api/asset")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    /**
     * 分页查询资产列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:list')")
    public Result<PageResult<SysAsset>> getAssetList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String assetName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId) {
        Page<SysAsset> page = assetService.getAssetPage(pageNum, pageSize, assetName, status, deptId);
        PageResult<SysAsset> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    /**
     * 获取资产详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:detail')")
    public Result<SysAsset> getAssetById(@PathVariable Long id) {
        SysAsset asset = assetService.getAssetById(id);
        return Result.success(asset);
    }

    /**
     * 新增资产
     */
    @PostMapping
    @PreAuthorize("hasAuthority('asset:add')")
    public Result<?> addAsset(@RequestBody SysAsset asset) {
        assetService.addAsset(asset);
        return Result.success("新增资产成功");
    }

    /**
     * 更新资产
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:edit')")
    public Result<?> updateAsset(@PathVariable Long id, @RequestBody SysAsset asset) {
        asset.setId(id);
        assetService.updateAsset(asset);
        return Result.success("更新资产成功");
    }

    /**
     * 删除资产
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('asset:delete')")
    public Result<?> deleteAsset(@PathVariable Long id) {
        assetService.deleteAsset(id);
        return Result.success("删除资产成功");
    }

    /**
     * 批量导入资产
     */
    @PostMapping("/import")
    @PreAuthorize("hasAuthority('asset:import')")
    public Result<?> importAssets(@RequestParam("file") MultipartFile file) {
        assetService.importAssets(file);
        return Result.success("导入资产成功");
    }

    /**
     * 导出资产数据
     */
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('asset:export')")
    public void exportAssets(
            HttpServletResponse response,
            @RequestParam(required = false) String assetName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId) {
        assetService.exportAssets(response, assetName, status, deptId);
    }
}

