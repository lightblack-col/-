package com.smartparkassetmanagementsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartparkassetmanagementsystem.entity.BizBooking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约Mapper接口
 */
@Mapper
public interface BizBookingMapper extends BaseMapper<BizBooking> {
    
    /**
     * 统计冲突的预约数量
     */
    int countConflictingBookings(@Param("assetId") Long assetId, 
                                   @Param("startTime") LocalDateTime startTime, 
                                   @Param("endTime") LocalDateTime endTime);

    /**
     * 根据时间范围查询预约数据
     */
    List<BizBooking> selectBookingsBetween(@Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime);
}

