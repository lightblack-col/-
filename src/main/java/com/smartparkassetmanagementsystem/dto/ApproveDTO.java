package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

/**
 * 审批DTO
 */
@Data
public class ApproveDTO {
    /**
     * 是否批准
     */
    private Boolean approved;

    /**
     * 审批意见
     */
    private String remark;
}

