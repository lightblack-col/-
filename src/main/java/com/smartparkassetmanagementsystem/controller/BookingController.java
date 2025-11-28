package com.smartparkassetmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.PageResult;
import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.BizBooking;
import com.smartparkassetmanagementsystem.service.BookingService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约管理控制器
 */
@RestController
@RequestMapping("/api/booking")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * 创建预约
     */
    @PostMapping
    @PreAuthorize("hasAuthority('booking:add')")
    public Result<?> createBooking(@RequestBody BizBooking booking) {
        bookingService.createBooking(booking);
        return Result.success("预约成功");
    }

    /**
     * 取消预约
     */
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('booking:cancel')")
    public Result<?> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return Result.success("取消预约成功");
    }

    /**
     * 查询预约列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('booking:list')")
    public Result<PageResult<BizBooking>> getBookingList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long assetId,
            @RequestParam(required = false) Long userId) {
        Page<BizBooking> page = bookingService.getBookingPage(pageNum, pageSize, assetId, userId);
        PageResult<BizBooking> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    /**
     * 查询我的预约
     */
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('booking:my')")
    public Result<PageResult<BizBooking>> getMyBooking(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException(401, "登录状态已过期，请重新登录");
        }
        Page<BizBooking> page = bookingService.getBookingPage(pageNum, pageSize, null, currentUserId);
        PageResult<BizBooking> result = new PageResult<>(
            page.getRecords(),
            page.getTotal(),
            pageNum,
            pageSize
        );
        return Result.success(result);
    }

    /**
     * 获取预约日历数据
     */
    @GetMapping("/calendar")
    @PreAuthorize("hasAuthority('booking:calendar')")
    public Result<List<BizBooking>> getBookingCalendar(@RequestParam String start,
                                                       @RequestParam String end) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atStartOfDay();
        List<BizBooking> bookings = bookingService.getBookingsBetween(startTime, endTime);
        return Result.success(bookings);
    }
}

