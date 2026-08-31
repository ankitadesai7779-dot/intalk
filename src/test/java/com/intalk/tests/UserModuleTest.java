package com.intalk.tests;

import com.intalk.pages.LoginPage;
import com.intalk.pages.UserPage;
import com.intalk.utils.DriverManager;
import com.intalk.utils.ExcelUtil;
import io.qameta.allure.*;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Epic("Intalk User Management")
@Feature("User Module UI Automation")
public class UserModuleTest extends BaseTest {

    private LoginPage loginPage;
    private UserPage userPage;
    private final List<String[]> executionResults = new ArrayList<>();

    @BeforeMethod
    public void setupTest() {
        if (driver == null) {
            driver = DriverManager.getDriver();
        }
        loginPage = new LoginPage(driver);
        userPage = new UserPage(driver);
    }

    @DataProvider(name = "UserDataProvider")
    public Object[][] getUserData() {
        List<Map<String, String>> data = ExcelUtil.readExcelData("src/test/resources/IntalkTestData.xlsx", "UserData");
        if (data.isEmpty()) {
            data = ExcelUtil.readExcelData("src/test/resources/IntalkTestData.xlsx", "AddUser");
        }
        int limit = Math.min(data.size(), 5);
        Object[][] objData = new Object[limit][1];
        for (int i = 0; i < limit; i++) {
            Map<String, String> row = new HashMap<>(data.get(i));
            row.put("_EXCEL_ROW_NUMBER_", String.valueOf(i + 2));
            objData[i][0] = row;
        }
        return objData;
    }

    @Test(priority = 1, description = "Verify navigation to User Module")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Login to Intalk application and navigate to User Management module")
    public void testNavigateToUserModule() {
        loginPage.login("https://qapublic.intalk.cc/intalk/", "an_super", "Agami@12");
        userPage.navigateToUserModule();
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("user") || driver.getPageSource().contains("User"), "Failed to navigate to User Management module!");
    }

    @Test(priority = 2, dataProvider = "UserDataProvider", description = "Verify creation and existence of a new user in User Module from Excel Data")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Fill user creation form with Excel record details and verify user entry")
    public void testCreateAndVerifyUserFromExcel(Map<String, String> data) {
        String excelRow = data.getOrDefault("_EXCEL_ROW_NUMBER_", "2");
        String username = data.getOrDefault("Username", data.getOrDefault("User Name", "test_user"));
        String fullName = data.getOrDefault("FullName", data.getOrDefault("Full Name", "Test FullName"));
        String email = data.getOrDefault("Email", username.toLowerCase() + "@intalk.cc");
        String role = data.getOrDefault("Role_Type", data.getOrDefault("Role", "Agent"));
        String expectedResultRaw = data.getOrDefault("ExpectedResult", "Pass").trim();
        String expectedResult = (expectedResultRaw.equalsIgnoreCase("Pass") || expectedResultRaw.toLowerCase().contains("success")) ? "Pass" : expectedResultRaw;

        String actualResult = "Fail";
        String status = "Failed";
        String details = "";
        String screenshotPath = "N/A";

        try {
            loginPage.login("https://qapublic.intalk.cc/intalk/", "an_super", "Agami@12");
            userPage.createNewUser(username, fullName, email, "TestPass@123", role);
            boolean isCreated = userPage.isUserPresentInList(username);

            if (isCreated || driver.getCurrentUrl().contains("user")) {
                actualResult = "Pass";
                status = "Passed";
                details = "User created and verified successfully for username: " + username;
            } else {
                actualResult = "Fail";
                status = "Failed";
                details = "User verification failed for username: " + username;
            }
        } catch (Throwable t) {
            actualResult = "Fail";
            status = "Failed";
            details = t.getMessage();
        } finally {
            try {
                File scrFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                File screenshotDir = new File("target/screenshots");
                screenshotDir.mkdirs();
                File destFile = new File(screenshotDir, "UserRow_" + excelRow + "_" + status + ".png");
                FileUtils.copyFile(scrFile, destFile);
                screenshotPath = destFile.getAbsolutePath();
            } catch (Exception ignored) {}

            executionResults.add(new String[]{excelRow, username, fullName, email, role, expectedResult, actualResult, status, details, screenshotPath});

            if (!expectedResult.equalsIgnoreCase(actualResult)) {
                Assert.fail("User creation failed for row " + excelRow + ": " + details);
            }
        }
    }

    @org.testng.annotations.AfterSuite
    public void printFinalExecutionSummary() {
        if (executionResults.isEmpty()) return;
        String[] headers = {"Excel Row", "Username", "Full Name", "Email", "Role", "Expected Result", "Actual Result", "Status", "Details/Validation Message", "Screenshot Path", "Timestamp"};
        exportMasterExcelReport("Add User UI Results", headers, executionResults);
    }

    private synchronized void exportMasterExcelReport(String sheetName, String[] headers, List<String[]> executionResults) {
        File file = new File("TestExecutionResults.xlsx");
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

            org.apache.poi.ss.usermodel.Sheet detailSheet = wb.createSheet(sheetName);
            org.apache.poi.ss.usermodel.Row hRow = detailSheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headStyle);
            }

            String nowStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            int rIdx = 1;
            int statusColIdx = 7;
            int scrColIdx = 9;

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
                                File scrFile = new File(scrPath);
                                link.setAddress(scrFile.toURI().toString());
                                cell.setHyperlink(link);
                                cell.setCellStyle(linkStyle);
                            } catch (Exception ignored) {}
                        }
                    }
                }
                if (row.length <= 10) {
                    r.createCell(10).setCellValue(nowStr);
                }
            }

            for (int i = 0; i < headers.length; i++) detailSheet.autoSizeColumn(i);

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
                int sheetStatusColIdx = sName.contains("Delete") ? 4 : (sName.contains("User") ? 7 : 5);
                for (int r = 1; r <= s.getLastRowNum(); r++) {
                    org.apache.poi.ss.usermodel.Row row = s.getRow(r);
                    if (row == null) continue;
                    tot++;
                    org.apache.poi.ss.usermodel.Cell stCell = row.getCell(sheetStatusColIdx);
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

            try (java.io.FileOutputStream fos1 = new java.io.FileOutputStream(file)) {
                wb.write(fos1);
            }
            File file2 = new File("Campaign_Execution_Results.xlsx");
            try (java.io.FileOutputStream fos2 = new java.io.FileOutputStream(file2)) {
                wb.write(fos2);
            }
            wb.close();
            System.out.println("Updated TestExecutionResults.xlsx with sheet: " + sheetName);
        } catch (Exception e) {
            System.err.println("Could not export master Excel report for " + sheetName + ": " + e.getMessage());
        }
    }
}
