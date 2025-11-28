package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 完成维修DTO
 */
@Data
public class CompleteRepairDTO {
    /**
     * 维修结果
     */
    private String repairResult;

    /**
     * 维修费用
     */
    private BigDecimal repairCost;
}

