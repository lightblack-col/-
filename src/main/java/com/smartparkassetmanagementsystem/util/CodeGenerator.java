package com.smartparkassetmanagementsystem.util;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 单号生成器
 */
@Component
public class CodeGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 生成申购单号：CG+年月日+序号（3位）
     */
    public String generatePurchaseRequestNo(Integer sequence) {
        String date = LocalDate.now().format(DATE_FORMATTER);
        return String.format("CG%s%03d", date, sequence);
    }

    /**
     * 生成领用单号：LY+年月日+序号（3位）
     */
    public String generateBorrowNo(Integer sequence) {
        String date = LocalDate.now().format(DATE_FORMATTER);
        return String.format("LY%s%03d", date, sequence);
    }

    /**
     * 生成维修单号：WX+年月日+序号（3位）
     */
    public String generateRepairNo(Integer sequence) {
        String date = LocalDate.now().format(DATE_FORMATTER);
        return String.format("WX%s%03d", date, sequence);
    }

    /**
     * 生成报废单号：BF+年月日+序号（3位）
     */
    public String generateScrapNo(Integer sequence) {
        String date = LocalDate.now().format(DATE_FORMATTER);
        return String.format("BF%s%03d", date, sequence);
    }

    /**
     * 生成预约单号：YY+年月日+序号（3位）
     */
    public String generateBookingNo(Integer sequence) {
        String date = LocalDate.now().format(DATE_FORMATTER);
        return String.format("YY%s%03d", date, sequence);
    }
}

