package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 职位权限模板
 */
@Data
@TableName("sys_position_permission")
public class SysPositionPermission {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 职位ID
     */
    private Long positionId;

    /**
     * 权限编码
     */
    private String permissionCode;

    /**
     * 权限范围（SELF / DEPT / GLOBAL）
     */
    private String scope;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

