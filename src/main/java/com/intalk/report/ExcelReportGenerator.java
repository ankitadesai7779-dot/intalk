package com.intalk.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ExcelReportGenerator {
    public static void main(String[] args) throws Exception {
        File resultsDir = new File(args.length > 0 ? args[0] : "target/allure-results");
        File outFile = new File(args.length > 1 ? args[1] : "target/test-report.xlsx");

        if (!resultsDir.exists() || !resultsDir.isDirectory()) {
            System.err.println("Allure results directory not found: " + resultsDir.getAbsolutePath());
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        List<TestCase> cases = new ArrayList<>();

        File[] files = resultsDir.listFiles((d, name) -> name.endsWith("-result.json"));
        if (files == null) files = new File[0];

        for (File f : files) {
            JsonNode root = mapper.readTree(f);
            String uuid = root.path("uuid").asText("");
            String title = root.path("name").asText(root.path("fullName").asText(""));
            String status = root.path("status").asText("unknown");

            long durationMs = 0;
            File container = new File(resultsDir, uuid + "-container.json");
            if (container.exists()) {
                try {
                    JsonNode cont = mapper.readTree(container);
                    long start = cont.path("start").asLong(0L);
                    long stop = cont.path("stop").asLong(0L);
                    if (start > 0 && stop > 0) durationMs = stop - start;
                } catch (Exception ignored) {
                }
            }

            // Try to find first image attachment for this result
            String imagePath = null;
            JsonNode attachments = root.path("attachments");
            if (attachments.isArray()) {
                for (JsonNode a : attachments) {
                    String src = a.path("source").asText(null);
                    if (src != null) {
                        File img = new File(resultsDir, src);
                        if (img.exists()) { imagePath = img.getAbsolutePath(); break; }
                    }
                }
            }

            cases.add(new TestCase(title, status, durationMs, imagePath));
        }

        // Build Excel
        try (Workbook wb = new XSSFWorkbook()) {
            CreationHelper helper = wb.getCreationHelper();

            // Summary sheet
            Sheet summary = wb.createSheet("Summary");
            Row s0 = summary.createRow(0);
            s0.createCell(0).setCellValue("Total Tests");
            s0.createCell(1).setCellValue(cases.size());
            Row s1 = summary.createRow(1);
            long passed = cases.stream().filter(c -> "passed".equalsIgnoreCase(c.status)).count();
            long failed = cases.size() - passed;
            s1.createCell(0).setCellValue("Passed");
            s1.createCell(1).setCellValue(passed);
            Row s2 = summary.createRow(2);
            s2.createCell(0).setCellValue("Failed");
            s2.createCell(1).setCellValue(failed);

            // Campaign sheet
            Sheet camp = wb.createSheet("Campaign");
            Row header = camp.createRow(0);
            header.createCell(0).setCellValue("Test Case Title");
            header.createCell(1).setCellValue("Status");
            header.createCell(2).setCellValue("Execution Time (ms)");
            header.createCell(3).setCellValue("Screenshot");

            int rowIdx = 1;
            Drawing<?> drawing = camp.createDrawingPatriarch();
            for (TestCase tc : cases) {
                Row r = camp.createRow(rowIdx);
                r.createCell(0).setCellValue(tc.title);
                r.createCell(1).setCellValue(tc.status);
                r.createCell(2).setCellValue(tc.durationMs);

                if (tc.imagePath != null) {
                    try (InputStream is = new FileInputStream(tc.imagePath)) {
                        byte[] bytes = IOUtils.toByteArray(is);
                        int pictureType = detectPictureType(bytes);
                        if (pictureType != -1) {
                            int idxPic = wb.addPicture(bytes, pictureType);
                            ClientAnchor anchor = helper.createClientAnchor();
                            anchor.setCol1(3);
                            anchor.setRow1(rowIdx);
                            anchor.setCol2(4);
                            anchor.setRow2(rowIdx + 1);
                            Picture pict = drawing.createPicture(anchor, idxPic);
                            pict.resize(1.0);
                        }
                    } catch (Exception e) {
                        // ignore image errors
                    }
                }
                rowIdx++;
            }

            // Autosize
            for (int i = 0; i < 4; i++) camp.autoSizeColumn(i);

            // Ensure parent exists
            outFile.getParentFile().mkdirs();
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                wb.write(fos);
            }
        }

        System.out.println("Excel report created: " + outFile.getAbsolutePath());
    }

    private static int detectPictureType(byte[] bytes) {
        if (bytes.length > 4 && bytes[0] == (byte)0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47) return Workbook.PICTURE_TYPE_PNG;
        if (bytes.length > 3 && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8) return Workbook.PICTURE_TYPE_JPEG;
        // GIF constant is not defined in some POI versions; treat GIF as PNG fallback
        if (bytes.length > 3 && bytes[0] == 'G' && bytes[1] == 'I' && bytes[2] == 'F') return Workbook.PICTURE_TYPE_PNG;
        return -1;
    }

    private static class TestCase {
        String title;
        String status;
        long durationMs;
        String imagePath;

        TestCase(String title, String status, long durationMs, String imagePath) {
            this.title = title;
            this.status = status;
            this.durationMs = durationMs;
            this.imagePath = imagePath;
        }
    }
}
