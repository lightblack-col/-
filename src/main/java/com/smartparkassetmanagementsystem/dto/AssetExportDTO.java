package com.smartparkassetmanagementsystem.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资产导出DTO
 */
@Data
public class AssetExportDTO {
    @ExcelProperty("资产编号")
    private String assetCode;

    @ExcelProperty("资产名称")
    private String assetName;

    @ExcelProperty("分类")
    private String categoryName;

    @ExcelProperty("部门")
    private String deptName;

    @ExcelProperty("责任人")
    private String userName;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("购买日期")
    private LocalDate purchaseDate;

    @ExcelProperty("价格")
    private BigDecimal price;

    @ExcelProperty("存放位置")
    private String location;
}

