package com.smartparkassetmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.BizAssetScrap;

import java.time.LocalDate;

/**
 * 资产报废服务接口
 */
public interface AssetScrapService {
    /**
     * 分页查询报废单列表
     */
    Page<BizAssetScrap> getScrapPage(Integer pageNum, Integer pageSize, Integer status, Long deptId, String scrapNo, String assetName);

    /**
     * 根据ID获取报废单详情
     */
    BizAssetScrap getScrapById(Long id);

    /**
     * 提交报废申请
     */
    void submitScrapRequest(BizAssetScrap scrap);

    /**
     * 审批报废申请
     */
    void approveScrapRequest(Long id, Boolean approved, String remark);

    /**
     * 执行报废
     */
    void executeScrap(Long id);
}

