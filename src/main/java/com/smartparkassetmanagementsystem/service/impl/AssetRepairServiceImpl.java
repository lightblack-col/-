package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.BizAssetRepair;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.mapper.BizAssetRepairMapper;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.service.AssetRepairService;
import com.smartparkassetmanagementsystem.util.CodeGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资产维修服务实现
 */
@Service
public class AssetRepairServiceImpl implements AssetRepairService {

    private final BizAssetRepairMapper repairMapper;
    private final SysAssetMapper assetMapper;
    private final CodeGenerator codeGenerator;

    public AssetRepairServiceImpl(BizAssetRepairMapper repairMapper,
                                   SysAssetMapper assetMapper,
                                   CodeGenerator codeGenerator) {
        this.repairMapper = repairMapper;
        this.assetMapper = assetMapper;
        this.codeGenerator = codeGenerator;
    }

    @Override
    public Page<BizAssetRepair> getRepairPage(Integer pageNum, Integer pageSize, Integer status, Long deptId, String repairNo, String assetName) {
        Page<BizAssetRepair> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BizAssetRepair> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(BizAssetRepair::getStatus, status);
        }
        if (deptId != null) {
            wrapper.eq(BizAssetRepair::getDeptId, deptId);
        }
        if (StringUtils.hasText(repairNo)) {
            wrapper.like(BizAssetRepair::getRepairNo, repairNo.trim());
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
            wrapper.in(BizAssetRepair::getAssetId, assets.stream().map(SysAsset::getId).collect(Collectors.toSet()));
        }
        
