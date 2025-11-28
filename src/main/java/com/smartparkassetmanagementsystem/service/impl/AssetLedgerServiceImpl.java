package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.dto.AssetLedgerDTO;
import com.smartparkassetmanagementsystem.dto.AssetLedgerHistoryItemDTO;
import com.smartparkassetmanagementsystem.entity.BizAssetBorrow;
import com.smartparkassetmanagementsystem.entity.BizAssetRepair;
import com.smartparkassetmanagementsystem.entity.BizAssetScrap;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.entity.SysCategory;
import com.smartparkassetmanagementsystem.entity.SysDept;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.mapper.BizAssetBorrowMapper;
import com.smartparkassetmanagementsystem.mapper.BizAssetRepairMapper;
import com.smartparkassetmanagementsystem.mapper.BizAssetScrapMapper;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.mapper.SysCategoryMapper;
import com.smartparkassetmanagementsystem.mapper.SysDeptMapper;
import com.smartparkassetmanagementsystem.mapper.SysUserMapper;
import com.smartparkassetmanagementsystem.service.AssetLedgerService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 资产台账服务实现
 */
@Service
public class AssetLedgerServiceImpl implements AssetLedgerService {

    private final SysAssetMapper assetMapper;
    private final SysCategoryMapper categoryMapper;
    private final SysDeptMapper deptMapper;
    private final BizAssetBorrowMapper assetBorrowMapper;
    private final BizAssetRepairMapper assetRepairMapper;
    private final BizAssetScrapMapper assetScrapMapper;
    private final SysUserMapper userMapper;

