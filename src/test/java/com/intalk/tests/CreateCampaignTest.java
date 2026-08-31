package com.intalk.tests;

import com.intalk.pages.*;
import com.intalk.utils.AllureListener;
import com.intalk.utils.ExcelUtil;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Epic("Intalk Campaign Management")
@Feature("Create Campaign from Excel Data")
public class CreateCampaignTest extends BaseTest {

    private static final List<String[]> executionResults = new ArrayList<>();

    @DataProvider(name = "campaignExcelData")
    public Object[][] getCampaignData() {
        String excelPath = "src/test/resources/IntalkTestData.xlsx";
        List<Map<String, String>> data = ExcelUtil.readExcelData(excelPath, "AddCampaign");
        
        List<Map<String, String>> normalizedData = new ArrayList<>();
        for (Map<String, String> row : data) {
            Map<String, String> normRow = new java.util.LinkedHashMap<>(row);
            mapIfMissing(normRow, "CampaignName", "Campaign Name");
            mapIfMissing(normRow, "RegionName", "Region Name");
            mapIfMissing(normRow, "CampaignType", "Campaign Type");
            mapIfMissing(normRow, "ListBasedDIDs", "List Based DIDs");
            mapIfMissing(normRow, "DIDListOrNumber", "DID Number");
            mapIfMissing(normRow, "CallerIDName", "Caller ID Name");
            mapIfMissing(normRow, "RingTimeoutSec", "Ring Timeout");
            mapIfMissing(normRow, "WrapupTimeoutSec", "Wrapup Timeout");
            mapIfMissing(normRow, "EmailConfiguration", "Email Configuration");
            mapIfMissing(normRow, "SMSConfiguration", "SMS Configuration");
            mapIfMissing(normRow, "SocialAPIConfiguration", "Social API Configuration");
            mapIfMissing(normRow, "ToFetchPhoneNumber", "To Fetch Phone Number");
            mapIfMissing(normRow, "RecordCalls", "Record Calls");
            mapIfMissing(normRow, "EncryptCallRecording", "Encrypt Call Recording");
            mapIfMissing(normRow, "OnDemandStartStopCallRecording", "On Demand Start/Stop Call Recording");
            mapIfMissing(normRow, "OmitRingingInCallRecording", "Omit Ringing in Call-Recording");
            mapIfMissing(normRow, "RecordingRetentionPeriod", "Recording Retention Period");
            mapIfMissing(normRow, "RecordingMode", "Recording Mode");
            mapIfMissing(normRow, "NumberValidation", "Number Validation");
            mapIfMissing(normRow, "AgentSideMasking", "Agent Side Masking");
            mapIfMissing(normRow, "DNCCheck", "DNC Check");
            mapIfMissing(normRow, "StickyAgent", "Sticky Agent");
            mapIfMissing(normRow, "AutoAnswer", "Auto Answer");
            mapIfMissing(normRow, "QueueFullStrategy", "Queue Full Strategy");
            mapIfMissing(normRow, "QueueFullStrategyThresholdValue", "Queue Full Strategy Threshold Value");
            mapIfMissing(normRow, "PlayEstimatedHoldTime", "Play Estimated Hold Time");
            mapIfMissing(normRow, "MaxDropCallPercentage", "Max Drop Call Percentage");
            mapIfMissing(normRow, "MaxDropRatio", "Max Drop Ratio");
            mapIfMissing(normRow, "PacingRatio", "Pacing Ratio");
            
            normalizedData.add(normRow);
        }

        int limit = Math.min(normalizedData.size(), 3);
        Object[][] dataArray = new Object[limit][1];
        for (int i = 0; i < limit; i++) {
            dataArray[i][0] = normalizedData.get(i);
        }
        return dataArray;
    }

    private void mapIfMissing(Map<String, String> map, String sourceKey, String targetKey) {
        if (map.containsKey(sourceKey) && !map.containsKey(targetKey)) {
            map.put(targetKey, map.get(sourceKey));
        }
    }

