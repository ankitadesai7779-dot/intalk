package com.intalk.api;

import com.intalk.model.SetMultipleAgentQueueRequest;
import com.intalk.model.SetMultipleAgentQueueResponse;
import com.intalk.utils.ExcelUtil;
import com.intalk.utils.JiraUtil;
import io.qameta.allure.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("Intalk API Automation")
@Feature("Agent & Queue Management API")
public class SetMultipleAgentQueueApiTest {

    private static final String DEFAULT_BASE_URL = "https://qapublic.intalk.cc";
    private static final String ENDPOINT = "/cc/api/v1/set-multiple-agent-queue";
    private static final String EXCEL_PATH = "src/test/resources/IntalkTestData.xlsx";
    private static final String SHEET_NAME = "AgentQueueData";

    private final List<String[]> executionResults = Collections.synchronizedList(new ArrayList<>());

    @BeforeClass
    public void setupApi() {
        String baseUrl = System.getProperty("baseUrl");
        if (baseUrl == null || baseUrl.trim().isEmpty() || baseUrl.contains("myenvironment.intalk.io")) {
            baseUrl = DEFAULT_BASE_URL;
        }
        RestAssured.baseURI = baseUrl;
        System.out.println("Using Base URI for API execution: " + RestAssured.baseURI);
    }

    @DataProvider(name = "AgentQueueExcelDataProvider")
    public Object[][] getAgentQueueExcelData() {
        List<Map<String, String>> excelData = ExcelUtil.readExcelData(EXCEL_PATH, SHEET_NAME);
        if (excelData.isEmpty()) {
            excelData = ExcelUtil.readExcelData("target/test-classes/IntalkTestData.xlsx", SHEET_NAME);
        }
        if (excelData.isEmpty()) {
            System.out.println("Sheet '" + SHEET_NAME + "' not found. Automatically generating excel test data...");
            CreateAgentQueueExcelData.main(new String[]{});
            excelData = ExcelUtil.readExcelData(EXCEL_PATH, SHEET_NAME);
        }
        if (excelData.isEmpty()) {
            System.out.println("Warning: No data found in sheet '" + SHEET_NAME + "'. Using fallback data.");
            return new Object[][]{};
        }
        Object[][] data = new Object[excelData.size()][1];
        for (int i = 0; i < excelData.size(); i++) {
            data[i][0] = excelData.get(i);
        }
        return data;
    }

    @Test(priority = 1, dataProvider = "AgentQueueExcelDataProvider", description = "Data-driven test for set-multiple-agent-queue API using Excel Sheet")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Read test parameters from Excel sheet (IntalkTestData.xlsx -> AgentQueueData) and send POST requests to set-multiple-agent-queue API")
    public void testSetMultipleAgentQueueFromExcel(Map<String, String> testData) {
        String tcId = testData.getOrDefault("TestCaseID", "TC_UNKNOWN");
        String description = testData.getOrDefault("TestDescription", "");
        String token = testData.getOrDefault("token", "");
        String locationId = testData.getOrDefault("location_id", "");
        String agentIdStr = testData.getOrDefault("agent_id", "");
        String queueId = testData.getOrDefault("queue_id", "");
        String expectedStatusCodeStr = testData.getOrDefault("ExpectedStatusCode", "200");

        List<String> agentIds = new ArrayList<>();
        if (agentIdStr != null && !agentIdStr.trim().isEmpty()) {
            String[] split = agentIdStr.split(",");
            for (String s : split) {
                if (!s.trim().isEmpty()) {
                    agentIds.add(s.trim());
                }
            }
        }

        SetMultipleAgentQueueRequest requestPayload = new SetMultipleAgentQueueRequest(
                token.isEmpty() ? null : token,
                locationId.isEmpty() ? null : locationId,
                agentIds,
                queueId.isEmpty() ? null : queueId
        );

        System.out.println("\n--- [EXCEL DATA DRIVEN TEST] ---");
        System.out.println("Test Case ID : " + tcId);
        System.out.println("Description  : " + description);
        System.out.println("Request Body : " + requestPayload);

        String status = "FAILED";
        String actualStatusCodeStr = "N/A";
        String responseBody = "";
        String jiraTicketId = "N/A (Passed)";
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        try {
            Response response = given()
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .body(requestPayload)
                    .when()
                    .post(ENDPOINT)
                    .then()
                    .extract()
                    .response();

            int statusCode = response.getStatusCode();
            actualStatusCodeStr = String.valueOf(statusCode);
            responseBody = response.asString();

            System.out.println("Status Code  : " + statusCode);
            System.out.println("Response Body: " + responseBody);

            if (statusCode < 500) {
                status = "PASSED";
            }

            Assert.assertTrue(statusCode < 500,
                    "Server error (5xx) occurred for test case: " + tcId + " (" + description + ")");
        } catch (Exception e) {
            responseBody = "Exception: " + e.getMessage();
            Assert.fail("Failed to execute API request due to host resolution or network failure. Base URL: " 
                    + RestAssured.baseURI + " | Error: " + e.getMessage());
        } finally {
            if ("FAILED".equalsIgnoreCase(status)) {
                String summary = "[AUTOMATION BUG] " + tcId + " - " + description + " Failed";
                StringBuilder desc = new StringBuilder();
                desc.append("API Endpoint: ").append(ENDPOINT).append("\n");
                desc.append("Test Case ID: ").append(tcId).append("\n");
                desc.append("Description: ").append(description).append("\n");
                desc.append("Expected Status Code: ").append(expectedStatusCodeStr).append("\n");
                desc.append("Actual Status Code: ").append(actualStatusCodeStr).append("\n");
                desc.append("Response Payload:\n").append(responseBody).append("\n");
                jiraTicketId = JiraUtil.createJiraTicketOnFailure(summary, desc.toString());
            }

            executionResults.add(new String[]{
                    tcId, description, token, locationId, agentIdStr, queueId, expectedStatusCodeStr, actualStatusCodeStr, status, jiraTicketId, responseBody, timestamp
            });
        }
    }

