package com.smartparkassetmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.BizAssetRepair;

import java.math.BigDecimal;

/**
 * 资产维修服务接口
 */
public interface AssetRepairService {
    /**
     * 分页查询维修单列表
     */
    Page<BizAssetRepair> getRepairPage(Integer pageNum, Integer pageSize, Integer status, Long deptId, String repairNo, String assetName);

    /**
     * 根据ID获取维修单详情
     */
    BizAssetRepair getRepairById(Long id);

    /**
     * 提交维修申请
     */
    void submitRepairRequest(BizAssetRepair repair);

    /**
     * 审批维修申请
     */
    void approveRepairRequest(Long id, Boolean approved, String remark);

    /**
     * 派单给维修人员
     */
    void assignRepair(Long id, Long assigneeId);

    /**
     * 完成维修
     */
    void completeRepair(Long id, String repairResult, BigDecimal repairCost);

    /**
     * 确认维修结果
     */
    void confirmRepair(Long id);

    /**
     * 维修人员接单
     */
    void acceptRepair(Long id);

    /**
     * 查询我的维修任务列表（维修人员）
     */
    Page<BizAssetRepair> getMyRepairPage(Integer pageNum, Integer pageSize, Integer status);

    /**
     * 查询待接单列表（已派单但未接单的，分配给当前用户的）
     */
    Page<BizAssetRepair> getPendingRepairPage(Integer pageNum, Integer pageSize);
}

