package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.BizAssetBorrow;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.mapper.BizAssetBorrowMapper;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.service.AssetBorrowService;
import com.smartparkassetmanagementsystem.util.CodeGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资产领用服务实现
 */
@Service
public class AssetBorrowServiceImpl implements AssetBorrowService {

    private final BizAssetBorrowMapper borrowMapper;
    private final SysAssetMapper assetMapper;
    private final CodeGenerator codeGenerator;

    public AssetBorrowServiceImpl(BizAssetBorrowMapper borrowMapper,
                                   SysAssetMapper assetMapper,
                                   CodeGenerator codeGenerator) {
        this.borrowMapper = borrowMapper;
        this.assetMapper = assetMapper;
        this.codeGenerator = codeGenerator;
    }

    @Override
    public Page<BizAssetBorrow> getBorrowPage(Integer pageNum, Integer pageSize, Integer status, Long deptId, String borrowNo, String assetName) {
        Page<BizAssetBorrow> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BizAssetBorrow> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(BizAssetBorrow::getStatus, status);
        }
        if (deptId != null) {
            wrapper.eq(BizAssetBorrow::getDeptId, deptId);
        }
        if (StringUtils.hasText(borrowNo)) {
            wrapper.like(BizAssetBorrow::getBorrowNo, borrowNo);
        }
        if (StringUtils.hasText(assetName)) {
            LambdaQueryWrapper<SysAsset> assetWrapper = new LambdaQueryWrapper<>();
            assetWrapper.like(SysAsset::getAssetName, assetName.trim());
            assetWrapper.select(SysAsset::getId);
            List<SysAsset> assets = assetMapper.selectList(assetWrapper);
            if (CollectionUtils.isEmpty(assets)) {
                page.setRecords(Collections.emptyList());
                page.setTotal(0L);
                return page;
            }
            wrapper.in(BizAssetBorrow::getAssetId, assets.stream().map(SysAsset::getId).collect(Collectors.toSet()));
        }

        wrapper.orderByDesc(BizAssetBorrow::getCreateTime);
        return borrowMapper.selectPage(page, wrapper);
    }

    @Override
    public BizAssetBorrow getBorrowById(Long id) {
        BizAssetBorrow borrow = borrowMapper.selectById(id);
        if (borrow == null) {
            throw new BusinessException(404, "领用单不存在");
        }
        return borrow;
    }

    @Override
    @Transactional
    public void submitBorrowRequest(BizAssetBorrow borrow) {
        // 检查资产状态
        SysAsset asset = assetMapper.selectById(borrow.getAssetId());
        if (asset == null) {
            throw new BusinessException(1003, "资产不存在");
        }
        if (asset.getStatus() != 0) {
            throw new BusinessException(1004, "只有闲置状态的资产可以被领用");
        }

        // 生成领用单号
        Integer sequence = getTodaySequence();
        borrow.setBorrowNo(codeGenerator.generateBorrowNo(sequence));
        borrow.setBorrowerId(UserContext.getCurrentUserId());
        borrow.setBorrowDate(LocalDate.now());
        borrow.setStatus(0); // 待审批
        borrow.setCreateTime(LocalDateTime.now());
        borrow.setUpdateTime(LocalDateTime.now());
        borrowMapper.insert(borrow);
    }

    @Override
    @Transactional
    public void approveBorrowRequest(Long id, Boolean approved, String remark) {
        BizAssetBorrow borrow = borrowMapper.selectById(id);
        if (borrow == null) {
            throw new BusinessException(404, "领用单不存在");
        }
        if (borrow.getStatus() != 0) {
            throw new BusinessException(1007, "领用单状态不正确，无法审批");
        }

        if (approved) {
            // 批准：更新资产状态和责任人为领用人
            SysAsset asset = assetMapper.selectById(borrow.getAssetId());
            if (asset == null || asset.getStatus() != 0) {
                throw new BusinessException(1004, "资产状态不允许领用");
            }
            asset.setStatus(1); // 在用
            asset.setUserId(borrow.getBorrowerId());
            asset.setUpdateTime(LocalDateTime.now());
            assetMapper.updateById(asset);

            borrow.setStatus(1); // 已领用
        } else {
            borrow.setStatus(3); // 已拒绝
        }

        borrow.setApproverId(UserContext.getCurrentUserId());
        borrow.setApproveTime(LocalDateTime.now());
        borrow.setUpdateTime(LocalDateTime.now());
        borrowMapper.updateById(borrow);
    }

    @Override
    @Transactional
    public void returnAsset(Long id, String remark) {
        BizAssetBorrow borrow = borrowMapper.selectById(id);
        if (borrow == null) {
            throw new BusinessException(404, "领用单不存在");
        }
        if (borrow.getStatus() != 1) {
            throw new BusinessException(1007, "只有已领用的资产才能归还");
        }

        // 更新资产状态
        SysAsset asset = assetMapper.selectById(borrow.getAssetId());
        if (asset != null) {
            asset.setStatus(0); // 闲置
            asset.setUserId(null);
            asset.setUpdateTime(LocalDateTime.now());
            assetMapper.updateById(asset);
        }

        // 更新领用单
        borrow.setStatus(2); // 已归还
        borrow.setReturnDate(LocalDate.now());
        borrow.setReturnRemark(remark);
        borrow.setUpdateTime(LocalDateTime.now());
        borrowMapper.updateById(borrow);
    }

    /**
     * 获取今日领用单序号
     */
    private Integer getTodaySequence() {
        LambdaQueryWrapper<BizAssetBorrow> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("DATE(create_time) = CURDATE()");
        long count = borrowMapper.selectCount(wrapper);
        return (int) (count + 1);
    }
}