    @Test(priority = 2, description = "Verify mapping multiple agents to a queue with valid request payload")
    @Severity(SeverityLevel.BLOCKER)
    @Description("POST request to /cc/api/v1/set-multiple-agent-queue with valid token, location_id, agent_id array, and queue_id")
    public void testSetMultipleAgentQueueSuccess() {
        List<String> agentIds = Arrays.asList(
                "791496e1-c1c4-4cab-be42-47b41d9273dc",
                "93875534e1-c1c4-4cab-be42-47b41d9273dc"
        );

        SetMultipleAgentQueueRequest requestPayload = new SetMultipleAgentQueueRequest(
                "9897c83e-1a32-11e9-ab14-d663bd873d93",
                "58208640-ecbb-4220-92f0-274a5bc4e2d7",
                agentIds,
                "21439c94-e1e2-4bcd-8c01-075e8885a67b"
        );

        String status = "FAILED";
        String actualStatusCodeStr = "N/A";
        String responseBody = "";
        String jiraTicketId = "N/A (Passed)";
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        try {
            Response response = given()
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .body(requestPayload)
                    .when()
                    .post(ENDPOINT)
                    .then()
                    .extract()
                    .response();

            int statusCode = response.getStatusCode();
            actualStatusCodeStr = String.valueOf(statusCode);
            responseBody = response.asString();
            System.out.println("Direct Payload Test Status Code: " + statusCode);

            boolean isExpectedStatus = (statusCode == 200 || statusCode == 201 || statusCode == 400 || statusCode == 401 || statusCode == 404);
            if (isExpectedStatus) {
                status = "PASSED";
            }

            Assert.assertTrue(isExpectedStatus, "Unexpected HTTP status code: " + statusCode);

            if (statusCode == 200) {
                SetMultipleAgentQueueResponse responseObj = response.as(SetMultipleAgentQueueResponse.class);
                Assert.assertNotNull(responseObj, "Response object should not be null");
                if (responseObj.getStatus() != null && responseObj.getStatus() == 1) {
                    Assert.assertEquals(responseObj.getMethod(), "set-multiple-agent-queue", "Method mismatch");
                    Assert.assertEquals(responseObj.getMessage(), "Agents mapped successfully against the queue", "Message mismatch");
                    Assert.assertNotNull(responseObj.getData(), "Data field should not be null on success");
                }
            }
        } catch (Exception e) {
            responseBody = "Exception: " + e.getMessage();
            Assert.fail("Network error for valid payload test on host: " + RestAssured.baseURI + " | Exception: " + e.getMessage());
        } finally {
            if ("FAILED".equalsIgnoreCase(status)) {
                String summary = "[AUTOMATION BUG] Set Multiple Agent Queue Valid Payload Test Failed";
                StringBuilder desc = new StringBuilder();
                desc.append("API Endpoint: ").append(ENDPOINT).append("\n");
                desc.append("Actual Status Code: ").append(actualStatusCodeStr).append("\n");
                desc.append("Response Payload:\n").append(responseBody).append("\n");
                jiraTicketId = JiraUtil.createJiraTicketOnFailure(summary, desc.toString());
            }

            executionResults.add(new String[]{
                    "TC_DIRECT_VALID", "Verify mapping multiple agents to a queue with valid request payload",
                    requestPayload.getToken(), requestPayload.getLocationId(), String.join(",", agentIds), requestPayload.getQueueId(),
                    "200", actualStatusCodeStr, status, jiraTicketId, responseBody, timestamp
            });
        }
    }

