package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

/**
 * 职位保存请求
 */
@Data
public class PositionSaveRequest {
    private Long id;
    private String positionName;
    private String gradeCode;
    private Integer gradeOrder;
    private String description;
    private String responsibility;
    private String defaultRouter;
    private String featureFlags;
}

