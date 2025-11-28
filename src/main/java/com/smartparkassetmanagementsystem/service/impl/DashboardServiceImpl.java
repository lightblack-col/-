package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.smartparkassetmanagementsystem.dto.DashboardBookingHotDTO;
import com.smartparkassetmanagementsystem.dto.DashboardCategoryDTO;
import com.smartparkassetmanagementsystem.dto.DashboardOverviewDTO;
import com.smartparkassetmanagementsystem.dto.DashboardRepairSummaryDTO;
import com.smartparkassetmanagementsystem.dto.DashboardStatusDTO;
import com.smartparkassetmanagementsystem.entity.BizAssetRepair;
import com.smartparkassetmanagementsystem.entity.BizBooking;
import com.smartparkassetmanagementsystem.entity.BizPurchaseRequest;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.entity.SysCategory;
import com.smartparkassetmanagementsystem.mapper.BizAssetRepairMapper;
import com.smartparkassetmanagementsystem.mapper.BizBookingMapper;
import com.smartparkassetmanagementsystem.mapper.BizPurchaseRequestMapper;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.mapper.SysCategoryMapper;
import com.smartparkassetmanagementsystem.service.DashboardService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 仪表盘统计服务实现
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final SysAssetMapper assetMapper;
    private final SysCategoryMapper categoryMapper;
    private final BizBookingMapper bookingMapper;
    private final BizPurchaseRequestMapper purchaseRequestMapper;
    private final BizAssetRepairMapper assetRepairMapper;

    public DashboardServiceImpl(SysAssetMapper assetMapper,
                                SysCategoryMapper categoryMapper,
                                BizBookingMapper bookingMapper,
                                BizPurchaseRequestMapper purchaseRequestMapper,
                                BizAssetRepairMapper assetRepairMapper) {
        this.assetMapper = assetMapper;
        this.categoryMapper = categoryMapper;
        this.bookingMapper = bookingMapper;
        this.purchaseRequestMapper = purchaseRequestMapper;
        this.assetRepairMapper = assetRepairMapper;
    }

    @Override
    public DashboardOverviewDTO getOverview() {
        DashboardOverviewDTO dto = new DashboardOverviewDTO();

        // 基础指标
        long totalAssets = Optional.ofNullable(assetMapper.selectCount(null)).orElse(0L);
        long inUseAssets = Optional.ofNullable(assetMapper.selectCount(new LambdaQueryWrapper<SysAsset>().eq(SysAsset::getStatus, 1))).orElse(0L);
        long idleAssets = Optional.ofNullable(assetMapper.selectCount(new LambdaQueryWrapper<SysAsset>().eq(SysAsset::getStatus, 0))).orElse(0L);
        long repairingAssets = Optional.ofNullable(assetMapper.selectCount(new LambdaQueryWrapper<SysAsset>().eq(SysAsset::getStatus, 2))).orElse(0L);

        dto.setTotalAssets(totalAssets);
        dto.setInUseAssets(inUseAssets);
        dto.setIdleAssets(idleAssets);
        dto.setRepairingAssets(repairingAssets);

        // 资产状态分布
        List<Map<String, Object>> statusMaps = assetMapper.selectMaps(new QueryWrapper<SysAsset>()
            .select("status", "COUNT(*) AS count")
            .groupBy("status"));
        List<DashboardStatusDTO> statusItems = statusMaps.stream().map(map -> {
            DashboardStatusDTO item = new DashboardStatusDTO();
            item.setStatus(((Number) map.getOrDefault("status", 0)).intValue());
            item.setCount(((Number) map.getOrDefault("count", 0)).longValue());
            return item;
        }).collect(Collectors.toList());
        dto.setStatusDistribution(statusItems);

        // 资产分类分布
        List<Map<String, Object>> categoryMaps = assetMapper.selectMaps(new QueryWrapper<SysAsset>()
            .select("category_id", "COUNT(*) AS count")
            .groupBy("category_id"));

        Map<Long, Long> categoryCountMap = new LinkedHashMap<>();
        List<Long> categoryIds = new ArrayList<>();
        for (Map<String, Object> map : categoryMaps) {
            Long categoryId = Optional.ofNullable((Number) map.get("category_id")).map(Number::longValue).orElse(null);
            if (categoryId != null) {
                categoryIds.add(categoryId);
                categoryCountMap.put(categoryId, ((Number) map.getOrDefault("count", 0)).longValue());
            }
        }

        Map<Long, SysCategory> categoryInfoMap = categoryIds.isEmpty() ? new HashMap<>() :
            categoryMapper.selectBatchIds(categoryIds).stream().collect(Collectors.toMap(SysCategory::getId, c -> c));

        List<DashboardCategoryDTO> categoryItems = categoryCountMap.entrySet().stream().map(entry -> {
            DashboardCategoryDTO item = new DashboardCategoryDTO();
            item.setCategoryId(entry.getKey());
            SysCategory category = categoryInfoMap.get(entry.getKey());
            item.setCategoryName(category != null ? category.getCategoryName() : "未分类");
            item.setCount(entry.getValue());
            return item;
        }).collect(Collectors.toList());
        dto.setCategoryDistribution(categoryItems);

        // 费用趋势
        Year currentYear = Year.now();
        LocalDate yearStartDate = currentYear.atDay(1);
        LocalDate yearEndDate = currentYear.plusYears(1).atDay(1);
        LocalDateTime yearStart = yearStartDate.atStartOfDay();
        LocalDateTime yearEnd = yearEndDate.atStartOfDay();

        // 采购费用（已审批）
        List<BizPurchaseRequest> approvedPurchases = purchaseRequestMapper.selectList(new LambdaQueryWrapper<BizPurchaseRequest>()
            .eq(BizPurchaseRequest::getStatus, 1)
            .isNotNull(BizPurchaseRequest::getApproveTime)
            .ge(BizPurchaseRequest::getApproveTime, yearStart)
            .lt(BizPurchaseRequest::getApproveTime, yearEnd));

        Map<YearMonth, BigDecimal> purchaseCostMap = approvedPurchases.stream()
            .collect(Collectors.groupingBy(req -> YearMonth.from(req.getApproveTime()),
                Collectors.reducing(BigDecimal.ZERO,
                    req -> Optional.ofNullable(req.getEstimatedPrice()).orElse(BigDecimal.ZERO),
                    BigDecimal::add)));

        // 维修费用（已完成）
        List<BizAssetRepair> completedRepairs = assetRepairMapper.selectList(new LambdaQueryWrapper<BizAssetRepair>()
            .isNotNull(BizAssetRepair::getCompleteTime)
            .isNotNull(BizAssetRepair::getRepairCost)
            .ge(BizAssetRepair::getCompleteTime, yearStart)
            .lt(BizAssetRepair::getCompleteTime, yearEnd));

        Map<YearMonth, BigDecimal> repairCostMap = completedRepairs.stream()
            .collect(Collectors.groupingBy(repair -> YearMonth.from(repair.getCompleteTime()),
                Collectors.reducing(BigDecimal.ZERO,
                    repair -> Optional.ofNullable(repair.getRepairCost()).orElse(BigDecimal.ZERO),
                    BigDecimal::add)));

        List<String> months = new ArrayList<>();
        List<BigDecimal> purchaseCosts = new ArrayList<>();
        List<BigDecimal> repairCosts = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            YearMonth yearMonth = YearMonth.of(currentYear.getValue(), month);
            months.add(String.format("%02d月", month));
            purchaseCosts.add(purchaseCostMap.getOrDefault(yearMonth, BigDecimal.ZERO));
            repairCosts.add(repairCostMap.getOrDefault(yearMonth, BigDecimal.ZERO));
        }

        dto.setMonths(months);
        dto.setPurchaseCostTrend(purchaseCosts);
        dto.setRepairCostTrend(repairCosts);

        // 预约热度 TOP
        LocalDateTime bookingStart = LocalDateTime.now().minus(30, ChronoUnit.DAYS);
        List<Map<String, Object>> bookingMaps = bookingMapper.selectMaps(new QueryWrapper<BizBooking>()
            .select("asset_id", "COUNT(*) AS cnt")
            .eq("status", 1)
            .ge("start_time", bookingStart)
            .groupBy("asset_id")
            .orderByDesc("cnt")
            .last("LIMIT 5"));

        Map<Long, Long> bookingCountMap = new LinkedHashMap<>();
        List<Long> bookingAssetIds = new ArrayList<>();
        for (Map<String, Object> map : bookingMaps) {
            Long assetId = Optional.ofNullable((Number) map.get("asset_id")).map(Number::longValue).orElse(null);
            if (assetId != null) {
                bookingAssetIds.add(assetId);
                bookingCountMap.put(assetId, ((Number) map.getOrDefault("cnt", 0)).longValue());
            }
        }
        Map<Long, SysAsset> bookingAssetMap = bookingAssetIds.isEmpty()
            ? Collections.emptyMap()
            : assetMapper.selectBatchIds(bookingAssetIds).stream()
                .collect(Collectors.toMap(SysAsset::getId, asset -> asset));
        List<DashboardBookingHotDTO> bookingHotList = bookingCountMap.entrySet().stream().map(entry -> {
            DashboardBookingHotDTO item = new DashboardBookingHotDTO();
            item.setAssetId(entry.getKey());
            SysAsset asset = bookingAssetMap.get(entry.getKey());
            item.setAssetName(asset != null ? asset.getAssetName() : "资源" + entry.getKey());
            item.setCount(entry.getValue());
            return item;
        }).collect(Collectors.toList());
        dto.setBookingHotList(bookingHotList);

        // 维修统计
        DashboardRepairSummaryDTO repairSummary = new DashboardRepairSummaryDTO();
        repairSummary.setPendingApprove(Optional.ofNullable(
            assetRepairMapper.selectCount(new LambdaQueryWrapper<BizAssetRepair>().eq(BizAssetRepair::getStatus, 0))
        ).orElse(0L));
        repairSummary.setPendingAssign(Optional.ofNullable(
            assetRepairMapper.selectCount(new LambdaQueryWrapper<BizAssetRepair>().eq(BizAssetRepair::getStatus, 1))
        ).orElse(0L));
        repairSummary.setInProgress(Optional.ofNullable(
            assetRepairMapper.selectCount(new LambdaQueryWrapper<BizAssetRepair>().in(BizAssetRepair::getStatus, 3, 4))
        ).orElse(0L));
        repairSummary.setCompleted(Optional.ofNullable(
            assetRepairMapper.selectCount(new LambdaQueryWrapper<BizAssetRepair>().in(BizAssetRepair::getStatus, 5, 6))
        ).orElse(0L));
        dto.setRepairSummary(repairSummary);

        return dto;
    }
}


