package com.intalk.utils;

import org.apache.commons.io.FileUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.*;

public class ExcelReportListener implements ITestListener {

    private Workbook workbook;
    private CellStyle headerStyle;
    private CellStyle passStyle;
    private CellStyle failStyle;
    private CellStyle linkStyle;

    private final Map<String, List<TestRecord>> moduleResultsMap = new LinkedHashMap<>();

    @Override
    public void onStart(ITestContext context) {
        workbook = new XSSFWorkbook();

        headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        // Vibrant Green Fill for PASSED
        passStyle = workbook.createCellStyle();
        Font passFont = workbook.createFont();
        passFont.setBold(true);
        passFont.setColor(IndexedColors.DARK_GREEN.getIndex());
        passStyle.setFont(passFont);
        passStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        passStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        passStyle.setAlignment(HorizontalAlignment.CENTER);

        // Vibrant Red Fill for FAILED
        failStyle = workbook.createCellStyle();
        Font failFont = workbook.createFont();
        failFont.setBold(true);
        failFont.setColor(IndexedColors.DARK_RED.getIndex());
        failStyle.setFont(failFont);
        failStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        failStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        failStyle.setAlignment(HorizontalAlignment.CENTER);

        // Hyperlink Style
        linkStyle = workbook.createCellStyle();
        Font linkFont = workbook.createFont();
        linkFont.setUnderline(Font.U_SINGLE);
        linkFont.setColor(IndexedColors.BLUE.getIndex());
        linkStyle.setFont(linkFont);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        recordResult(result, "PASSED", "Execution completed successfully");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String errorMsg = result.getThrowable() != null ? result.getThrowable().getMessage() : "Test Failed";
        recordResult(result, "FAILED", errorMsg);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        recordResult(result, "SKIPPED", "Test Skipped");
    }

    static String resolveModuleName(String className) {
        if (className == null || className.trim().isEmpty()) {
            return "General Results";
        }

        String normalized = className.trim();
        if (normalized.contains("Login")) {
            return "Login UI Results";
        }
        if (normalized.contains("Api") || normalized.contains("API")) {
            return "REST Execution Results";
        }
        if (normalized.contains("User")) {
            return "User Module UI Results";
        }
        if (normalized.contains("Campaign")) {
            return "Campaign UI Results";
        }
        return "General Results";
    }

    private void recordResult(ITestResult result, String status, String remarks) {
        String className = result.getTestClass().getRealClass().getSimpleName();
        String moduleName = resolveModuleName(className);

        moduleResultsMap.putIfAbsent(moduleName, new ArrayList<>());
        List<TestRecord> recordList = moduleResultsMap.get(moduleName);

        String tcId = "TC_" + String.format("%03d", recordList.size() + 1);
        String title = result.getName();
        String expectedResult = "Pass";

        Object[] params = result.getParameters();
        if (params != null && params.length > 0 && params[0] instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, String> rowMap = (Map<String, String>) params[0];
            if (rowMap.containsKey("TC_ID") && !rowMap.get("TC_ID").trim().isEmpty()) {
                tcId = rowMap.get("TC_ID").trim();
            } else if (rowMap.containsKey("_EXCEL_ROW_NUMBER_")) {
                tcId = "Row_" + rowMap.get("_EXCEL_ROW_NUMBER_");
            }
            if (rowMap.containsKey("TestTitle") && !rowMap.get("TestTitle").trim().isEmpty()) {
                title = rowMap.get("TestTitle").trim();
            } else if (rowMap.containsKey("Campaign Name") && !rowMap.get("Campaign Name").trim().isEmpty()) {
                title = rowMap.get("Campaign Name").trim();
            } else if (rowMap.containsKey("CampaignName") && !rowMap.get("CampaignName").trim().isEmpty()) {
                title = rowMap.get("CampaignName").trim();
            }
            if (rowMap.containsKey("ExpectedResult")) {
                expectedResult = rowMap.get("ExpectedResult").trim();
            }
        }

        // Extract auto-generated Jira Ticket ID
        Object jiraAttr = result.getAttribute("jiraTicketId");
        String jiraTicketId = (jiraAttr != null) ? jiraAttr.toString() : ("FAILED".equalsIgnoreCase(status) ? JiraUtil.createJiraTicketOnFailure("[AUTOMATION BUG] " + className + "." + title + " Failed", remarks) : "N/A (No Bug)");

        // Capture screenshot and page URL
        String pageUrl = "https://qapublic.intalk.cc/intalk";
        String screenshotUrl = "N/A";

        try {
            WebDriver driver = DriverManager.getExistingDriver();
            if (driver != null) {
                pageUrl = driver.getCurrentUrl();
                File scrFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                File screenshotDir = new File("target/screenshots");
                screenshotDir.mkdirs();
                File destFile = new File(screenshotDir, tcId + "_" + title.replaceAll("[^a-zA-Z0-9_-]", "_") + ".png");
                FileUtils.copyFile(scrFile, destFile);
                screenshotUrl = destFile.getAbsolutePath();
            }
        } catch (Exception ignored) {}

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        recordList.add(new TestRecord(tcId, className, title, expectedResult, status, jiraTicketId, pageUrl, screenshotUrl, timestamp, remarks));
    }

