package com.smartparkassetmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.SysLog;

import java.time.LocalDateTime;

/**
 * 系统操作日志服务接口
 */
public interface SysLogService {

    /**
     * 分页查询操作日志
     *
     * @param pageNum   页码
     * @param pageSize  每页数量
     * @param username  操作人用户名
     * @param status    状态（0-失败，1-成功）
     * @param operation 操作名称
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @return 日志分页结果
     */
    Page<SysLog> getLogPage(Integer pageNum,
                            Integer pageSize,
                            String username,
                            Integer status,
                            String operation,
                            LocalDateTime beginTime,
                            LocalDateTime endTime);
}

