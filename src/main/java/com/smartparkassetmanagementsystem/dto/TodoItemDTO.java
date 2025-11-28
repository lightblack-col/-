package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 待办事项条目
 */
@Data
public class TodoItemDTO {

    /**
     * 业务ID
     */
    private Long id;

    /**
     * 待办类型（purchase、borrow、repair 等）
     */
    private String type;

    /**
     * 标题
     */
    private String title;

    /**
     * 描述
     */
    private String description;

    /**
     * 状态标签
     */
    private String statusLabel;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 对应前端跳转路由
     */
    private String route;
}

