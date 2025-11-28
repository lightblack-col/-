package com.smartparkassetmanagementsystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资产台账历史记录
 */
@Data
public class AssetLedgerHistoryItemDTO {
    /**
     * 历史类型：borrow/repair/scrap
     */
    private String type;

    /**
     * 标题
     */
    private String title;

    /**
     * 描述
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime time;

    /**
     * 操作人
     */
    private String operatorName;
}

