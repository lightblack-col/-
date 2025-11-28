package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

/**
 * 仪表盘预约热度 DTO
 */
@Data
public class DashboardBookingHotDTO {

    /** 资源ID */
    private Long assetId;

    /** 资源名称 */
    private String assetName;

    /** 预约次数 */
    private Long count;
}