    public AssetLedgerServiceImpl(SysAssetMapper assetMapper,
                                  SysCategoryMapper categoryMapper,
                                  SysDeptMapper deptMapper,
                                  BizAssetBorrowMapper assetBorrowMapper,
                                  BizAssetRepairMapper assetRepairMapper,
                                  BizAssetScrapMapper assetScrapMapper,
                                  SysUserMapper userMapper) {
        this.assetMapper = assetMapper;
        this.categoryMapper = categoryMapper;
        this.deptMapper = deptMapper;
        this.assetBorrowMapper = assetBorrowMapper;
        this.assetRepairMapper = assetRepairMapper;
        this.assetScrapMapper = assetScrapMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<AssetLedgerDTO> getAssetLedgers() {
        List<SysAsset> assets = assetMapper.selectList(null);
        if (assets.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, String> categoryMap = loadCategoryNames();
        Map<Long, String> deptMap = loadDeptNames();

        List<AssetLedgerDTO> result = assets.stream()
            .map(asset -> buildLedger(asset, categoryMap, deptMap))
            .collect(Collectors.toList());

        result.sort(Comparator.comparing(
            this::getLatestActivityTime,
            Comparator.nullsLast(Comparator.reverseOrder())
        ));

        return result;
    }

    @Override
    public AssetLedgerDTO getAssetLedger(Long assetId) {
        SysAsset asset = assetMapper.selectById(assetId);
        if (asset == null) {
            throw new BusinessException(404, "资产不存在");
        }
        Map<Long, String> categoryMap = loadCategoryNames();
        Map<Long, String> deptMap = loadDeptNames();
        return buildLedger(asset, categoryMap, deptMap);
    }

    private AssetLedgerDTO buildLedger(SysAsset asset,
                                       Map<Long, String> categoryMap,
                                       Map<Long, String> deptMap) {
        List<BizAssetBorrow> borrowList = assetBorrowMapper.selectList(
            new LambdaQueryWrapper<BizAssetBorrow>()
                .eq(BizAssetBorrow::getAssetId, asset.getId())
        );
        List<BizAssetRepair> repairList = assetRepairMapper.selectList(
            new LambdaQueryWrapper<BizAssetRepair>()
                .eq(BizAssetRepair::getAssetId, asset.getId())
        );
        List<BizAssetScrap> scrapList = assetScrapMapper.selectList(
            new LambdaQueryWrapper<BizAssetScrap>()
                .eq(BizAssetScrap::getAssetId, asset.getId())
        );

        Set<Long> userIds = collectUserIds(borrowList, repairList, scrapList);
        Map<Long, String> userNameMap = loadUserNames(userIds);

        AssetLedgerDTO dto = new AssetLedgerDTO();
        dto.setAssetId(asset.getId());
        dto.setAssetName(asset.getAssetName());
        dto.setAssetCode(asset.getAssetCode());
        dto.setCategoryName(categoryMap.getOrDefault(asset.getCategoryId(), "-"));
        dto.setDeptName(deptMap.getOrDefault(asset.getDeptId(), "-"));
        dto.setStatusLabel(resolveAssetStatus(asset.getStatus()));
        dto.setPurchaseDate(asset.getPurchaseDate());
        dto.setPrice(asset.getPrice());
        dto.setWarrantyPeriod(asset.getWarrantyPeriod());
        dto.setLocation(asset.getLocation());

        dto.setTotalBorrowCount(borrowList.size());
        dto.setTotalRepairCount(repairList.size());
        dto.setTotalScrapCount(scrapList.size());

        dto.setLastBorrowTime(getLatestTime(borrowList.stream()
            .map(BizAssetBorrow::getCreateTime)
            .collect(Collectors.toList())));
        dto.setLastRepairTime(getLatestTime(repairList.stream()
            .map(BizAssetRepair::getCreateTime)
            .collect(Collectors.toList())));
        dto.setLastScrapTime(getLatestTime(scrapList.stream()
            .map(BizAssetScrap::getCreateTime)
            .collect(Collectors.toList())));

        List<AssetLedgerHistoryItemDTO> history = new ArrayList<>();
        history.addAll(convertBorrowHistory(borrowList, userNameMap));
        history.addAll(convertRepairHistory(repairList, userNameMap));
        history.addAll(convertScrapHistory(scrapList, userNameMap));
        history.sort(Comparator.comparing(AssetLedgerHistoryItemDTO::getTime,
            Comparator.nullsLast(Comparator.reverseOrder())));
        dto.setHistory(history);
        return dto;
    }

    private LocalDateTime getLatestActivityTime(AssetLedgerDTO dto) {
        if (dto.getHistory() != null && !dto.getHistory().isEmpty()) {
            return dto.getHistory().get(0).getTime();
        }
        return null;
    }

    private Map<Long, String> loadCategoryNames() {
        List<SysCategory> categories = categoryMapper.selectList(null);
        return categories.stream()
            .collect(Collectors.toMap(SysCategory::getId, SysCategory::getCategoryName));
    }

    private Map<Long, String> loadDeptNames() {
        List<SysDept> depts = deptMapper.selectList(null);
        return depts.stream()
            .collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName));
    }

    private Map<Long, String> loadUserNames(Set<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysUser> users = userMapper.selectBatchIds(userIds);
        Map<Long, String> result = new HashMap<>();
        for (SysUser user : users) {
            result.put(user.getId(), user.getRealName() != null ? user.getRealName() : user.getUsername());
        }
        return result;
    }

    private Set<Long> collectUserIds(List<BizAssetBorrow> borrowList,
                                     List<BizAssetRepair> repairList,
                                     List<BizAssetScrap> scrapList) {
        Set<Long> ids = new java.util.HashSet<>();
        for (BizAssetBorrow borrow : borrowList) {
            if (borrow.getBorrowerId() != null) {
                ids.add(borrow.getBorrowerId());
            }
            if (borrow.getApproverId() != null) {
                ids.add(borrow.getApproverId());
            }
        }
        for (BizAssetRepair repair : repairList) {
            if (repair.getReporterId() != null) {
                ids.add(repair.getReporterId());
            }
            if (repair.getApproverId() != null) {
                ids.add(repair.getApproverId());
            }
            if (repair.getAssigneeId() != null) {
                ids.add(repair.getAssigneeId());
            }
        }
        for (BizAssetScrap scrap : scrapList) {
            if (scrap.getApplicantId() != null) {
                ids.add(scrap.getApplicantId());
            }
            if (scrap.getApproverId() != null) {
                ids.add(scrap.getApproverId());
            }
        }
        return ids;
    }

