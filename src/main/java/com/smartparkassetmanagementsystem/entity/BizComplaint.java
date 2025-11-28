package com.smartparkassetmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 投诉与建议实体
 */
@Data
@TableName("biz_complaint")
public class BizComplaint {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String complaintNo;

    private String title;

    private String content;

    private String attachments;

    private Integer priority;

    private Integer status;

    private Long applicantUserId;

    private Long applicantDeptId;

    private Long handlerUserId;

    private String handleResult;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private LocalDateTime handleTime;
}

