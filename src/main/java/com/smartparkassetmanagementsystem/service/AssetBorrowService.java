package com.smartparkassetmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.BizAssetBorrow;

/**
 * 资产领用服务接口
 */
public interface AssetBorrowService {
    /**
     * 分页查询领用单列表
     */
    Page<BizAssetBorrow> getBorrowPage(Integer pageNum, Integer pageSize, Integer status, Long deptId, String borrowNo, String assetName);

    /**
     * 根据ID获取领用单详情
     */
    BizAssetBorrow getBorrowById(Long id);

    /**
     * 提交领用申请
     */
    void submitBorrowRequest(BizAssetBorrow borrow);

    /**
     * 审批领用申请
     */
    void approveBorrowRequest(Long id, Boolean approved, String remark);

    /**
     * 归还资产
     */
    void returnAsset(Long id, String remark);
}