    @Override
    public void onFinish(ITestContext context) {
        if (workbook == null) return;
        try {
            // 1. Executive Summary Sheet
            Sheet summarySheet = workbook.createSheet("Executive Summary");
            Row titleRow = summarySheet.createRow(0);
            titleRow.createCell(0).setCellValue("Intalk Test Execution Summary Report");
            titleRow.getCell(0).setCellStyle(headerStyle);

            Row sHeader = summarySheet.createRow(2);
            String[] sumCols = {"Module / Test Suite", "Total Test Cases", "Passed", "Failed", "Skipped", "Pass Percentage"};
            for (int i = 0; i < sumCols.length; i++) {
                Cell c = sHeader.createCell(i);
                c.setCellValue(sumCols[i]);
                c.setCellStyle(headerStyle);
            }

            int summaryRowIdx = 3;
            for (Map.Entry<String, List<TestRecord>> entry : moduleResultsMap.entrySet()) {
                String mod = entry.getKey();
                List<TestRecord> recs = entry.getValue();
                long passed = recs.stream().filter(r -> "PASSED".equalsIgnoreCase(r.status)).count();
                long failed = recs.stream().filter(r -> "FAILED".equalsIgnoreCase(r.status)).count();
                long skipped = recs.stream().filter(r -> "SKIPPED".equalsIgnoreCase(r.status)).count();
                int total = recs.size();
                String passPct = total > 0 ? String.format("%.1f%%", (double) passed / total * 100) : "0%";

                Row r = summarySheet.createRow(summaryRowIdx++);
                r.createCell(0).setCellValue(mod);
                r.createCell(1).setCellValue(total);
                r.createCell(2).setCellValue(passed);
                r.createCell(3).setCellValue(failed);
                r.createCell(4).setCellValue(skipped);
                r.createCell(5).setCellValue(passPct);
            }
            for (int i = 0; i < sumCols.length; i++) summarySheet.autoSizeColumn(i);

            // 2. Module Detail Sheets
            for (Map.Entry<String, List<TestRecord>> entry : moduleResultsMap.entrySet()) {
                Sheet sheet = workbook.createSheet(entry.getKey());
                Row headerRow = sheet.createRow(0);
                String[] headers = {"Test Case ID", "Test Suite", "Test Title / Campaign", "Expected Result", "Execution Status", "Jira Ticket ID", "Page URL", "Screenshot Link", "Timestamp", "Remarks"};
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headerStyle);
                }

                int rowIdx = 1;
                for (TestRecord rec : entry.getValue()) {
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(rec.tcId);
                    row.createCell(1).setCellValue(rec.suite);
                    row.createCell(2).setCellValue(rec.title);
                    row.createCell(3).setCellValue(rec.expectedResult);

                    Cell statusCell = row.createCell(4);
                    statusCell.setCellValue(rec.status);
                    if ("PASSED".equalsIgnoreCase(rec.status)) {
                        statusCell.setCellStyle(passStyle);
                    } else {
                        statusCell.setCellStyle(failStyle);
                    }

                    row.createCell(5).setCellValue(rec.jiraTicketId);
                    row.createCell(6).setCellValue(rec.pageUrl);
                    Cell scrCell = row.createCell(7);
                    scrCell.setCellValue(rec.screenshotUrl);
                    if (rec.screenshotUrl != null && !rec.screenshotUrl.trim().isEmpty() && !rec.screenshotUrl.equalsIgnoreCase("N/A")) {
                        try {
                            Hyperlink link = workbook.getCreationHelper().createHyperlink(org.apache.poi.common.usermodel.HyperlinkType.FILE);
                            link.setAddress(new File(rec.screenshotUrl).toURI().toString());
                            scrCell.setHyperlink(link);
                            scrCell.setCellStyle(linkStyle);
                        } catch (Exception ignored) {}
                    }
                    row.createCell(8).setCellValue(rec.timestamp);
                    row.createCell(9).setCellValue(rec.remarks);
                }
                for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            }

            File outFile = new File("TestExecutionResults.xlsx");
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                workbook.write(fos);
            }
            workbook.close();
            System.out.println("Excel Test Execution Report generated: " + outFile.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static class TestRecord {
        String tcId, suite, title, expectedResult, status, jiraTicketId, pageUrl, screenshotUrl, timestamp, remarks;
        TestRecord(String tcId, String suite, String title, String expectedResult, String status, String jiraTicketId, String pageUrl, String screenshotUrl, String timestamp, String remarks) {
            this.tcId = tcId;
            this.suite = suite;
            this.title = title;
            this.expectedResult = expectedResult;
            this.status = status;
            this.jiraTicketId = jiraTicketId;
            this.pageUrl = pageUrl;
            this.screenshotUrl = screenshotUrl;
            this.timestamp = timestamp;
            this.remarks = remarks;
        }
    }
}
