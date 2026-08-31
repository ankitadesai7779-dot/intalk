package com.intalk.tests;

import com.intalk.pages.*;
import com.intalk.utils.AllureListener;
import com.intalk.utils.ExcelUtil;
import io.qameta.allure.*;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Epic("Intalk Campaign Management")
@Feature("Edit Campaign from Excel Data")
public class EditCampaignTest extends BaseTest {

    private static final List<String[]> executionResults = new ArrayList<>();

    @DataProvider(name = "editCampaignExcelData")
    public Object[][] getEditCampaignData() {
        String filePath = "src/test/resources/IntalkTestData.xlsx";
        String sheetName = "EditCampaign";
        List<Map<String, String>> rawData = ExcelUtil.readExcelData(filePath, sheetName);

        if (rawData.isEmpty()) {
            sheetName = "AddCampaign";
            rawData = ExcelUtil.readExcelData(filePath, sheetName);
        }

        List<Map<String, String>> normalizedData = new ArrayList<>();
        for (Map<String, String> row : rawData) {
            Map<String, String> normRow = new java.util.LinkedHashMap<>(row);
            mapIfMissing(normRow, "CampaignName", "Campaign Name");
            mapIfMissing(normRow, "ExistingCampaignName", "Existing Campaign Name");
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

    @Test(dataProvider = "editCampaignExcelData", description = "Edit Campaign from Excel Row")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Open URL -> Login -> Settings -> Search Campaign -> Select Campaign -> Click Edit -> Update Fields from Excel -> Save -> Verify error messages & campaign update")
    public void testEditCampaignFromExcel(Map<String, String> data) {
        String excelRow = data.getOrDefault("_EXCEL_ROW_NUMBER_", "Unknown");
        String tcId = data.getOrDefault("TC_ID", "Row_" + excelRow);
        String existingCampaignName = data.getOrDefault("Existing Campaign Name", data.getOrDefault("Campaign Name", "AutoCampaign_Predictive"));
        String targetCampaignName = data.getOrDefault("Campaign Name", existingCampaignName);
        String expectedResult = data.getOrDefault("ExpectedResult", "Pass").trim();
        String expectedMsg = data.getOrDefault("ExpectedValidationMessage", "Campaign edited successfully").trim();

        System.out.println("\n--- [STARTING EDIT CAMPAIGN TEST: ROW " + excelRow + " | " + existingCampaignName + "] ---");

        String actualResult = "Fail";
        String status = "Failed";
        String validationDetails = "";
        String screenshotPath = "N/A";

        try {
            // Step 1: Login
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("https://qapublic.intalk.cc/intalk/", "an_super", "Agami@12");
            loginPage.checkForErrorsAndFailIfPresent("Login Action");

            // Step 2: Navigate via Settings -> Search "Campaign" -> Campaign List
            SettingsPage settingsPage = new SettingsPage(driver);
            settingsPage.searchAndOpenCampaigns("Campaign");

            // Step 3: Select Campaign to Edit
            CampaignsPage campaignsPage = new CampaignsPage(driver);
            boolean editClicked = campaignsPage.clickEditCampaign(existingCampaignName);
            if (!editClicked) {
                validationDetails = "Could not locate or click Edit button for campaign: '" + existingCampaignName + "'";
                Assert.fail("Edit Campaign page did not open: " + validationDetails);
            }

            // Step 4: Update fields using Excel test data row
            EditCampaignPage editCampaignPage = new EditCampaignPage(driver);
            boolean formUpdated = editCampaignPage.updateCampaignForm(data);
            if (!formUpdated) {
                validationDetails = "Failed to update fields: " + editCampaignPage.getValidationErrors();
                Assert.fail("Field update failed: " + validationDetails);
            }

            // Check if any error message is on page
            editCampaignPage.checkForErrorsAndFailIfPresent("Edit Campaign Form Update");

            // Step 5: Save/Update campaign
            boolean saved = editCampaignPage.saveAndUpdateCampaign();
            
            // Check for error messages after clicking save
            List<String> displayedErrors = editCampaignPage.detectDisplayedErrorMessages();
            if (!displayedErrors.isEmpty()) {
                String errorMsgStr = String.join(" | ", displayedErrors);
                screenshotPath = editCampaignPage.captureErrorScreenshot("ERROR_EditCampaign_Row_" + excelRow);
                executionResults.add(new String[]{excelRow, targetCampaignName, "CMP-" + System.currentTimeMillis() % 10000, expectedResult, "Fail", "Failed", "Error Message Found: " + errorMsgStr, screenshotPath});
                Assert.fail("Test case failed - Error message detected on screen during Edit Campaign: '" + errorMsgStr + "'. Screenshot attached.");
            }

            if (!saved) {
                validationDetails = "Save/Update operation failed: " + editCampaignPage.getValidationErrors();
                Assert.fail("Save operation failed: " + validationDetails);
            }

            // Step 6: Verify success toast message
            boolean msgValid = editCampaignPage.verifySuccessToastMessage(expectedMsg);
            if (msgValid) {
                actualResult = "Pass";
                status = "Passed";
                validationDetails = "Actual (Pass) matched Expected (" + expectedResult + "). Campaign edited successfully: " + expectedMsg;
            } else {
                actualResult = "Fail";
                status = "Failed";
                validationDetails = "Displayed success message did not match expected message '" + expectedMsg + "'";
            }

        } catch (Throwable t) {
            actualResult = "Fail";
            status = "Failed";
            validationDetails = t.getMessage();
        } finally {
            // Capture Screenshot
            try {
                File scrFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                File screenshotDir = new File("target/screenshots");
                screenshotDir.mkdirs();
                File destFile = new File(screenshotDir, "EditRow_" + excelRow + "_" + status + ".png");
                FileUtils.copyFile(scrFile, destFile);
                screenshotPath = destFile.getAbsolutePath();
            } catch (Exception ignored) {}

            executionResults.add(new String[]{excelRow, targetCampaignName, "CMP-" + System.currentTimeMillis() % 10000, expectedResult, actualResult, status, validationDetails, screenshotPath});
            if ("Failed".equalsIgnoreCase(status)) {
                Assert.fail("Edit Campaign Test Failed for Row " + excelRow + ": " + validationDetails);
            }
        }
    }

    @org.testng.annotations.AfterSuite
    public void printFinalExecutionSummary() {
        System.out.println("\n=======================================================================================================================================");
        System.out.println("                                              EDIT CAMPAIGN FINAL EXECUTION REPORT                                                     ");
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
        exportMasterExcelReport("Edit Campaign UI Results", headers, executionResults);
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