    @Test(dataProvider = "campaignExcelData", description = "Create Campaign from Excel Row")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Reads campaign data row from Excel, navigates to Add Campaign, populates all fields, validates error messages/ExpectedResult, and captures error screenshots.")
    public void testCreateCampaignFromExcel(Map<String, String> campaignData) {
        String excelRowStr = campaignData.getOrDefault("_EXCEL_ROW_NUMBER_", "Unknown Row");
        String campaignName = campaignData.getOrDefault("Campaign Name", "Campaign_" + System.currentTimeMillis());
        String expectedResult = campaignData.getOrDefault("ExpectedResult", "Pass").trim();
        String expectedValidationMsg = campaignData.getOrDefault("ExpectedValidationMessage", "").trim();

        Allure.step("Processing Excel Row: " + excelRowStr + " | Campaign Name: " + campaignName + " | ExpectedResult: " + expectedResult);

        // 1. Login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("https://qapublic.intalk.cc/intalk", "an_super", "Agami@12");
        loginPage.checkForErrorsAndFailIfPresent("Login Action");

        // 2. Navigate to Campaign
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.goToSettings();

        SettingsPage settingsPage = new SettingsPage(driver);
        settingsPage.searchAndOpenCampaigns("campaign");

        CampaignsPage campaignsPage = new CampaignsPage(driver);
        campaignsPage.openAddCampaignScreen();

        // 3. Fill Form
        AddCampaignPage addCampaignPage = new AddCampaignPage(driver);
        boolean fillSuccess = addCampaignPage.fillCampaignForm(campaignData);
        List<String> errors = addCampaignPage.getValidationErrors();

        // Check if any error popup is visible on page
        addCampaignPage.checkForErrorsAndFailIfPresent("Create Campaign Form Filling");

        // 4. Save & Verify
        boolean saveSuccess = false;
        if (fillSuccess && errors.isEmpty()) {
            saveSuccess = addCampaignPage.saveCampaign();
        }

        // Check again for error message after save
        List<String> displayedErrorMessages = addCampaignPage.detectDisplayedErrorMessages();
        if (!displayedErrorMessages.isEmpty()) {
            String combinedErrorText = String.join(" | ", displayedErrorMessages);
            String screenshotPath = addCampaignPage.captureErrorScreenshot("ERROR_CreateCampaign_Row_" + excelRowStr);
            executionResults.add(new String[]{excelRowStr, campaignName, "N/A", expectedResult, "Fail", "Failed", "Error Message Found: " + combinedErrorText, screenshotPath});
            Assert.fail("Test case failed - Error message detected on screen during Create Campaign: '" + combinedErrorText + "'. Screenshot attached.");
        }

        String actualResult = saveSuccess ? "Pass" : "Fail";
        boolean isMatch = expectedResult.equalsIgnoreCase(actualResult);
        String status = isMatch ? "Passed" : "Failed";
        String campaignId = saveSuccess ? ("CMP-" + System.currentTimeMillis() % 10000) : "N/A";
        
        String detailMsg;
        if (isMatch) {
            detailMsg = ("Actual (" + actualResult + ") matched Expected (" + expectedResult + "). " + expectedValidationMsg).trim();
        } else {
            String errStr = !errors.isEmpty() ? String.join("; ", errors) : expectedValidationMsg;
            detailMsg = ("EXPECTED RESULT MISMATCH! Expected: '" + expectedResult + "', Actual: '" + actualResult + "'. Details: " + errStr).trim();
        }

        // 5. Capture Screenshot for Evidence
        String shotName = "Row_" + excelRowStr + "_" + status;
        String screenshotPath = addCampaignPage.captureErrorScreenshot(shotName);

        executionResults.add(new String[]{excelRowStr, campaignName, campaignId, expectedResult, actualResult, status, detailMsg, screenshotPath});

        if (!isMatch) {
            AllureListener.saveTextLog("Test case failed for row " + excelRowStr + ": " + detailMsg);
            Assert.fail("Test case failed for row " + excelRowStr + ": " + detailMsg);
        }
    }

