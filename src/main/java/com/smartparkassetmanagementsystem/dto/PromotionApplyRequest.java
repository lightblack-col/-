package com.smartparkassetmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 晋升申请请求
 */
@Data
public class PromotionApplyRequest {

    /**
     * 目标职级编码（如A3）
     */
    @NotBlank(message = "目标职级不能为空")
    private String targetGrade;

    /**
     * 晋升理由
     */
    @NotBlank(message = "请填写晋升理由")
    @Size(max = 2000, message = "晋升理由不能超过2000字符")
    private String reason;
}

