package com.intalk.api;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class CreateAgentQueueExcelData {

    public static void main(String[] args) {
        String excelFilePath = "src/test/resources/IntalkTestData.xlsx";
        File file = new File(excelFilePath);

        Workbook workbook;
        try {
            if (file.exists()) {
                FileInputStream fis = new FileInputStream(file);
                workbook = new XSSFWorkbook(fis);
                fis.close();
            } else {
                workbook = new XSSFWorkbook();
            }

            String sheetName = "AgentQueueData";
            Sheet existingSheet = workbook.getSheet(sheetName);
            if (existingSheet != null) {
                int sheetIndex = workbook.getSheetIndex(existingSheet);
                workbook.removeSheetAt(sheetIndex);
            }

            Sheet sheet = workbook.createSheet(sheetName);

            String[] headers = {
                    "TestCaseID", "TestDescription", "token", "location_id", "agent_id", "queue_id", "ExpectedStatusCode", "ExpectedStatusFlag", "ExpectedMessage"
            };

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            Object[][] testData = {
                    {
                            "TC01_SUCCESS",
                            "Map multiple valid agents to queue",
                            "9897c83e-1a32-11e9-ab14-d663bd873d93",
                            "58208640-ecbb-4220-92f0-274a5bc4e2d7",
                            "791496e1-c1c4-4cab-be42-47b41d9273dc,93875534e1-c1c4-4cab-be42-47b41d9273dc",
                            "21439c94-e1e2-4bcd-8c01-075e8885a67b",
                            "200",
                            "1",
                            "Agents mapped successfully against the queue"
                    },
                    {
                            "TC02_INVALID_TOKEN",
                            "Submit request with invalid API token",
                            "invalid_token_xyz_123",
                            "58208640-ecbb-4220-92f0-274a5bc4e2d7",
                            "791496e1-c1c4-4cab-be42-47b41d9273dc,93875534e1-c1c4-4cab-be42-47b41d9273dc",
                            "21439c94-e1e2-4bcd-8c01-075e8885a67b",
                            "401",
                            "-1",
                            "Invalid token"
                    },
                    {
                            "TC03_MISSING_QUEUE_ID",
                            "Submit request with missing queue_id",
                            "9897c83e-1a32-11e9-ab14-d663bd873d93",
                            "58208640-ecbb-4220-92f0-274a5bc4e2d7",
                            "791496e1-c1c4-4cab-be42-47b41d9273dc",
                            "",
                            "400",
                            "-1",
                            "Error Message"
                    },
                    {
                            "TC04_EMPTY_AGENTS",
                            "Submit request with empty agent array",
                            "9897c83e-1a32-11e9-ab14-d663bd873d93",
                            "58208640-ecbb-4220-92f0-274a5bc4e2d7",
                            "",
                            "21439c94-e1e2-4bcd-8c01-075e8885a67b",
                            "400",
                            "-1",
                            "Error Message"
                    },
                    {
                            "TC05_SINGLE_AGENT",
                            "Map a single agent to queue",
                            "9897c83e-1a32-11e9-ab14-d663bd873d93",
                            "58208640-ecbb-4220-92f0-274a5bc4e2d7",
                            "791496e1-c1c4-4cab-be42-47b41d9273dc",
                            "21439c94-e1e2-4bcd-8c01-075e8885a67b",
                            "200",
                            "1",
                            "Agents mapped successfully against the queue"
                    }
            };

            int rowNum = 1;
            for (Object[] rowData : testData) {
                Row row = sheet.createRow(rowNum++);
                for (int colNum = 0; colNum < rowData.length; colNum++) {
                    Cell cell = row.createCell(colNum);
                    cell.setCellValue(rowData[colNum].toString());
                }
            }

            FileOutputStream fos = new FileOutputStream(excelFilePath);
            workbook.write(fos);
            fos.close();
            workbook.close();

            System.out.println("Excel sheet 'AgentQueueData' created successfully in: " + excelFilePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
