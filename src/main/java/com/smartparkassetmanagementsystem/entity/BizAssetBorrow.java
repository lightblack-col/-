package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产领用表
 */
@Data
@TableName("biz_asset_borrow")
public class BizAssetBorrow {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 领用单号
     */
    private String borrowNo;

    /**
     * 资产ID
     */
    private Long assetId;

    /**
     * 领用人ID
     */
    private Long borrowerId;

    /**
     * 领用部门ID
     */
    private Long deptId;

    /**
     * 领用用途
     */
    private String purpose;

    /**
     * 领用日期
     */
    private LocalDate borrowDate;

    /**
     * 预计归还日期
     */
    private LocalDate expectedReturnDate;

    /**
     * 状态：0-待审批，1-已领用，2-已归还，3-已拒绝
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
     * 实际归还日期
     */
    private LocalDate returnDate;

    /**
     * 归还备注
     */
    private String returnRemark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

