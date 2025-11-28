package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产报废表
 */
@Data
@TableName("biz_asset_scrap")
public class BizAssetScrap {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 报废单号
     */
    private String scrapNo;

    /**
     * 资产ID
     */
    private Long assetId;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请部门ID
     */
    private Long deptId;

    /**
     * 报废原因
     */
    private String scrapReason;

    /**
     * 资产残值
     */
    private BigDecimal estimatedValue;

    /**
     * 状态：0-待审批，1-已通过，2-已拒绝，3-已报废
     */
    private Integer status;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批时间
     */
    private LocalDateTime approveTime;

    /**
     * 审批意见
     */
    private String approveRemark;

    /**
     * 报废日期
     */
    private LocalDate scrapDate;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

