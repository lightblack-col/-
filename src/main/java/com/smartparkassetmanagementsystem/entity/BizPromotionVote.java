package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 晋升投票实体
 */
@Data
@TableName("biz_promotion_vote")
public class BizPromotionVote {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long promotionId;

    private Long voterUserId;

    private Integer decision;

    private String remark;

    private LocalDateTime voteTime;
}

