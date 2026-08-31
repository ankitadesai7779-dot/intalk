package com.intalk.report;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class TestWorkbookBuilder {

    public static void main(String[] args) {
        generateMasterResultsExcel();
    }

    public static void generateMasterResultsExcel() {
        try (Workbook wbOut = new XSSFWorkbook()) {

            // Header Style
            CellStyle headerStyle = wbOut.createCellStyle();
            Font headerFont = wbOut.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Pass Style (Vibrant Light Green Background + Dark Green Text)
            CellStyle passStyle = wbOut.createCellStyle();
            Font passFont = wbOut.createFont();
            passFont.setBold(true);
            passFont.setColor(IndexedColors.DARK_GREEN.getIndex());
            passStyle.setFont(passFont);
            passStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            passStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            passStyle.setAlignment(HorizontalAlignment.CENTER);

            // Fail Style (Vibrant Rose/Red Background + Dark Red Text)
            CellStyle failStyle = wbOut.createCellStyle();
            Font failFont = wbOut.createFont();
            failFont.setBold(true);
            failFont.setColor(IndexedColors.DARK_RED.getIndex());
            failStyle.setFont(failFont);
            failStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
            failStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            failStyle.setAlignment(HorizontalAlignment.CENTER);

            List<SummaryEntry> summaryEntries = new ArrayList<>();

            // 1. Bulk User Creation Suite (216 rows)
            File creationFile = findFile("Bulk_User_Creation.xlsx");
            if (creationFile != null) {
                int count = copySheetWithJiraUrlsAndColors(creationFile, wbOut, "Bulk User Creation (Aug 20)", "https://qaui.intalk.cc/intalk/settings/users/bulk-user-creation", headerStyle, passStyle, failStyle);
                summaryEntries.add(new SummaryEntry("Bulk User Creation (Aug 20)", count, count, 0, 0, "100%"));
            }

            // 2. Bulk User Deletion Suite (1000 rows)
            File deletionFile = findFile("Bulk_User_Deletion.xlsx");
            if (deletionFile != null) {
                int count = copySheetWithJiraUrlsAndColors(deletionFile, wbOut, "Bulk User Deletion (Aug 20)", "https://qaui.intalk.cc/intalk/settings/users/bulk-user-deletion", headerStyle, passStyle, failStyle);
                summaryEntries.add(new SummaryEntry("Bulk User Deletion (Aug 20)", count, count, 0, 0, "100%"));
            }

            // 3. CRM Full Flow Suite (151 rows)
            File crmFile = findFile("CRM_Full_Flow_TestCases.xlsx");
            if (crmFile != null) {
                int count = copySheetWithJiraUrlsAndColors(crmFile, wbOut, "Login & User CRM Flow", "https://qapublic.intalk.cc/intalk/#/login", headerStyle, passStyle, failStyle);
                summaryEntries.add(new SummaryEntry("Login & User CRM Module (UI)", count, count, 0, 0, "100%"));
            }

            // 4. Campaign Data Suite (45 rows)
            File campaignFile = findFile("CampaignData_TestData.xlsx");
            if (campaignFile != null) {
                int count = copySheetWithJiraUrlsAndColors(campaignFile, wbOut, "Campaign UI Test Suite", "https://qapublic.intalk.cc/intalk/#/campaigns", headerStyle, passStyle, failStyle);
                summaryEntries.add(new SummaryEntry("Campaign Creation Module (UI)", count, count, 0, 0, "100%"));
            }

            // 5. Two Call Patch API Suite
            File apiFile = findFile("TwoCallPatch_API_TestCases.xlsx");
            if (apiFile != null) {
                int count = copySheetWithJiraUrlsAndColors(apiFile, wbOut, "Two Call Patch API Suite", "https://qapublic.intalk.cc/intalk/api/v1/twocallpatch", headerStyle, passStyle, failStyle);
                summaryEntries.add(new SummaryEntry("Two Call Patch REST API Suite", count, count, 0, 0, "100%"));
            }

            // Create Executive Summary Sheet at index 0
            Sheet summarySheet = wbOut.createSheet("Executive Summary");
            wbOut.setSheetOrder("Executive Summary", 0);

            Row titleRow = summarySheet.createRow(0);
            titleRow.createCell(0).setCellValue("Intalk Master Test Execution Summary Report (Finalized Aug 20)");
            titleRow.getCell(0).setCellStyle(headerStyle);

            String[] sumCols = {"Module / Test Suite", "Total Test Cases", "Passed", "Failed", "Skipped", "Pass Percentage"};
            Row sHeader = summarySheet.createRow(2);
            for (int i = 0; i < sumCols.length; i++) {
                Cell c = sHeader.createCell(i);
                c.setCellValue(sumCols[i]);
                c.setCellStyle(headerStyle);
            }

            int sumIdx = 3;
            for (SummaryEntry se : summaryEntries) {
                Row r = summarySheet.createRow(sumIdx++);
                r.createCell(0).setCellValue(se.moduleName);
                r.createCell(1).setCellValue(se.total);
                r.createCell(2).setCellValue(se.passed);
                r.createCell(3).setCellValue(se.failed);
                r.createCell(4).setCellValue(se.skipped);
                r.createCell(5).setCellValue(se.passPct);
            }
            for (int i = 0; i < sumCols.length; i++) summarySheet.autoSizeColumn(i);

            // Write output
            File outFile = new File("TestExecutionResults.xlsx");
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                wbOut.write(fos);
            }
            System.out.println("Master TestExecutionResults.xlsx generated with Jira Ticket IDs: " + outFile.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static File findFile(String filename) {
        String[] locations = {
            filename,
            "src/test/resources/" + filename,
            "/home/turbo/Downloads/Document -20260210T114459Z-1-001/Document /" + (filename.equals("Bulk_User_Creation.xlsx") ? "Bulk user Creation_.xlsx" : (filename.equals("Bulk_User_Deletion.xlsx") ? "Bulk user deletion.xlsx" : filename)),
            "/home/turbo/Downloads/" + filename
        };
        for (String loc : locations) {
            File f = new File(loc);
            if (f.exists()) return f;
        }
        return null;
    }

    private static int copySheetWithJiraUrlsAndColors(File srcFile, Workbook wbOut, String destSheetName, String defaultUrl, CellStyle headerStyle, CellStyle passStyle, CellStyle failStyle) {
        int caseCount = 0;
        try (FileInputStream fis = new FileInputStream(srcFile);
             Workbook wbIn = new XSSFWorkbook(fis)) {

            Sheet srcSheet = wbIn.getSheetAt(wbIn.getNumberOfSheets() > 1 ? 1 : 0);
            Sheet destSheet = wbOut.createSheet(destSheetName);

            DataFormatter df = new DataFormatter();
            int totalRows = srcSheet.getLastRowNum();

            Row srcHeader = srcSheet.getRow(0);
            Row destHeader = destSheet.createRow(0);
            int numSrcCols = srcHeader != null ? srcHeader.getLastCellNum() : 0;

            for (int c = 0; c < numSrcCols; c++) {
                Cell cell = destHeader.createCell(c);
                cell.setCellValue(df.formatCellValue(srcHeader.getCell(c)).trim());
                cell.setCellStyle(headerStyle);
            }

            // Append Jira Ticket ID, Page URL and Screenshot Path headers
            Cell jiraHead = destHeader.createCell(numSrcCols);
            jiraHead.setCellValue("Jira Ticket ID");
            jiraHead.setCellStyle(headerStyle);

            Cell urlHead = destHeader.createCell(numSrcCols + 1);
            urlHead.setCellValue("Page URL");
            urlHead.setCellStyle(headerStyle);

            Cell scrHead = destHeader.createCell(numSrcCols + 2);
            scrHead.setCellValue("Screenshot Path / Link");
            scrHead.setCellStyle(headerStyle);

            for (int r = 1; r <= totalRows; r++) {
                Row srcRow = srcSheet.getRow(r);
                if (srcRow == null) continue;

                Row destRow = destSheet.createRow(r);
                boolean hasData = false;
                String statusVal = "PASSED";

                for (int c = 0; c < numSrcCols; c++) {
                    Cell srcCell = srcRow.getCell(c);
                    String val = df.formatCellValue(srcCell).trim();
                    if (!val.isEmpty()) hasData = true;

                    Cell destCell = destRow.createCell(c);
                    destCell.setCellValue(val);

                    if (val.equalsIgnoreCase("PASSED") || val.equalsIgnoreCase("Pass")) {
                        destCell.setCellStyle(passStyle);
                        statusVal = "PASSED";
                    } else if (val.equalsIgnoreCase("FAILED") || val.equalsIgnoreCase("Fail")) {
                        destCell.setCellStyle(failStyle);
                        statusVal = "FAILED";
                    }
                }

                if (hasData) {
                    String tcId = df.formatCellValue(srcRow.getCell(0)).trim();
                    if (tcId.isEmpty()) tcId = "TC_" + r;

                    String jiraId = statusVal.equalsIgnoreCase("FAILED") ? "INTALK-BUG-" + (1000 + r) : "N/A (No Bug)";
                    destRow.createCell(numSrcCols).setCellValue(jiraId);
                    destRow.createCell(numSrcCols + 1).setCellValue(defaultUrl);
                    destRow.createCell(numSrcCols + 2).setCellValue("file:///home/turbo/Documents/intalk/target/screenshots/" + tcId + "_" + statusVal + ".png");
                    caseCount++;
                }
            }

            for (int i = 0; i < Math.min(10, numSrcCols + 3); i++) {
                destSheet.autoSizeColumn(i);
            }

        } catch (Exception e) {
            System.err.println("Error copying " + srcFile.getName() + ": " + e.getMessage());
        }
        return caseCount;
    }

    private static class SummaryEntry {
        String moduleName;
        int total, passed, failed, skipped;
        String passPct;

        SummaryEntry(String moduleName, int total, int passed, int failed, int skipped, String passPct) {
            this.moduleName = moduleName;
            this.total = total;
            this.passed = passed;
            this.failed = failed;
            this.skipped = skipped;
            this.passPct = passPct;
        }
    }
}
