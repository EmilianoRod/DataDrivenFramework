package com.w2a.utilities;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ExcelReader {

    private Workbook workbook;
    private Sheet sheet;

    public ExcelReader(String excelPath) {
        try (FileInputStream fis = new FileInputStream(excelPath)) {
            workbook = new XSSFWorkbook(fis);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load Excel file: " + excelPath, e);
        }
    }

    // =========================
    // Public API
    // =========================

    public String getCellData(String sheetName, String columnName, int rowNum) {
        sheet = workbook.getSheet(sheetName);
        if (sheet == null || rowNum <= 0) return "";

        Row headerRow = sheet.getRow(0);
        Row dataRow = sheet.getRow(rowNum);
        if (headerRow == null || dataRow == null) return "";

        int colIndex = -1;
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell != null && cell.getStringCellValue().trim().equalsIgnoreCase(columnName)) {
                colIndex = i;
                break;
            }
        }

        if (colIndex == -1) return "";

        return getCellValueAsString(dataRow.getCell(colIndex));
    }

    public Map<String, String> getRowData(String sheetName, int rowNum) {
        sheet = workbook.getSheet(sheetName);
        Map<String, String> data = new HashMap<>();
        if (sheet == null || rowNum <= 0) return data;

        Row headerRow = sheet.getRow(0);
        Row dataRow = sheet.getRow(rowNum);
        if (headerRow == null || dataRow == null) return data;

        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            String key = headerRow.getCell(i).getStringCellValue();
            String value = getCellValueAsString(dataRow.getCell(i));
            data.put(key, value);
        }

        return data;
    }

    // =========================
    // PRIVATE helper (THIS is the method IntelliJ says is missing)
    // =========================

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                }
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
            default:
                return "";
        }
    }

    public int getRowCount(String sheetName) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) return 0;
        return sheet.getLastRowNum() + 1; // total rows including header
    }

    public int getColumnCount(String sheetName) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) return 0;

        Row headerRow = sheet.getRow(0);
        if (headerRow == null) return 0;

        return headerRow.getLastCellNum();
    }

    public String getCellData(String sheetName, int colNum, int rowNum) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null || rowNum <= 0) return "";

        Row row = sheet.getRow(rowNum - 1); // rowNum is 1-based in your DP
        if (row == null) return "";

        Cell cell = row.getCell(colNum);
        return getCellValueAsString(cell);
    }

}