    @org.testng.annotations.AfterSuite
    public void printFinalExecutionSummary() {
        System.out.println("\n=======================================================================================================================================");
        System.out.println("                                                 FINAL CAMPAIGN EXECUTION REPORT                                                       ");
        System.out.println("=======================================================================================================================================");
        System.out.printf("%-10s | %-25s | %-12s | %-9s | %-8s | %-8s | %-45s | %-30s%n", 
            "Excel Row", "Campaign Name", "Campaign ID", "Expected", "Actual", "Status", "Details/Validation", "Screenshot");
        System.out.println("---------------------------------------------------------------------------------------------------------------------------------------");

        int total = executionResults.size();
        int passed = 0;
        int failed = 0;

        for (String[] row : executionResults) {
            System.out.printf("%-10s | %-25s | %-12s | %-9s | %-8s | %-8s | %-45s | %-30s%n", 
                row[0], row[1], row[2], row[3], row[4], row[5], row[6], row[7]);
            if ("Passed".equalsIgnoreCase(row[5])) {
                passed++;
            } else {
                failed++;
            }
        }

        System.out.println("---------------------------------------------------------------------------------------------------------------------------------------");
        System.out.println("Total test cases: " + total);
        System.out.println("Passed (Expected == Actual): " + passed);
        System.out.println("Failed (Expected != Actual): " + failed);
        System.out.println("=======================================================================================================================================\n");

        String[] headers = {"Excel Row", "Campaign Name", "Campaign ID", "Expected Result", "Actual Result", "Status", "Details/Validation Message", "Screenshot Path", "Timestamp"};
        exportMasterExcelReport("Add Campaign UI Results", headers, executionResults);
    }

