package com.spionsvet.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spionsvet.dto.submission.SubmissionData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Excel 导出工具类
 * <p>
 * 使用 Apache POI 生成 Excel/CSV 采购请求文档
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Component
public class ExcelExporter {

    private static final Logger logger = LoggerFactory.getLogger(ExcelExporter.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ObjectMapper objectMapper;

    public ExcelExporter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 生成 Excel 文件
     *
     * @param submissionData 提交数据
     * @return Excel 文件字节数组
     */
    public byte[] generateExcel(SubmissionData submissionData) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("采购清单");

            // 创建标题样式
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle titleStyle = createTitleStyle(workbook);

            // 创建标题行（合并单元格）
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("采购请求 - " + submissionData.referenceId());
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 5));

            // 提交信息
            Row infoRow = sheet.createRow(1);
            createInfoCell(infoRow, 0, "提交编号：", submissionData.referenceId(), headerStyle);
            createInfoCell(infoRow, 2, "提交名称：", submissionData.name(), headerStyle);
            createInfoCell(infoRow, 4, "提交时间：", submissionData.submittedAt(), headerStyle);

            // 表头
            Row headerRow = sheet.createRow(3);
            String[] headers = {"序号", "产品名称（斯洛伐克语）", "产品名称（中文）", "属性", "数量", "备注", "产品链接"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 数据行
            List<SubmissionData.SubmissionItem> items = submissionData.items();
            for (int i = 0; i < items.size(); i++) {
                SubmissionData.SubmissionItem item = items.get(i);
                Row row = sheet.createRow(4 + i);

                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(item.nameSk());
                row.createCell(2).setCellValue(item.nameCn() != null ? item.nameCn() : "");
                row.createCell(3).setCellValue(formatAttributes(item.selectedAttributes()));
                row.createCell(4).setCellValue(item.quantity());
                row.createCell(5).setCellValue(item.notes() != null ? item.notes() : "");
                row.createCell(6).setCellValue(item.productUrl() != null ? item.productUrl() : "");
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // 写入字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 生成 CSV 文件
     *
     * @param submissionData 提交数据
     * @return CSV 文件字节数组
     */
    public byte[] generateCsv(SubmissionData submissionData) throws IOException {
        StringBuilder csv = new StringBuilder();

        // BOM 头（支持中文）
        csv.append("\uFEFF");

        // 标题行
        csv.append("采购请求 - ").append(submissionData.referenceId()).append("\n\n");

        // 提交信息
        csv.append("提交编号:,").append(submissionData.referenceId()).append("\n");
        csv.append("提交名称:,").append(submissionData.name()).append("\n");
        csv.append("提交时间:,").append(submissionData.submittedAt()).append("\n\n");

        // 表头
        csv.append("序号,产品名称（斯洛伐克语）,产品名称（中文）,属性,数量,备注,产品链接\n");

        // 数据行
        List<SubmissionData.SubmissionItem> items = submissionData.items();
        for (int i = 0; i < items.size(); i++) {
            SubmissionData.SubmissionItem item = items.get(i);
            csv.append(i + 1).append(",");
            csv.append(escapeCSV(item.nameSk())).append(",");
            csv.append(escapeCSV(item.nameCn() != null ? item.nameCn() : "")).append(",");
            csv.append(escapeCSV(formatAttributes(item.selectedAttributes()))).append(",");
            csv.append(item.quantity()).append(",");
            csv.append(escapeCSV(item.notes() != null ? item.notes() : "")).append(",");
            csv.append(escapeCSV(item.productUrl() != null ? item.productUrl() : "")).append("\n");
        }

        return csv.toString().getBytes("UTF-8");
    }

    /**
     * 创建标题样式
     */
    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        style.setFont(font);

        return style;
    }

    /**
     * 创建表头样式
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);

        return style;
    }

    /**
     * 创建信息单元格
     */
    private void createInfoCell(Row row, int column, String label, String value, CellStyle style) {
        Cell labelCell = row.createCell(column);
        labelCell.setCellValue(label);
        labelCell.setCellStyle(style);

        Cell valueCell = row.createCell(column + 1);
        valueCell.setCellValue(value);
    }

    /**
     * 格式化属性
     */
    private String formatAttributes(Object attributes) {
        if (attributes == null) {
            return "";
        }

        if (attributes instanceof String) {
            return (String) attributes;
        }

        try {
            // 尝试解析为 Map
            if (attributes.toString().startsWith("{")) {
                var map = objectMapper.readValue(attributes.toString(), new TypeReference<java.util.Map<String, String>>() {});
                StringBuilder sb = new StringBuilder();
                for (var entry : map.entrySet()) {
                    if (sb.length() > 0) sb.append("; ");
                    sb.append(entry.getKey()).append(": ").append(entry.getValue());
                }
                return sb.toString();
            }
        } catch (Exception e) {
            logger.warn("解析属性失败: {}", attributes, e);
        }

        return attributes.toString();
    }

    /**
     * CSV 转义
     */
    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
