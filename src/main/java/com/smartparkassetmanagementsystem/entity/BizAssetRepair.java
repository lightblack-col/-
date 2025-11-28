package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资产维修表
 */
@Data
@TableName("biz_asset_repair")
public class BizAssetRepair {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 维修单号
     */
    private String repairNo;

    /**
     * 资产ID
     */
    private Long assetId;

    /**
     * 报修人ID
     */
    private Long reporterId;

    /**
     * 报修部门ID
     */
    private Long deptId;

    /**
     * 故障描述
     */
    private String faultDescription;

    /**
     * 故障图片
     */
    private String faultImage;

    /**
     * 状态：0-待审批，1-已通过，2-已拒绝，3-已派单，4-维修中，5-已完成，6-已确认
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
     * 维修人员ID
     */
    private Long assigneeId;

    /**
     * 派单时间
     */
    private LocalDateTime assignTime;

    /**
     * 维修费用
     */
    private BigDecimal repairCost;

    /**
     * 维修结果
     */
    private String repairResult;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

