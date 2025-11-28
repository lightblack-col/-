package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 职位体系
 */
@Data
@TableName("sys_position")
public class SysPosition {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 职位名称
     */
    private String positionName;

    /**
     * 职级编码（A1-A9）
     */
    private String gradeCode;

    /**
     * 职级排序
     */
    private Integer gradeOrder;

    /**
     * 职位描述
     */
    private String description;

    /**
     * 岗位职责
     */
    private String responsibility;

    /**
     * 默认首页路由
     */
    private String defaultRouter;

    /**
     * 功能开关（JSON预留）
     */
    private String featureFlags;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

