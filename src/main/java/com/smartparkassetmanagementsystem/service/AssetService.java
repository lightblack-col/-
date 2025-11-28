package com.smartparkassetmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * 资产管理服务接口
 */
public interface AssetService {
    /**
     * 分页查询资产列表
     */
    Page<SysAsset> getAssetPage(Integer pageNum, Integer pageSize, String assetName, Integer status, Long deptId);

    /**
     * 根据ID获取资产详情
     */
    SysAsset getAssetById(Long id);

    /**
     * 新增资产
     */
    void addAsset(SysAsset asset);

    /**
     * 更新资产
     */
    void updateAsset(SysAsset asset);

    /**
     * 删除资产
     */
    void deleteAsset(Long id);

    /**
     * 批量导入资产
     */
    void importAssets(MultipartFile file);

    /**
     * 导出资产数据
     * @param response HTTP响应
     * @param assetName 资产名称（可选）
     * @param status 资产状态（可选）
     * @param deptId 部门ID（可选）
     */
    void exportAssets(HttpServletResponse response, String assetName, Integer status, Long deptId);
}

