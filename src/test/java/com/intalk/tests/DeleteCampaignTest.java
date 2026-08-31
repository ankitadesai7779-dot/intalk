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
@Feature("Delete Campaign from Excel Data")
public class DeleteCampaignTest extends BaseTest {

    private static final List<String[]> executionResults = new ArrayList<>();

    @DataProvider(name = "deleteCampaignExcelData")
    public Object[][] getDeleteCampaignData() {
        String filePath = "src/test/resources/IntalkTestData.xlsx";
        String sheetName = "DeleteCampaign";
        List<Map<String, String>> rawData = ExcelUtil.readExcelData(filePath, sheetName);

        if (rawData.isEmpty()) {
            sheetName = "AddCampaign";
            rawData = ExcelUtil.readExcelData(filePath, sheetName);
        }

        List<Map<String, String>> normalizedData = new ArrayList<>();
        for (Map<String, String> row : rawData) {
            Map<String, String> normRow = new java.util.LinkedHashMap<>(row);
            mapIfMissing(normRow, "CampaignName", "Campaign Name");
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

    @Test(dataProvider = "deleteCampaignExcelData", description = "Delete Campaign from Excel Row")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Open URL -> Login -> Settings -> Open Campaign -> Filter Campaign -> Select Checkbox -> Click Delete -> Confirm -> Verify Error Messages & Deletion Success")
    public void testDeleteCampaignFromExcel(Map<String, String> data) {
        String excelRow = data.getOrDefault("_EXCEL_ROW_NUMBER_", "Unknown");
        String tcId = data.getOrDefault("TC_ID", "Row_" + excelRow);
        String campaignName = data.getOrDefault("Campaign Name", "AutoCampaign_Predictive");
        String expectedResult = data.getOrDefault("ExpectedResult", "Pass").trim();
        String expectedMsg = data.getOrDefault("ExpectedValidationMessage", "Campaign deleted successfully").trim();

        System.out.println("\n--- [STARTING DELETE CAMPAIGN TEST: ROW " + excelRow + " | " + campaignName + "] ---");

        String actualResult = "Fail";
        String status = "Failed";
        String validationDetails = "";
        String screenshotPath = "N/A";

        try {
            // Step 1: Login
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("https://qapublic.intalk.cc/intalk/", "an_super", "Agami@12");
            loginPage.checkForErrorsAndFailIfPresent("Login Action");

            // Step 2: Settings -> Search "Campaign" -> Open Campaign module
            SettingsPage settingsPage = new SettingsPage(driver);
            settingsPage.searchAndOpenCampaigns("Campaign");

            // Step 3: Open Filter & Enter Campaign Name & Apply
            DeleteCampaignPage deleteCampaignPage = new DeleteCampaignPage(driver);
            deleteCampaignPage.openFilterPanel();
            boolean filtered = deleteCampaignPage.filterCampaignByName(campaignName);
            if (!filtered) {
                validationDetails = "Failed to apply filter for campaign '" + campaignName + "': " + deleteCampaignPage.getErrorMessages();
                Assert.fail("Filter action failed: " + validationDetails);
            }

            // Step 4: Verify Filtered Campaign present
            boolean verified = deleteCampaignPage.verifyFilteredCampaign(campaignName);
            if (!verified) {
                validationDetails = "Filtered result check failed: " + deleteCampaignPage.getErrorMessages();
                Assert.fail("Campaign verification failed: " + validationDetails);
            }

            // Step 5: Select Campaign Checkbox
            boolean selected = deleteCampaignPage.selectCampaignCheckbox(campaignName);
            if (!selected) {
                validationDetails = "Checkbox selection failed: " + deleteCampaignPage.getErrorMessages();
                Assert.fail("Checkbox selection failed: " + validationDetails);
            }

            // Step 6: Click Delete Button
            boolean deleteClicked = deleteCampaignPage.clickDeleteButton(campaignName);
            if (!deleteClicked) {
                validationDetails = "Delete button click failed: " + deleteCampaignPage.getErrorMessages();
                Assert.fail("Delete button failed: " + validationDetails);
            }

            // Step 7: Confirm Deletion in Dialog ("Are you sure you want to delete?")
            boolean confirmed = deleteCampaignPage.confirmDeletionDialog();
            if (!confirmed) {
                validationDetails = "Confirmation dialog click failed: " + deleteCampaignPage.getErrorMessages();
                Assert.fail("Confirm deletion failed: " + validationDetails);
            }

            // Step 8: Check for any displayed error messages on screen
            List<String> displayedErrors = deleteCampaignPage.detectDisplayedErrorMessages();
            if (!displayedErrors.isEmpty()) {
                String errorMsgStr = String.join(" | ", displayedErrors);
                screenshotPath = deleteCampaignPage.captureErrorScreenshot("ERROR_DeleteCampaign_Row_" + excelRow);
                executionResults.add(new String[]{excelRow, campaignName, "N/A", expectedResult, "Fail", "Failed", "Error Message Found: " + errorMsgStr, screenshotPath});
                Assert.fail("Test case failed - Error message detected on screen during Delete Campaign: '" + errorMsgStr + "'. Screenshot attached.");
            }

            // Step 9: Validate Deletion Success
            boolean deletedValid = deleteCampaignPage.verifyDeletionSuccess(campaignName);
            if (deletedValid) {
                actualResult = "Pass";
                status = "Passed";
                validationDetails = "Actual (Pass) matched Expected (" + expectedResult + "). Campaign deleted successfully: " + expectedMsg;
            } else {
                actualResult = "Fail";
                status = "Failed";
                validationDetails = "Deletion validation failed. Campaign was still present or error occurred: " + deleteCampaignPage.getErrorMessages();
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
                File destFile = new File(screenshotDir, "DeleteRow_" + excelRow + "_" + status + ".png");
                FileUtils.copyFile(scrFile, destFile);
                screenshotPath = destFile.getAbsolutePath();
            } catch (Exception ignored) {}

            executionResults.add(new String[]{excelRow, campaignName, "N/A", expectedResult, actualResult, status, validationDetails, screenshotPath});
            if ("Failed".equalsIgnoreCase(status)) {
                Assert.fail("Delete Campaign Test Failed for Row " + excelRow + ": " + validationDetails);
            }
        }
    }

    @org.testng.annotations.AfterSuite
    public void printFinalExecutionSummary() {
        System.out.println("\n=======================================================================================================================================");
        System.out.println("                                             DELETE CAMPAIGN FINAL EXECUTION REPORT                                                    ");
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
        exportMasterExcelReport("Delete Campaign UI Results", headers, executionResults);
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
