package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.entity.SysCategory;
import com.smartparkassetmanagementsystem.entity.SysDept;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.mapper.SysCategoryMapper;
import com.smartparkassetmanagementsystem.mapper.SysDeptMapper;
import com.smartparkassetmanagementsystem.mapper.SysUserMapper;
import com.smartparkassetmanagementsystem.service.AssetService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 资产管理服务实现
 */
@Service
public class AssetServiceImpl implements AssetService {

    private final SysAssetMapper assetMapper;
    private final SysCategoryMapper categoryMapper;
    private final SysDeptMapper deptMapper;
    private final SysUserMapper userMapper;

    public AssetServiceImpl(SysAssetMapper assetMapper, 
                           SysCategoryMapper categoryMapper,
                           SysDeptMapper deptMapper,
                           SysUserMapper userMapper) {
        this.assetMapper = assetMapper;
        this.categoryMapper = categoryMapper;
        this.deptMapper = deptMapper;
        this.userMapper = userMapper;
    }

    @Override
    public Page<SysAsset> getAssetPage(Integer pageNum, Integer pageSize, String assetName, Integer status, Long deptId) {
        Page<SysAsset> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysAsset> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(assetName)) {
            wrapper.like(SysAsset::getAssetName, assetName);
        }
        if (status != null) {
            wrapper.eq(SysAsset::getStatus, status);
        }
        if (deptId != null) {
            wrapper.eq(SysAsset::getDeptId, deptId);
        }
        
