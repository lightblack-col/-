package com.smartparkassetmanagementsystem.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资产导入DTO
 */
@Data
public class AssetImportDTO {
    @ExcelProperty("资产名称")
    private String assetName;

    @ExcelProperty("资产编号")
    private String assetCode;

    @ExcelProperty("分类名称")
    private String categoryName;

    @ExcelProperty("部门名称")
    private String deptName;

    @ExcelProperty("责任人用户名")
    private String userName;

    @ExcelProperty("型号")
    private String model;

    @ExcelProperty("规格说明")
    private String specification;

    @ExcelProperty("购买日期")
    private LocalDate purchaseDate;

    @ExcelProperty("价格")
    private BigDecimal price;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("存放位置")
    private String location;
}

