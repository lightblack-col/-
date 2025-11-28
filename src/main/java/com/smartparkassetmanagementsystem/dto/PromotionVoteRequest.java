package com.smartparkassetmanagementsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 晋升投票请求
 */
@Data
public class PromotionVoteRequest {

    /**
     * 投票结果：true-同意 false-拒绝
     */
    @NotNull(message = "请选择投票结果")
    private Boolean approve;

    /**
     * 投票意见
     */
    @Size(max = 500, message = "意见不能超过500字符")
    private String remark;
}