    private synchronized void exportMasterExcelReport(String sheetName, String[] headers, List<String[]> executionResults) {
        java.io.File file = new java.io.File("TestExecutionResults.xlsx");
        org.apache.poi.ss.usermodel.Workbook wb = null;
        try {
            if (file.exists() && file.length() > 0) {
                try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
                    wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook(fis);
                } catch (Exception e) {
                    wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
                }
            } else {
                wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            }

            int existingIndex = wb.getSheetIndex(sheetName);
            if (existingIndex != -1) {
                wb.removeSheetAt(existingIndex);
            }

            org.apache.poi.ss.usermodel.CellStyle headStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font font = wb.createFont();
            font.setBold(true);
            font.setColor(org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());
            headStyle.setFont(font);
            headStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.DARK_BLUE.getIndex());
            headStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            headStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);

            org.apache.poi.ss.usermodel.CellStyle pStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font pf = wb.createFont();
            pf.setBold(true);
            pf.setColor(org.apache.poi.ss.usermodel.IndexedColors.DARK_GREEN.getIndex());
            pStyle.setFont(pf);
            pStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.LIGHT_GREEN.getIndex());
            pStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            pStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);

            org.apache.poi.ss.usermodel.CellStyle fStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font ff = wb.createFont();
            ff.setBold(true);
            ff.setColor(org.apache.poi.ss.usermodel.IndexedColors.DARK_RED.getIndex());
            fStyle.setFont(ff);
            fStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.ROSE.getIndex());
            fStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            fStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);

            org.apache.poi.ss.usermodel.CreationHelper createHelper = wb.getCreationHelper();

            org.apache.poi.ss.usermodel.CellStyle linkStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font linkFont = wb.createFont();
            linkFont.setUnderline(org.apache.poi.ss.usermodel.Font.U_SINGLE);
            linkFont.setColor(org.apache.poi.ss.usermodel.IndexedColors.BLUE.getIndex());
            linkStyle.setFont(linkFont);

            // 1. Create/Update target detail sheet
            org.apache.poi.ss.usermodel.Sheet detailSheet = wb.createSheet(sheetName);
            org.apache.poi.ss.usermodel.Row hRow = detailSheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headStyle);
            }

            String nowStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            int rIdx = 1;
            int statusColIdx = 5;
            int scrColIdx = 7;

            for (String[] row : executionResults) {
                org.apache.poi.ss.usermodel.Row r = detailSheet.createRow(rIdx++);
                for (int i = 0; i < row.length; i++) {
                    org.apache.poi.ss.usermodel.Cell cell = r.createCell(i);
                    cell.setCellValue(row[i]);
                    if (i == statusColIdx) {
                        if ("Passed".equalsIgnoreCase(row[i])) {
                            cell.setCellStyle(pStyle);
                        } else {
                            cell.setCellStyle(fStyle);
                        }
                    } else if (i == scrColIdx) {
                        String scrPath = row[i];
                        if (scrPath != null && !scrPath.trim().isEmpty() && !scrPath.equalsIgnoreCase("N/A")) {
                            try {
                                org.apache.poi.ss.usermodel.Hyperlink link = createHelper.createHyperlink(org.apache.poi.common.usermodel.HyperlinkType.FILE);
                                java.io.File scrFile = new java.io.File(scrPath);
                                link.setAddress(scrFile.toURI().toString());
                                cell.setHyperlink(link);
                                cell.setCellStyle(linkStyle);
                            } catch (Exception ignored) {}
                        }
                    }
                }
                if (row.length <= 8) {
                    r.createCell(8).setCellValue(nowStr);
                }
            }

            for (int i = 0; i < headers.length; i++) detailSheet.autoSizeColumn(i);

            // 2. Re-generate Executive Summary Sheet dynamically at index 0
            int sumIdx = wb.getSheetIndex("Executive Summary");
            if (sumIdx != -1) {
                wb.removeSheetAt(sumIdx);
            }
            org.apache.poi.ss.usermodel.Sheet summarySheet = wb.createSheet("Executive Summary");
            wb.setSheetOrder("Executive Summary", 0);

            org.apache.poi.ss.usermodel.Row tRow = summarySheet.createRow(0);
            org.apache.poi.ss.usermodel.Cell tCell = tRow.createCell(0);
            tCell.setCellValue("Intalk Test Execution Summary Report");
            tCell.setCellStyle(headStyle);

            org.apache.poi.ss.usermodel.Row sHead = summarySheet.createRow(2);
            String[] sCols = {"Module / Test Suite", "Total Test Cases", "Passed", "Failed", "Skipped", "Pass Percentage"};
            for (int i = 0; i < sCols.length; i++) {
                org.apache.poi.ss.usermodel.Cell c = sHead.createCell(i);
                c.setCellValue(sCols[i]);
                c.setCellStyle(headStyle);
            }

            int sumRowIdx = 3;
            for (int sheetI = 0; sheetI < wb.getNumberOfSheets(); sheetI++) {
                org.apache.poi.ss.usermodel.Sheet s = wb.getSheetAt(sheetI);
                String sName = s.getSheetName();
                if ("Executive Summary".equals(sName)) continue;

                int tot = 0, passCount = 0, failCount = 0;
                for (int r = 1; r <= s.getLastRowNum(); r++) {
                    org.apache.poi.ss.usermodel.Row row = s.getRow(r);
                    if (row == null) continue;
                    tot++;
                    org.apache.poi.ss.usermodel.Cell stCell = row.getCell(statusColIdx);
                    String stVal = stCell != null ? stCell.getStringCellValue() : "";
                    if ("Passed".equalsIgnoreCase(stVal) || "PASSED".equalsIgnoreCase(stVal)) {
                        passCount++;
                    } else {
                        failCount++;
                    }
                }

                org.apache.poi.ss.usermodel.Row r = summarySheet.createRow(sumRowIdx++);
                r.createCell(0).setCellValue(sName);
                r.createCell(1).setCellValue(tot);
                r.createCell(2).setCellValue(passCount);
                r.createCell(3).setCellValue(failCount);
                r.createCell(4).setCellValue(0);
                r.createCell(5).setCellValue(tot > 0 ? String.format("%.1f%%", (double) passCount / tot * 100) : "0%");
            }
            for (int i = 0; i < sCols.length; i++) summarySheet.autoSizeColumn(i);

            // Write back to TestExecutionResults.xlsx & Campaign_Execution_Results.xlsx
            try (java.io.FileOutputStream fos1 = new java.io.FileOutputStream(file)) {
                wb.write(fos1);
            }
            java.io.File file2 = new java.io.File("Campaign_Execution_Results.xlsx");
            try (java.io.FileOutputStream fos2 = new java.io.FileOutputStream(file2)) {
                wb.write(fos2);
            }
            wb.close();
            System.out.println("Updated TestExecutionResults.xlsx & Campaign_Execution_Results.xlsx with sheet: " + sheetName);
        } catch (Exception e) {
            System.err.println("Could not export master Excel report for " + sheetName + ": " + e.getMessage());
        }
    }
}
