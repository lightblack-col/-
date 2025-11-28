package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 待办分组
 */
@Data
public class TodoGroupDTO {

    /**
     * 分组键
     */
    private String key;

    /**
     * 分组名称
     */
    private String name;

    /**
     * 待处理数量
     */
    private long count;

    /**
     * 默认跳转路由
     */
    private String route;

    /**
     * 待办条目列表
     */
    private List<TodoItemDTO> items = new ArrayList<>();
}

