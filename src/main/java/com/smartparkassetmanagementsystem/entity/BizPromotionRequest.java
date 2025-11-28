package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 晋升申请实体
 */
@Data
@TableName("biz_promotion_request")
public class BizPromotionRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String requestNo;

    private Long applicantUserId;

    private String currentGrade;

    private String targetGrade;

    private String reason;

    private Integer status;

    private Integer approveVotes;

    private Integer rejectVotes;

    private Integer requiredVotes;

    private LocalDateTime submitTime;

    private LocalDateTime decideTime;
}

