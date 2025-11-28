package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.AssetLedgerDTO;

import java.util.List;

/**
 * 资产台账服务
 */
public interface AssetLedgerService {

    /**
     * 获取所有资产的台账信息
     */
    List<AssetLedgerDTO> getAssetLedgers();

    /**
     * 获取指定资产的台账信息
     */
    AssetLedgerDTO getAssetLedger(Long assetId);
}

