package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 资产台账信息
 */
@Data
public class AssetLedgerDTO {
    private Long assetId;
    private String assetName;
    private String assetCode;
    private String categoryName;
    private String deptName;
    private String statusLabel;
    private LocalDate purchaseDate;
    private BigDecimal price;
    private Integer warrantyPeriod;
    private String location;
    private Integer totalBorrowCount;
    private Integer totalRepairCount;
    private Integer totalScrapCount;
    private LocalDateTime lastBorrowTime;
    private LocalDateTime lastRepairTime;
    private LocalDateTime lastScrapTime;
    private List<AssetLedgerHistoryItemDTO> history;
}

