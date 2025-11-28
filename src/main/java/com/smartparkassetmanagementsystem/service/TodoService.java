package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.TodoSummaryDTO;

/**
 * 待办中心服务
 */
public interface TodoService {

    /**
     * 获取当前用户的待办汇总
     */
    TodoSummaryDTO getTodoSummary();
}

