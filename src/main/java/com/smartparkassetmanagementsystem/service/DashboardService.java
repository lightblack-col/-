package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.DashboardOverviewDTO;

/**
 * 仪表盘统计服务
 */
public interface DashboardService {

    /**
     * 获取仪表盘总览数据
     */
    DashboardOverviewDTO getOverview();
}


