package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资产申购单表
 */
@Data
@TableName("biz_purchase_request")
public class BizPurchaseRequest {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申购单号
     */
    private String requestNo;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请部门ID
     */
    private Long deptId;

    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 资产分类ID
     */
    private Long categoryId;

    /**
     * 申购数量
     */
    private Integer quantity;

    /**
     * 规格要求
     */
    private String specification;

    /**
     * 申购用途
     */
    private String purpose;

    /**
     * 预估价格
     */
    private BigDecimal estimatedPrice;

    /**
     * 状态：0-待审批，1-已通过，2-已拒绝，3-已采购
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
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

