package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产表
 */
@Data
@TableName("sys_asset")
public class SysAsset {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 资产编号
     */
    private String assetCode;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 当前责任人ID
     */
    private Long userId;

    /**
     * 规格说明
     */
    private String specification;

    /**
     * 型号
     */
    private String model;

    /**
     * 采购日期
     */
    private LocalDate purchaseDate;

    /**
     * 采购价格
     */
    private BigDecimal price;

    /**
     * 状态：0-闲置，1-在用，2-维修中，3-报废
     */
    private Integer status;

    /**
     * 存放位置
     */
    private String location;

    /**
     * 是否可预约：0-否，1-是
     */
    private Integer isBookable;

    /**
     * 保修期（月）
     */
    private Integer warrantyPeriod;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