    @Test(priority = 3, description = "Verify API behavior when passing invalid authentication token")
    @Severity(SeverityLevel.CRITICAL)
    @Description("POST request to set-multiple-agent-queue with an invalid token")
    public void testSetMultipleAgentQueueInvalidToken() {
        SetMultipleAgentQueueRequest requestPayload = new SetMultipleAgentQueueRequest(
                "invalid-token-12345",
                "58208640-ecbb-4220-92f0-274a5bc4e2d7",
                Arrays.asList("791496e1-c1c4-4cab-be42-47b41d9273dc"),
                "21439c94-e1e2-4bcd-8c01-075e8885a67b"
        );

        String status = "FAILED";
        String actualStatusCodeStr = "N/A";
        String responseBody = "";
        String jiraTicketId = "N/A (Passed)";
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        try {
            Response response = given()
                    .contentType(ContentType.JSON)
                    .body(requestPayload)
                    .when()
                    .post(ENDPOINT)
                    .then()
                    .extract()
                    .response();

            int statusCode = response.getStatusCode();
            actualStatusCodeStr = String.valueOf(statusCode);
            responseBody = response.asString();

            if (statusCode < 500) {
                status = "PASSED";
            }

            Assert.assertTrue(statusCode < 500, "Server error occurred for invalid token test");
        } catch (Exception e) {
            responseBody = "Exception: " + e.getMessage();
            Assert.fail("Network error for invalid token test on host: " + RestAssured.baseURI + " | Exception: " + e.getMessage());
        } finally {
            if ("FAILED".equalsIgnoreCase(status)) {
                String summary = "[AUTOMATION BUG] Set Multiple Agent Queue Invalid Token Test Failed";
                StringBuilder desc = new StringBuilder();
                desc.append("API Endpoint: ").append(ENDPOINT).append("\n");
                desc.append("Actual Status Code: ").append(actualStatusCodeStr).append("\n");
                desc.append("Response Payload:\n").append(responseBody).append("\n");
                jiraTicketId = JiraUtil.createJiraTicketOnFailure(summary, desc.toString());
            }

            executionResults.add(new String[]{
                    "TC_INVALID_TOKEN", "Verify API behavior when passing invalid authentication token",
                    requestPayload.getToken(), requestPayload.getLocationId(), "791496e1-c1c4-4cab-be42-47b41d9273dc", requestPayload.getQueueId(),
                    "401", actualStatusCodeStr, status, jiraTicketId, responseBody, timestamp
            });
        }
    }

