package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.AssetLedgerDTO;
import com.smartparkassetmanagementsystem.service.AssetLedgerService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 资产台账控制器
 */
@RestController
@RequestMapping("/api/asset/ledger")
public class AssetLedgerController {

    private final AssetLedgerService assetLedgerService;

    public AssetLedgerController(AssetLedgerService assetLedgerService) {
        this.assetLedgerService = assetLedgerService;
    }

    /**
     * 获取资产台账列表
     */
    @GetMapping
    @PreAuthorize("hasAuthority('asset:ledger:view')")
    public Result<List<AssetLedgerDTO>> getAssetLedgers() {
        return Result.success(assetLedgerService.getAssetLedgers());
    }

    /**
     * 获取指定资产台账详情
     */
    @GetMapping("/{assetId}")
    @PreAuthorize("hasAuthority('asset:ledger:view')")
    public Result<AssetLedgerDTO> getAssetLedger(@PathVariable Long assetId) {
        return Result.success(assetLedgerService.getAssetLedger(assetId));
    }
}

