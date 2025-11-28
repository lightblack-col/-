package com.smartparkassetmanagementsystem.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Excel工具类
 */
@Slf4j
@Component
public class ExcelUtil {

    /**
     * 导出Excel
     */
    public static <T> void exportExcel(HttpServletResponse response, List<T> data, Class<T> clazz, String fileName) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            
            // 防止中文乱码
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");

            EasyExcel.write(response.getOutputStream(), clazz)
                    .sheet("Sheet1")
                    .doWrite(data);
        } catch (IOException e) {
            log.error("导出Excel失败", e);
            throw new BusinessException(500, "导出Excel失败：" + e.getMessage());
        }
    }

    /**
     * 读取Excel
     */
    public static <T> List<T> readExcel(InputStream inputStream, Class<T> clazz) {
        try {
            return EasyExcel.read(inputStream)
                    .head(clazz)
                    .sheet()
                    .doReadSync();
        } catch (Exception e) {
            log.error("读取Excel失败", e);
            throw new BusinessException(500, "读取Excel失败：" + e.getMessage());
        }
    }
}