        wrapper.orderByDesc(SysAsset::getCreateTime);
        return assetMapper.selectPage(page, wrapper);
    }

    @Override
    public SysAsset getAssetById(Long id) {
        SysAsset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException(1003, "资产不存在");
        }
        return asset;
    }

    @Override
    public void addAsset(SysAsset asset) {
        // 检查资产编号是否重复
        LambdaQueryWrapper<SysAsset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAsset::getAssetCode, asset.getAssetCode());
        if (assetMapper.selectOne(wrapper) != null) {
            throw new BusinessException(1008, "资产编号已存在");
        }
        assetMapper.insert(asset);
    }

    @Override
    public void updateAsset(SysAsset asset) {
        // 检查资产是否存在
        SysAsset existAsset = assetMapper.selectById(asset.getId());
        if (existAsset == null) {
            throw new BusinessException(1003, "资产不存在");
        }
        
        // 如果修改了资产编号，检查是否重复
        if (!existAsset.getAssetCode().equals(asset.getAssetCode())) {
            LambdaQueryWrapper<SysAsset> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysAsset::getAssetCode, asset.getAssetCode());
            if (assetMapper.selectOne(wrapper) != null) {
                throw new BusinessException(1008, "资产编号已存在");
            }
        }
        
        assetMapper.updateById(asset);
    }

    @Override
    public void deleteAsset(Long id) {
        SysAsset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException(1003, "资产不存在");
        }
        assetMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void importAssets(MultipartFile file) {
        try {
            // 读取Excel
            List<com.smartparkassetmanagementsystem.dto.AssetImportDTO> importList = 
                com.smartparkassetmanagementsystem.util.ExcelUtil.readExcel(
                    file.getInputStream(), 
                    com.smartparkassetmanagementsystem.dto.AssetImportDTO.class
                );

            // 导入资产
            for (com.smartparkassetmanagementsystem.dto.AssetImportDTO importDTO : importList) {
                // 检查资产编号是否已存在
                LambdaQueryWrapper<SysAsset> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(SysAsset::getAssetCode, importDTO.getAssetCode());
                if (assetMapper.selectOne(wrapper) != null) {
                    continue; // 跳过已存在的资产
                }

                // 创建资产
                SysAsset asset = new SysAsset();
                asset.setAssetName(importDTO.getAssetName());
                asset.setAssetCode(importDTO.getAssetCode());
                asset.setModel(importDTO.getModel());
                asset.setSpecification(importDTO.getSpecification());
                asset.setPurchaseDate(importDTO.getPurchaseDate());
                asset.setPrice(importDTO.getPrice());
                asset.setLocation(importDTO.getLocation());
                
                // 状态转换
                Integer status = 0; // 默认闲置
                if ("在用".equals(importDTO.getStatus())) {
                    status = 1;
                } else if ("维修中".equals(importDTO.getStatus())) {
                    status = 2;
                } else if ("报废".equals(importDTO.getStatus())) {
                    status = 3;
                }
                asset.setStatus(status);
                
                // TODO: 根据分类名称查询分类ID
                asset.setCategoryId(1L); // 临时设置
                // TODO: 根据部门名称查询部门ID
                asset.setDeptId(1L); // 临时设置
                // TODO: 根据用户名查询用户ID
                asset.setUserId(null); // 临时设置
                
                assetMapper.insert(asset);
            }
        } catch (Exception e) {
            throw new BusinessException(500, "导入资产失败：" + e.getMessage());
        }
    }

    @Override
    public void exportAssets(HttpServletResponse response, String assetName, Integer status, Long deptId) {
        // 构建查询条件
        LambdaQueryWrapper<SysAsset> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(assetName)) {
            wrapper.like(SysAsset::getAssetName, assetName);
        }
        if (status != null) {
            wrapper.eq(SysAsset::getStatus, status);
        }
        if (deptId != null) {
            wrapper.eq(SysAsset::getDeptId, deptId);
        }
        wrapper.orderByDesc(SysAsset::getCreateTime);
        
        // 查询资产列表
        List<SysAsset> assets = assetMapper.selectList(wrapper);
        
        // 批量查询关联数据，提高性能
        Set<Long> categoryIds = assets.stream()
            .map(SysAsset::getCategoryId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Set<Long> deptIds = assets.stream()
            .map(SysAsset::getDeptId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Set<Long> userIds = assets.stream()
            .map(SysAsset::getUserId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        
        Map<Long, SysCategory> categoryMap = categoryIds.isEmpty() 
            ? Collections.emptyMap()
            : categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(SysCategory::getId, c -> c));
        Map<Long, SysDept> deptMap = deptIds.isEmpty()
            ? Collections.emptyMap()
            : deptMapper.selectBatchIds(deptIds).stream()
                .collect(Collectors.toMap(SysDept::getId, d -> d));
        Map<Long, SysUser> userMap = userIds.isEmpty()
            ? Collections.emptyMap()
            : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));
        
        // 转换为导出DTO
        List<com.smartparkassetmanagementsystem.dto.AssetExportDTO> exportList = assets.stream().map(asset -> {
            com.smartparkassetmanagementsystem.dto.AssetExportDTO dto = new com.smartparkassetmanagementsystem.dto.AssetExportDTO();
            dto.setAssetCode(asset.getAssetCode());
            dto.setAssetName(asset.getAssetName());
            
            // 查询分类名称
            if (asset.getCategoryId() != null && categoryMap.containsKey(asset.getCategoryId())) {
                dto.setCategoryName(categoryMap.get(asset.getCategoryId()).getCategoryName());
            } else {
                dto.setCategoryName("-");
            }
            
            // 查询部门名称
            if (asset.getDeptId() != null && deptMap.containsKey(asset.getDeptId())) {
                dto.setDeptName(deptMap.get(asset.getDeptId()).getDeptName());
            } else {
                dto.setDeptName("-");
            }
            
            // 查询责任人名称
            if (asset.getUserId() != null && userMap.containsKey(asset.getUserId())) {
                dto.setUserName(userMap.get(asset.getUserId()).getRealName());
            } else {
                dto.setUserName("-");
            }
            
            dto.setPurchaseDate(asset.getPurchaseDate());
            dto.setPrice(asset.getPrice());
            dto.setLocation(asset.getLocation() != null ? asset.getLocation() : "-");
            
            // 状态转换
            String statusText = "闲置";
            if (asset.getStatus() != null) {
                if (asset.getStatus() == 1) {
                    statusText = "在用";
                } else if (asset.getStatus() == 2) {
                    statusText = "维修中";
                } else if (asset.getStatus() == 3) {
                    statusText = "报废";
                }
            }
            dto.setStatus(statusText);
            
            return dto;
        }).collect(Collectors.toList());

        // 生成文件名（包含筛选条件）
        String fileName = "资产数据";
        if (StringUtils.hasText(assetName) || status != null || deptId != null) {
            fileName += "_筛选";
        }
        fileName += "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        // 导出Excel
        com.smartparkassetmanagementsystem.util.ExcelUtil.exportExcel(
            response, 
            exportList, 
            com.smartparkassetmanagementsystem.dto.AssetExportDTO.class, 
            fileName
        );
    }
}

