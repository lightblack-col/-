package com.smartparkassetmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.PageResult;
import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.entity.SysLog;
import com.smartparkassetmanagementsystem.service.SysLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 系统操作日志控制器
 */
@RestController
@RequestMapping("/api/system/log")
public class SystemLogController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SysLogService sysLogService;

    public SystemLogController(SysLogService sysLogService) {
        this.sysLogService = sysLogService;
    }

    /**
     * 分页查询日志
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:log:list')")
    public Result<PageResult<SysLog>> getLogList(@RequestParam(defaultValue = "1") Integer pageNum,
                                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                                 @RequestParam(required = false) String username,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String operation,
                                                 @RequestParam(required = false) String beginTime,
                                                 @RequestParam(required = false) String endTime) {
        LocalDateTime begin = parseDateTime(beginTime);
        LocalDateTime end = parseDateTime(endTime);
        Page<SysLog> page = sysLogService.getLogPage(pageNum, pageSize, username, status, operation, begin, end);
        PageResult<SysLog> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(value, DATE_TIME_FORMATTER);
    }
}

