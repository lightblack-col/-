package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.entity.BizBooking;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.mapper.BizBookingMapper;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.service.BookingService;
import com.smartparkassetmanagementsystem.util.CodeGenerator;
import com.smartparkassetmanagementsystem.util.RedisLockUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 预约管理服务实现
 */
@Slf4j
@Service
public class BookingServiceImpl implements BookingService {

    private final BizBookingMapper bookingMapper;
    private final SysAssetMapper assetMapper;
    private final RedisLockUtil redisLockUtil;
    private final CodeGenerator codeGenerator;

    public BookingServiceImpl(BizBookingMapper bookingMapper, SysAssetMapper assetMapper,
                             RedisLockUtil redisLockUtil, CodeGenerator codeGenerator) {
        this.bookingMapper = bookingMapper;
        this.assetMapper = assetMapper;
        this.redisLockUtil = redisLockUtil;
        this.codeGenerator = codeGenerator;
    }

    @Override
    @Transactional
    public void createBooking(BizBooking booking) {
        // 验证资产是否存在且可预约
        SysAsset asset = assetMapper.selectById(booking.getAssetId());
        if (asset == null) {
            throw new BusinessException(1003, "资产不存在");
        }
        if (asset.getIsBookable() == 0) {
            throw new BusinessException(1004, "该资产不可预约");
        }
        if (asset.getStatus() == 2) {
            throw new BusinessException(1004, "维修中的资产不可预约");
        }

        // 验证预约时间规则
        validateBookingTime(booking.getStartTime(), booking.getEndTime());

        // 使用Redis分布式锁确保并发安全
        String lockKey = redisLockUtil.generateLockKey("booking", booking.getAssetId(), booking.getStartTime());
        String lockValue = "booking_" + System.currentTimeMillis();
        boolean locked = false;

        try {
            locked = redisLockUtil.tryLock(lockKey, lockValue, 10);
            if (!locked) {
                log.warn("未获取到预约锁，继续执行安全校验，assetId={}, startTime={}", booking.getAssetId(), booking.getStartTime());
            }

            // 检查时间段是否可用
            if (!isTimeSlotAvailable(booking.getAssetId(), booking.getStartTime(), booking.getEndTime())) {
                throw new BusinessException(1005, "预约时间冲突");
            }

            // 生成预约单号
            Integer sequence = getTodayBookingSequence();
            booking.setBookingNo(codeGenerator.generateBookingNo(sequence));

            // 设置预约人
            booking.setUserId(UserContext.getCurrentUserId());
            booking.setStatus(1); // 已预约

            bookingMapper.insert(booking);
        } finally {
            if (locked) {
                redisLockUtil.releaseLock(lockKey, lockValue);
            }
        }
    }

    @Override
    @Transactional
    public void cancelBooking(Long id) {
        BizBooking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException(404, "预约不存在");
        }

        // 检查是否是当前用户的预约
        if (!booking.getUserId().equals(UserContext.getCurrentUserId())) {
            throw new BusinessException(403, "无权限取消该预约");
        }

        // 检查是否可以取消（提前1小时）
        if (booking.getStartTime().minusHours(1).isBefore(LocalDateTime.now())) {
            throw new BusinessException(1004, "预约开始时间前1小时内不能取消");
        }

        booking.setStatus(2); // 已取消
        bookingMapper.updateById(booking);
    }

    @Override
    public Page<BizBooking> getBookingPage(Integer pageNum, Integer pageSize, Long assetId, Long userId) {
        Page<BizBooking> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BizBooking> wrapper = new LambdaQueryWrapper<>();
        
        if (assetId != null) {
            wrapper.eq(BizBooking::getAssetId, assetId);
        }
        if (userId != null) {
            wrapper.eq(BizBooking::getUserId, userId);
        }
        
        wrapper.orderByDesc(BizBooking::getCreateTime);
        return bookingMapper.selectPage(page, wrapper);
    }

    @Override
    public boolean isTimeSlotAvailable(Long assetId, LocalDateTime startTime, LocalDateTime endTime) {
        int count = bookingMapper.countConflictingBookings(assetId, startTime, endTime);
        return count == 0;
    }

    @Override
    public List<BizBooking> getBookingsBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return bookingMapper.selectBookingsBetween(startTime, endTime);
    }

    /**
     * 验证预约时间规则
     */
    private void validateBookingTime(LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime now = LocalDateTime.now();

        // 预约开始时间必须大于当前时间
        if (startTime.isBefore(now)) {
            throw new BusinessException(1004, "预约开始时间必须大于当前时间");
        }

        // 预约结束时间必须大于开始时间
        if (endTime.isBefore(startTime) || endTime.isEqual(startTime)) {
            throw new BusinessException(1004, "预约结束时间必须大于开始时间");
        }

        // 最长可提前30天预约
        if (startTime.isAfter(now.plusDays(30))) {
            throw new BusinessException(1004, "最长可提前30天预约");
        }

        // 单次预约时长不超过8小时
        long hours = ChronoUnit.HOURS.between(startTime, endTime);
        if (hours > 8) {
            throw new BusinessException(1004, "单次预约时长不超过8小时");
        }

        // 每天同一用户最多预约3个时段
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        LambdaQueryWrapper<BizBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizBooking::getUserId, UserContext.getCurrentUserId());
        wrapper.eq(BizBooking::getStatus, 1);
        wrapper.between(BizBooking::getStartTime, todayStart, todayEnd);
        long todayBookingCount = bookingMapper.selectCount(wrapper);
        if (todayBookingCount >= 3) {
            throw new BusinessException(1006, "每天最多预约3个时段");
        }
    }

    /**
     * 获取今日预约序号
     */
    private Integer getTodayBookingSequence() {
        LambdaQueryWrapper<BizBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("DATE(create_time) = CURDATE()");
        long count = bookingMapper.selectCount(wrapper);
        return (int) (count + 1);
    }
}

