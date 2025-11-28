package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.SysLog;
import com.smartparkassetmanagementsystem.mapper.SysLogMapper;
import com.smartparkassetmanagementsystem.service.SysLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 系统操作日志服务实现
 */
@Service
public class SysLogServiceImpl implements SysLogService {

    private final SysLogMapper sysLogMapper;

    public SysLogServiceImpl(SysLogMapper sysLogMapper) {
        this.sysLogMapper = sysLogMapper;
    }

    @Override
    public Page<SysLog> getLogPage(Integer pageNum,
                                   Integer pageSize,
                                   String username,
                                   Integer status,
                                   String operation,
                                   LocalDateTime beginTime,
                                   LocalDateTime endTime) {
        Page<SysLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(username)) {
            wrapper.like(SysLog::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(SysLog::getStatus, status);
        }
        if (StringUtils.hasText(operation)) {
            wrapper.like(SysLog::getOperation, operation);
        }
        if (beginTime != null) {
            wrapper.ge(SysLog::getCreateTime, beginTime);
        }
        if (endTime != null) {
            wrapper.le(SysLog::getCreateTime, endTime);
        }

        wrapper.orderByDesc(SysLog::getCreateTime);
        return sysLogMapper.selectPage(page, wrapper);
    }
}

