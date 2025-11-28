package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.TodoSummaryDTO;
import com.smartparkassetmanagementsystem.service.TodoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 待办中心控制器
 */
@RestController
@RequestMapping("/api/todo")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    /**
     * 获取待办汇总
     */
    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated()")
    public Result<TodoSummaryDTO> getTodoSummary() {
        return Result.success(todoService.getTodoSummary());
    }
}

