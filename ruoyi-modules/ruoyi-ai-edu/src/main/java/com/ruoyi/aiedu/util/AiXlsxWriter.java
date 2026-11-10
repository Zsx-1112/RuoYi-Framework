package com.ruoyi.aiedu.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.ruoyi.common.core.exception.ServiceException;

/**
 * 轻量 xlsx 生成工具：表头加粗、按列输出。
 *
 * <p>只用 POI 的基础 API，避免为几张运营报表引入整套 Excel 注解模型。</p>
 *
 * @author ruoyi
 */
public final class AiXlsxWriter {

    public static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private static final int COLUMN_WIDTH = 20 * 256;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AiXlsxWriter() {
    }

    /**
     * 生成单 sheet 的 xlsx 字节流。
     *
     * @param sheetName sheet 名称
     * @param headers   表头
     * @param rows      数据行，元素按表头顺序排列
     * @return xlsx 内容
     */
    public static byte[] write(String sheetName, List<String> headers, List<List<Object>> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(sheetName);
            CellStyle headStyle = workbook.createCellStyle();
            Font bold = workbook.createFont();
            bold.setBold(true);
            headStyle.setFont(bold);

            Row headRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headStyle);
                sheet.setColumnWidth(i, COLUMN_WIDTH);
            }
            int rowIndex = 1;
            for (List<Object> values : rows) {
                Row row = sheet.createRow(rowIndex++);
                for (int i = 0; i < values.size(); i++) {
                    writeCell(row.createCell(i), values.get(i));
                }
            }
            sheet.createFreezePane(0, 1);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new ServiceException("导出文件生成失败");
        }
    }

    private static void writeCell(Cell cell, Object value) {
        if (value == null) {
            cell.setBlank();
            return;
        }
        if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
            return;
        }
        cell.setCellValue(text(value));
    }

    private static String text(Object value) {
        if (value instanceof LocalDate date) {
            return date.toString();
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime.format(DATE_TIME);
        }
        if (value instanceof Date date) {
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
        }
        return String.valueOf(value);
    }
}
