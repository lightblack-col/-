package com.smartparkassetmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 提交投诉请求
 */
@Data
public class ComplaintSubmitRequest {

    @NotBlank(message = "投诉标题不能为空")
    private String title;

    @NotBlank(message = "投诉内容不能为空")
    private String content;

    /**
     * 附件 JSON（可选）
     */
    private String attachments;

    /**
     * 优先级：1-普通 2-紧急 3-严重
     */
    @NotNull(message = "请选择优先级")
    private Integer priority;
}

