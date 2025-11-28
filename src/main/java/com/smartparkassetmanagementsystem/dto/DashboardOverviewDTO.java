package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 仪表盘总览数据 DTO
 */
@Data
public class DashboardOverviewDTO {

    /** 资产总数 */
    private Long totalAssets;

    /** 在用资产数量 */
    private Long inUseAssets;

    /** 闲置资产数量 */
    private Long idleAssets;

    /** 维修中资产数量 */
    private Long repairingAssets;

    /** 资产状态分布 */
    private List<DashboardStatusDTO> statusDistribution;

    /** 资产分类分布 */
    private List<DashboardCategoryDTO> categoryDistribution;

    /** x轴月份 */
    private List<String> months;

    /** 采购费用趋势 */
    private List<BigDecimal> purchaseCostTrend;

    /** 维修费用趋势 */
    private List<BigDecimal> repairCostTrend;

    /** 热门预约资源 TOP */
    private List<DashboardBookingHotDTO> bookingHotList;

    /** 维修任务统计 */
    private DashboardRepairSummaryDTO repairSummary;
}


