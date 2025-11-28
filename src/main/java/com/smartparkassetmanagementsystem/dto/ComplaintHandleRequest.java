package com.smartparkassetmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 投诉处理请求
 */
@Data
public class ComplaintHandleRequest {

    /**
     * 状态：1-处理中 2-已完成 3-已驳回
     */
    @NotNull(message = "处理状态不能为空")
    private Integer status;

    /**
     * 处理意见
     */
    @NotBlank(message = "处理意见不能为空")
    private String result;

    /**
     * 备注
     */
    private String remark;
}

