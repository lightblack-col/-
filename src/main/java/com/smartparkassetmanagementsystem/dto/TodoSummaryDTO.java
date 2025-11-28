package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 待办中心汇总
 */
@Data
public class TodoSummaryDTO {

    /**
     * 待办总数
     */
    private long total;

    /**
     * 分组列表
     */
    private List<TodoGroupDTO> groups = new ArrayList<>();
}

