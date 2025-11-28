package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.BizPurchaseRequest;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.mapper.BizPurchaseRequestMapper;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.service.PurchaseRequestService;
import com.smartparkassetmanagementsystem.util.CodeGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 资产申购服务实现
 */
@Service
public class PurchaseRequestServiceImpl implements PurchaseRequestService {

    private final BizPurchaseRequestMapper purchaseRequestMapper;
    private final SysAssetMapper assetMapper;
    private final CodeGenerator codeGenerator;

    public PurchaseRequestServiceImpl(BizPurchaseRequestMapper purchaseRequestMapper,
                                     SysAssetMapper assetMapper,
                                     CodeGenerator codeGenerator) {
        this.purchaseRequestMapper = purchaseRequestMapper;
        this.assetMapper = assetMapper;
        this.codeGenerator = codeGenerator;
    }

    @Override
    public Page<BizPurchaseRequest> getPurchaseRequestPage(Integer pageNum, Integer pageSize, Integer status, Long deptId, String requestNo, String assetName) {
        Page<BizPurchaseRequest> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BizPurchaseRequest> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(BizPurchaseRequest::getStatus, status);
        }
        if (deptId != null) {
            wrapper.eq(BizPurchaseRequest::getDeptId, deptId);
        }
        if (requestNo != null && !requestNo.isBlank()) {
            wrapper.like(BizPurchaseRequest::getRequestNo, requestNo.trim());
        }
        if (assetName != null && !assetName.isBlank()) {
            wrapper.like(BizPurchaseRequest::getAssetName, assetName.trim());
        }

        wrapper.orderByDesc(BizPurchaseRequest::getCreateTime);
        return purchaseRequestMapper.selectPage(page, wrapper);
    }

    @Override
    public BizPurchaseRequest getPurchaseRequestById(Long id) {
        BizPurchaseRequest request = purchaseRequestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException(404, "申购单不存在");
        }
        return request;
    }

    @Override
    @Transactional
    public void submitPurchaseRequest(BizPurchaseRequest request) {
        // 生成申购单号
        Integer sequence = getTodaySequence();
        request.setRequestNo(codeGenerator.generatePurchaseRequestNo(sequence));
        request.setApplicantId(UserContext.getCurrentUserId());
        request.setStatus(0); // 待审批
        request.setCreateTime(LocalDateTime.now());
        request.setUpdateTime(LocalDateTime.now());
        purchaseRequestMapper.insert(request);
    }

    @Override
    @Transactional
    public void approvePurchaseRequest(Long id, Boolean approved, String remark) {
        BizPurchaseRequest request = purchaseRequestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException(404, "申购单不存在");
        }
        if (request.getStatus() != 0) {
            throw new BusinessException(1007, "申购单状态不正确，无法审批");
        }

        request.setApproverId(UserContext.getCurrentUserId());
        request.setApproveTime(LocalDateTime.now());
        request.setApproveRemark(remark);
        request.setStatus(approved ? 1 : 2); // 1-已通过，2-已拒绝
        request.setUpdateTime(LocalDateTime.now());
        purchaseRequestMapper.updateById(request);
    }

    @Override
    @Transactional
    public void purchaseAndStock(Long id) {
        BizPurchaseRequest request = purchaseRequestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException(404, "申购单不存在");
        }
        if (request.getStatus() != 1) {
            throw new BusinessException(1007, "只有已通过的申购单才能采购入库");
        }

        // 创建资产并入库
        SysAsset asset = new SysAsset();
        asset.setAssetName(request.getAssetName());
        // TODO: 生成资产编号
        asset.setAssetCode("ZC" + System.currentTimeMillis());
        asset.setCategoryId(request.getCategoryId());
        asset.setDeptId(request.getDeptId());
        asset.setSpecification(request.getSpecification());
        asset.setPrice(request.getEstimatedPrice());
        asset.setStatus(0); // 闲置
        asset.setIsBookable(0);
        assetMapper.insert(asset);

        // 更新申购单状态
        request.setStatus(3); // 已采购
        request.setUpdateTime(LocalDateTime.now());
        purchaseRequestMapper.updateById(request);
    }

    /**
     * 获取今日申购单序号
     */
    private Integer getTodaySequence() {
        LambdaQueryWrapper<BizPurchaseRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("DATE(create_time) = CURDATE()");
        long count = purchaseRequestMapper.selectCount(wrapper);
        return (int) (count + 1);
    }
}

