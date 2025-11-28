package com.smartparkassetmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.entity.BizBooking;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约管理服务接口
 */
public interface BookingService {
    /**
     * 创建预约
     */
    void createBooking(BizBooking booking);

    /**
     * 取消预约
     */
    void cancelBooking(Long id);

    /**
     * 查询预约列表
     */
    Page<BizBooking> getBookingPage(Integer pageNum, Integer pageSize, Long assetId, Long userId);

    /**
     * 检查时间段是否可用
     */
    boolean isTimeSlotAvailable(Long assetId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据时间范围获取预约列表
     */
    List<BizBooking> getBookingsBetween(LocalDateTime startTime, LocalDateTime endTime);
}

