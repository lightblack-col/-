package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 晋升申请展示DTO
 */
@Data
public class PromotionDTO {
    private Long id;
    private String requestNo;
    private Long applicantUserId;
    private String applicantName;
    private String applicantDeptName;
    private String currentGrade;
    private String targetGrade;
    private String reason;
    private Integer status;
    private Integer approveVotes;
    private Integer rejectVotes;
    private Integer requiredVotes;
    private LocalDateTime submitTime;
    private LocalDateTime decideTime;
    private Boolean voted;
    private Boolean canVote;
    private List<VoteRecord> votes;

    @Data
    public static class VoteRecord {
        private Long voterUserId;
        private String voterName;
        private String voterGrade;
        private Boolean approve;
        private String remark;
        private LocalDateTime voteTime;
    }
}

