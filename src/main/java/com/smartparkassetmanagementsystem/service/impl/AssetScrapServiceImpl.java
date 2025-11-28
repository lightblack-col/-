package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.BizAssetScrap;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.mapper.BizAssetScrapMapper;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.service.AssetScrapService;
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
 * 资产报废服务实现
 */
@Service
public class AssetScrapServiceImpl implements AssetScrapService {

    private final BizAssetScrapMapper scrapMapper;
    private final SysAssetMapper assetMapper;
    private final CodeGenerator codeGenerator;

    public AssetScrapServiceImpl(BizAssetScrapMapper scrapMapper,
                                  SysAssetMapper assetMapper,
                                  CodeGenerator codeGenerator) {
        this.scrapMapper = scrapMapper;
        this.assetMapper = assetMapper;
        this.codeGenerator = codeGenerator;
    }

    @Override
    public Page<BizAssetScrap> getScrapPage(Integer pageNum, Integer pageSize, Integer status, Long deptId, String scrapNo, String assetName) {
        Page<BizAssetScrap> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BizAssetScrap> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(BizAssetScrap::getStatus, status);
        }
        if (deptId != null) {
            wrapper.eq(BizAssetScrap::getDeptId, deptId);
        }
        if (StringUtils.hasText(scrapNo)) {
            wrapper.like(BizAssetScrap::getScrapNo, scrapNo.trim());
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
            wrapper.in(BizAssetScrap::getAssetId, assets.stream().map(SysAsset::getId).collect(Collectors.toSet()));
        }
        
        wrapper.orderByDesc(BizAssetScrap::getCreateTime);
        return scrapMapper.selectPage(page, wrapper);
    }

    @Override
    public BizAssetScrap getScrapById(Long id) {
        BizAssetScrap scrap = scrapMapper.selectById(id);
        if (scrap == null) {
            throw new BusinessException(404, "报废单不存在");
        }
        return scrap;
    }

    @Override
    @Transactional
    public void submitScrapRequest(BizAssetScrap scrap) {
        // 检查资产是否存在
        SysAsset asset = assetMapper.selectById(scrap.getAssetId());
        if (asset == null) {
            throw new BusinessException(1003, "资产不存在");
        }

        // 生成报废单号
        Integer sequence = getTodaySequence();
        scrap.setScrapNo(codeGenerator.generateScrapNo(sequence));
        scrap.setApplicantId(UserContext.getCurrentUserId());
        scrap.setStatus(0); // 待审批
        scrap.setCreateTime(LocalDateTime.now());
        scrap.setUpdateTime(LocalDateTime.now());
        scrapMapper.insert(scrap);
    }

    @Override
    @Transactional
    public void approveScrapRequest(Long id, Boolean approved, String remark) {
        BizAssetScrap scrap = scrapMapper.selectById(id);
        if (scrap == null) {
            throw new BusinessException(404, "报废单不存在");
        }
        if (scrap.getStatus() != 0) {
            throw new BusinessException(1007, "报废单状态不正确，无法审批");
        }

        scrap.setApproverId(UserContext.getCurrentUserId());
        scrap.setApproveTime(LocalDateTime.now());
        scrap.setApproveRemark(remark);
        scrap.setStatus(approved ? 1 : 2); // 1-已通过，2-已拒绝
        scrap.setUpdateTime(LocalDateTime.now());
        scrapMapper.updateById(scrap);
    }

    @Override
    @Transactional
    public void executeScrap(Long id) {
        BizAssetScrap scrap = scrapMapper.selectById(id);
        if (scrap == null) {
            throw new BusinessException(404, "报废单不存在");
        }
        if (scrap.getStatus() != 1) {
            throw new BusinessException(1007, "只有已通过的报废单才能执行报废");
        }

        // 更新资产状态为报废
        SysAsset asset = assetMapper.selectById(scrap.getAssetId());
        if (asset != null) {
            asset.setStatus(3); // 报废
            asset.setUpdateTime(LocalDateTime.now());
            assetMapper.updateById(asset);
        }

        // 更新报废单
        scrap.setStatus(3); // 已报废
        scrap.setScrapDate(LocalDate.now());
        scrap.setUpdateTime(LocalDateTime.now());
        scrapMapper.updateById(scrap);
    }

    /**
     * 获取今日报废单序号
     */
    private Integer getTodaySequence() {
        LambdaQueryWrapper<BizAssetScrap> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("DATE(create_time) = CURDATE()");
        long count = scrapMapper.selectCount(wrapper);
        return (int) (count + 1);
    }
}

