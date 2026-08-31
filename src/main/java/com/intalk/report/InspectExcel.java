package com.intalk.report;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;

public class InspectExcel {
    public static void main(String[] args) {
        File f = new File("/home/turbo/Documents/intalk/TestExecutionResults.xlsx");
        if (!f.exists()) return;
        System.out.println("=== FILE: " + f.getAbsolutePath() + " ===");
        try (FileInputStream fis = new FileInputStream(f);
             Workbook wb = new XSSFWorkbook(fis)) {
            for (int i = 0; i < wb.getNumberOfSheets(); i++) {
                Sheet sheet = wb.getSheetAt(i);
                System.out.println("   Sheet: '" + sheet.getSheetName() + "' | Total Rows: " + (sheet.getLastRowNum() + 1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
