package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 审批操作请求
 */
@Data
public class ApprovalActionRequest {
    /**
     * 模块类型
     */
    @NotBlank(message = "模块类型不能为空")
    private String moduleType;

    /**
     * 业务ID
     */
    @NotNull(message = "业务ID不能为空")
    private Long businessId;

    /**
     * 是否通过
     */
    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    /**
     * 审批意见
     */
    private String remark;
}