        wrapper.orderByDesc(BizAssetRepair::getCreateTime);
        return repairMapper.selectPage(page, wrapper);
    }

    @Override
    public BizAssetRepair getRepairById(Long id) {
        BizAssetRepair repair = repairMapper.selectById(id);
        if (repair == null) {
            throw new BusinessException(404, "维修单不存在");
        }
        return repair;
    }

    @Override
    @Transactional
    public void submitRepairRequest(BizAssetRepair repair) {
        // 检查资产状态
        SysAsset asset = assetMapper.selectById(repair.getAssetId());
        if (asset == null) {
            throw new BusinessException(1003, "资产不存在");
        }
        if (asset.getStatus() != 1) {
            throw new BusinessException(1004, "只有在用状态的资产可以报修");
        }

        // 生成维修单号
        Integer sequence = getTodaySequence();
        repair.setRepairNo(codeGenerator.generateRepairNo(sequence));
        repair.setReporterId(UserContext.getCurrentUserId());
        repair.setStatus(0); // 待审批
        repair.setCreateTime(LocalDateTime.now());
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.insert(repair);

        // 更新资产状态为维修中
        asset.setStatus(2); // 维修中
        asset.setUpdateTime(LocalDateTime.now());
        assetMapper.updateById(asset);
    }

    @Override
    @Transactional
    public void approveRepairRequest(Long id, Boolean approved, String remark) {
        BizAssetRepair repair = repairMapper.selectById(id);
        if (repair == null) {
            throw new BusinessException(404, "维修单不存在");
        }
        if (repair.getStatus() != 0) {
            throw new BusinessException(1007, "维修单状态不正确，无法审批");
        }

        if (approved) {
            repair.setStatus(1); // 已通过
        } else {
            // 拒绝：恢复资产状态
            SysAsset asset = assetMapper.selectById(repair.getAssetId());
            if (asset != null) {
                asset.setStatus(1); // 恢复为在用
                asset.setUpdateTime(LocalDateTime.now());
                assetMapper.updateById(asset);
            }
            repair.setStatus(2); // 已拒绝
        }

        repair.setApproverId(UserContext.getCurrentUserId());
        repair.setApproveTime(LocalDateTime.now());
        repair.setApproveRemark(remark);
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateById(repair);
    }

    @Override
    @Transactional
    public void assignRepair(Long id, Long assigneeId) {
        BizAssetRepair repair = repairMapper.selectById(id);
        if (repair == null) {
            throw new BusinessException(404, "维修单不存在");
        }
        if (repair.getStatus() != 1) {
            throw new BusinessException(1007, "只有已通过的维修单才能派单");
        }

        repair.setAssigneeId(assigneeId);
        repair.setStatus(3); // 已派单
        repair.setAssignTime(LocalDateTime.now());
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateById(repair);
    }

    @Override
    @Transactional
    public void completeRepair(Long id, String repairResult, BigDecimal repairCost) {
        BizAssetRepair repair = repairMapper.selectById(id);
        if (repair == null) {
            throw new BusinessException(404, "维修单不存在");
        }
        if (repair.getStatus() != 3 && repair.getStatus() != 4) {
            throw new BusinessException(1007, "只有已派单或维修中的维修单才能完成");
        }

        repair.setRepairResult(repairResult);
        repair.setRepairCost(repairCost);
        repair.setStatus(5); // 已完成
        repair.setCompleteTime(LocalDateTime.now());
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateById(repair);
    }

    @Override
    @Transactional
    public void confirmRepair(Long id) {
        BizAssetRepair repair = repairMapper.selectById(id);
        if (repair == null) {
            throw new BusinessException(404, "维修单不存在");
        }
        if (repair.getStatus() != 5) {
            throw new BusinessException(1007, "只有已完成的维修单才能确认");
        }

        // 更新资产状态
        SysAsset asset = assetMapper.selectById(repair.getAssetId());
        if (asset != null) {
            // 根据维修结果决定恢复状态（这里简化处理，恢复为在用）
            asset.setStatus(1); // 在用
            asset.setUpdateTime(LocalDateTime.now());
            assetMapper.updateById(asset);
        }

        repair.setStatus(6); // 已确认
        repair.setConfirmTime(LocalDateTime.now());
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateById(repair);
    }

    @Override
    @Transactional
    public void acceptRepair(Long id) {
        BizAssetRepair repair = repairMapper.selectById(id);
        if (repair == null) {
            throw new BusinessException(404, "维修单不存在");
        }
        if (repair.getStatus() != 3) {
            throw new BusinessException(1007, "只有已派单的维修单才能接单");
        }
        
        Long currentUserId = UserContext.getCurrentUserId();
        // 检查是否是分配给当前用户的单
        if (repair.getAssigneeId() == null || !repair.getAssigneeId().equals(currentUserId)) {
            throw new BusinessException(403, "该维修单不是分配给您的，无法接单");
        }

        repair.setStatus(4); // 维修中
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateById(repair);
    }

    @Override
    public Page<BizAssetRepair> getMyRepairPage(Integer pageNum, Integer pageSize, Integer status) {
        Page<BizAssetRepair> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BizAssetRepair> wrapper = new LambdaQueryWrapper<>();
        
        Long currentUserId = UserContext.getCurrentUserId();
        wrapper.eq(BizAssetRepair::getAssigneeId, currentUserId);
        
        if (status != null) {
            wrapper.eq(BizAssetRepair::getStatus, status);
        }
        
        wrapper.orderByDesc(BizAssetRepair::getCreateTime);
        return repairMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<BizAssetRepair> getPendingRepairPage(Integer pageNum, Integer pageSize) {
        Page<BizAssetRepair> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BizAssetRepair> wrapper = new LambdaQueryWrapper<>();
        
        Long currentUserId = UserContext.getCurrentUserId();
        wrapper.eq(BizAssetRepair::getAssigneeId, currentUserId);
        wrapper.eq(BizAssetRepair::getStatus, 3); // 已派单
        
        wrapper.orderByDesc(BizAssetRepair::getAssignTime);
        return repairMapper.selectPage(page, wrapper);
    }

    /**
     * 获取今日维修单序号
     */
    private Integer getTodaySequence() {
        LambdaQueryWrapper<BizAssetRepair> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("DATE(create_time) = CURDATE()");
        long count = repairMapper.selectCount(wrapper);
        return (int) (count + 1);
    }
}

