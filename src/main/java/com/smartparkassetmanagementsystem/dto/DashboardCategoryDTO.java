package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

/**
 * 仪表盘分类分布 DTO
 */
@Data
public class DashboardCategoryDTO {
    private Long categoryId;
    private String categoryName;
    private Long count;
}


