package com.swaglabs.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;

/**
 * ExcelUtils - reads an Excel sheet into a 2-D Object array so it can be
 * returned directly from a TestNG @DataProvider (data-driven testing).
 */
public final class ExcelUtils {

    private ExcelUtils() { }

    /**
     * Reads all data rows (skipping the header row) from the given sheet.
     * Every cell is returned as a String.
     */
    public static Object[][] readSheet(String filePath, String sheetName) {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook wb = new XSSFWorkbook(fis)) {

            Sheet sheet = wb.getSheet(sheetName);
            int rows = sheet.getLastRowNum();                       // excludes header
            int cols = sheet.getRow(0).getLastCellNum();
            Object[][] data = new Object[rows][cols];
            DataFormatter fmt = new DataFormatter();

            for (int r = 1; r <= rows; r++) {
                for (int c = 0; c < cols; c++) {
                    data[r - 1][c] = fmt.formatCellValue(sheet.getRow(r).getCell(c));
                }
            }
            return data;
        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel: " + filePath, e);
        }
    }
}
