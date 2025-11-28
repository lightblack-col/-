package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 投诉展示DTO
 */
@Data
public class ComplaintDTO {
    private Long id;
    private String complaintNo;
    private String title;
    private String content;
    private String attachments;
    private Integer priority;
    private Integer status;
    private Long applicantUserId;
    private String applicantName;
    private String applicantDeptName;
    private Long handlerUserId;
    private String handlerName;
    private String handleResult;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime handleTime;
}

