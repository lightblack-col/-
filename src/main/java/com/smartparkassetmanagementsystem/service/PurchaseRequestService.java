package com.smartparkassetmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.BizPurchaseRequest;

/**
 * 资产申购服务接口
 */
public interface PurchaseRequestService {
    /**
     * 分页查询申购单列表
     */
    Page<BizPurchaseRequest> getPurchaseRequestPage(Integer pageNum, Integer pageSize, Integer status, Long deptId, String requestNo, String assetName);

    /**
     * 根据ID获取申购单详情
     */
    BizPurchaseRequest getPurchaseRequestById(Long id);

    /**
     * 提交申购单
     */
    void submitPurchaseRequest(BizPurchaseRequest request);

    /**
     * 审批申购单
     */
    void approvePurchaseRequest(Long id, Boolean approved, String remark);

    /**
     * 采购入库
     */
    void purchaseAndStock(Long id);
}