    private List<AssetLedgerHistoryItemDTO> convertBorrowHistory(List<BizAssetBorrow> borrowList,
                                                                 Map<Long, String> userNameMap) {
        if (borrowList.isEmpty()) {
            return Collections.emptyList();
        }
        return borrowList.stream().map(item -> {
            AssetLedgerHistoryItemDTO history = new AssetLedgerHistoryItemDTO();
            history.setType("borrow");
            history.setTitle("资产领用 - " + defaultString(item.getBorrowNo(), ""));
            history.setDescription("用途：" + defaultString(item.getPurpose(), "—") +
                " ｜ 状态：" + resolveBorrowStatus(item.getStatus()));
            history.setTime(item.getCreateTime());
            history.setOperatorName(userNameMap.getOrDefault(item.getBorrowerId(), "-"));
            return history;
        }).collect(Collectors.toList());
    }

    private List<AssetLedgerHistoryItemDTO> convertRepairHistory(List<BizAssetRepair> repairList,
                                                                 Map<Long, String> userNameMap) {
        if (repairList.isEmpty()) {
            return Collections.emptyList();
        }
        return repairList.stream().map(item -> {
            AssetLedgerHistoryItemDTO history = new AssetLedgerHistoryItemDTO();
            history.setType("repair");
            history.setTitle("资产报修 - " + defaultString(item.getRepairNo(), ""));
            history.setDescription("故障：" + defaultString(item.getFaultDescription(), "—") +
                " ｜ 状态：" + resolveRepairStatus(item.getStatus()));
            history.setTime(item.getCreateTime());
            history.setOperatorName(userNameMap.getOrDefault(item.getReporterId(), "-"));
            return history;
        }).collect(Collectors.toList());
    }

    private List<AssetLedgerHistoryItemDTO> convertScrapHistory(List<BizAssetScrap> scrapList,
                                                                Map<Long, String> userNameMap) {
        if (scrapList.isEmpty()) {
            return Collections.emptyList();
        }
        return scrapList.stream().map(item -> {
            AssetLedgerHistoryItemDTO history = new AssetLedgerHistoryItemDTO();
            history.setType("scrap");
            history.setTitle("资产报废 - " + defaultString(item.getScrapNo(), ""));
            history.setDescription("原因：" + defaultString(item.getScrapReason(), "—") +
                " ｜ 状态：" + resolveScrapStatus(item.getStatus()));
            history.setTime(item.getCreateTime());
            history.setOperatorName(userNameMap.getOrDefault(item.getApplicantId(), "-"));
            return history;
        }).collect(Collectors.toList());
    }

    private LocalDateTime getLatestTime(List<LocalDateTime> times) {
        return times.stream()
            .filter(Objects::nonNull)
            .max(LocalDateTime::compareTo)
            .orElse(null);
    }

    private String resolveAssetStatus(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "闲置";
            case 1:
                return "在用";
            case 2:
                return "维修中";
            case 3:
                return "已报废";
            default:
                return "未知";
        }
    }

    private String resolveBorrowStatus(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "待审批";
            case 1:
                return "已领用";
            case 2:
                return "已归还";
            case 3:
                return "已拒绝";
            default:
                return "未知";
        }
    }

    private String resolveRepairStatus(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "待审批";
            case 1:
                return "已通过";
            case 2:
                return "已拒绝";
            case 3:
                return "已派单";
            case 4:
                return "维修中";
            case 5:
                return "已完成";
            case 6:
                return "已确认";
            default:
                return "未知";
        }
    }

    private String resolveScrapStatus(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "待审批";
            case 1:
                return "已通过";
            case 2:
                return "已拒绝";
            case 3:
                return "已报废";
            default:
                return "未知";
        }
    }

    private String defaultString(String value, String defaultValue) {
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }
}