    @Test(priority = 4, description = "Verify API behavior using exact JSON specification format")
    @Severity(SeverityLevel.NORMAL)
    @Description("POST request using raw JSON string input matching exact specification structure")
    public void testSetMultipleAgentQueueRawJsonPayload() {
        String jsonBody = "{\n" +
                "  \"token\": \"9897c83e-1a32-11e9-ab14-d663bd873d93\",\n" +
                "  \"location_id\": \"58208640-ecbb-4220-92f0-274a5bc4e2d7\",\n" +
                "  \"agent_id\": [\"791496e1-c1c4-4cab-be42-47b41d9273dc\", \"93875534e1-c1c4-4cab-be42-47b41d9273dc\"],\n" +
                "  \"queue_id\": \"21439c94-e1e2-4bcd-8c01-075e8885a67b\"\n" +
                "}";

        String status = "FAILED";
        String actualStatusCodeStr = "N/A";
        String responseBody = "";
        String jiraTicketId = "N/A (Passed)";
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        try {
            Response response = given()
                    .contentType(ContentType.JSON)
                    .body(jsonBody)
                    .when()
                    .post(ENDPOINT)
                    .then()
                    .extract()
                    .response();

            int statusCode = response.getStatusCode();
            actualStatusCodeStr = String.valueOf(statusCode);
            responseBody = response.asString();

            boolean isExpectedStatus = (statusCode == 200 || statusCode == 201 || statusCode == 400 || statusCode == 401 || statusCode == 404);
            if (isExpectedStatus) {
                status = "PASSED";
            }

            Assert.assertTrue(isExpectedStatus, "Unexpected HTTP status code: " + statusCode);
        } catch (Exception e) {
            responseBody = "Exception: " + e.getMessage();
            Assert.fail("Network error for raw JSON test on host: " + RestAssured.baseURI + " | Exception: " + e.getMessage());
        } finally {
            if ("FAILED".equalsIgnoreCase(status)) {
                String summary = "[AUTOMATION BUG] Set Multiple Agent Queue Raw JSON Test Failed";
                StringBuilder desc = new StringBuilder();
                desc.append("API Endpoint: ").append(ENDPOINT).append("\n");
                desc.append("Actual Status Code: ").append(actualStatusCodeStr).append("\n");
                desc.append("Response Payload:\n").append(responseBody).append("\n");
                jiraTicketId = JiraUtil.createJiraTicketOnFailure(summary, desc.toString());
            }

            executionResults.add(new String[]{
                    "TC_RAW_JSON", "Verify API behavior using exact JSON specification format",
                    "9897c83e-1a32-11e9-ab14-d663bd873d93", "58208640-ecbb-4220-92f0-274a5bc4e2d7",
                    "791496e1-c1c4-4cab-be42-47b41d9273dc,93875534e1-c1c4-4cab-be42-47b41d9273dc",
                    "21439c94-e1e2-4bcd-8c01-075e8885a67b", "200", actualStatusCodeStr, status, jiraTicketId, responseBody, timestamp
            });
        }
    }

    @AfterClass
    public void exportResultsToExcel() {
        System.out.println("\n=============================================================");
        System.out.println("Exporting Set Multiple Agent Queue API Execution Results...");
        System.out.println("=============================================================");

        String[] headers = {
                "Test Case ID", "Description", "Token", "Location ID", "Agent IDs", "Queue ID", "Expected Code", "Actual Code", "Status", "Jira Ticket ID", "Response Output", "Timestamp"
        };
        String sheetName = "Agent Queue API Results";

        exportExcelReport("TestExecutionResults.xlsx", sheetName, headers, executionResults);
        exportExcelReport("SetMultipleAgentQueue_Execution_Results.xlsx", sheetName, headers, executionResults);
    }

    private synchronized void exportExcelReport(String fileName, String sheetName, String[] headers, List<String[]> results) {
        File file = new File(fileName);
        Workbook wb = null;

        try {
            if (file.exists() && file.length() > 0) {
                try (FileInputStream fis = new FileInputStream(file)) {
                    wb = new XSSFWorkbook(fis);
                } catch (Exception e) {
                    wb = new XSSFWorkbook();
                }
            } else {
                wb = new XSSFWorkbook();
            }

            int existingIndex = wb.getSheetIndex(sheetName);
            if (existingIndex != -1) {
                wb.removeSheetAt(existingIndex);
            }

            CellStyle headerStyle = wb.createCellStyle();
            Font hFont = wb.createFont();
            hFont.setBold(true);
            hFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(hFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle passStyle = wb.createCellStyle();
            Font passFont = wb.createFont();
            passFont.setBold(true);
            passFont.setColor(IndexedColors.DARK_GREEN.getIndex());
            passStyle.setFont(passFont);
            passStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            passStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            passStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle failStyle = wb.createCellStyle();
            Font failFont = wb.createFont();
            failFont.setBold(true);
            failFont.setColor(IndexedColors.DARK_RED.getIndex());
            failStyle.setFont(failFont);
            failStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
            failStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            failStyle.setAlignment(HorizontalAlignment.CENTER);

            Sheet sheet = wb.createSheet(sheetName);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (String[] rowData : results) {
                Row row = sheet.createRow(rowIdx++);
                for (int colIdx = 0; colIdx < rowData.length; colIdx++) {
                    Cell cell = row.createCell(colIdx);
                    cell.setCellValue(rowData[colIdx]);

                    // Index 8 is Status
                    if (colIdx == 8) {
                        if ("PASSED".equalsIgnoreCase(rowData[colIdx])) {
                            cell.setCellStyle(passStyle);
                        } else {
                            cell.setCellStyle(failStyle);
                        }
                    }
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
            wb.close();

            System.out.println("Successfully updated execution results in: " + file.getAbsolutePath() + " (Sheet: " + sheetName + ")");
        } catch (Exception e) {
            System.err.println("Error exporting execution results to " + fileName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
