package com.intalk.api;

import com.intalk.model.SetMultipleAgentQueueRequest;
import com.intalk.utils.JiraUtil;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Epic("Intalk API Automation")
@Feature("Set Multiple Agent Queue API Performance Testing")
public class SetMultipleAgentQueuePerformanceTest {

    private static final String DEFAULT_BASE_URL = "https://qapublic.intalk.cc";
    private static final String ENDPOINT = "/cc/api/v1/set-multiple-agent-queue";

    private int concurrency = 20;
    private int totalRequests = 100;
    private String baseUrl;

    @BeforeClass
    public void setupPerformanceConfig() {
        baseUrl = System.getProperty("baseUrl");
        if (baseUrl == null || baseUrl.trim().isEmpty() || baseUrl.contains("myenvironment.intalk.io")) {
            baseUrl = DEFAULT_BASE_URL;
        }
        RestAssured.baseURI = baseUrl;

        String threadsProp = System.getProperty("threads");
        if (threadsProp != null && !threadsProp.trim().isEmpty()) {
            try {
                concurrency = Integer.parseInt(threadsProp.trim());
            } catch (Exception ignored) {}
        }

        String requestsProp = System.getProperty("totalRequests");
        if (requestsProp != null && !requestsProp.trim().isEmpty()) {
            try {
                totalRequests = Integer.parseInt(requestsProp.trim());
            } catch (Exception ignored) {}
        }

        System.out.println("\n=============================================================");
        System.out.println("   SET MULTIPLE AGENT QUEUE API PERFORMANCE TEST CONFIG      ");
        System.out.println("=============================================================");
        System.out.println("Target Base URI   : " + RestAssured.baseURI + ENDPOINT);
        System.out.println("Concurrent Threads: " + concurrency);
        System.out.println("Total Requests    : " + totalRequests);
        System.out.println("=============================================================\n");
    }

    @Test(description = "Execute multi-threaded load test on set-multiple-agent-queue API")
    @Description("Simulate concurrent user load on set-multiple-agent-queue API and record latency percentiles (p50, p90, p95, p99) and throughput (RPS)")
    public void testSetMultipleAgentQueuePerformance() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(concurrency);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(totalRequests);

        List<RequestResult> results = Collections.synchronizedList(new ArrayList<>());

        List<String> sampleAgentIds = Arrays.asList(
                "791496e1-c1c4-4cab-be42-47b41d9273dc",
                "93875534e1-c1c4-4cab-be42-47b41d9273dc"
        );

        long overallStartTime = System.nanoTime();

        for (int i = 0; i < totalRequests; i++) {
            final int requestId = i + 1;
            executor.submit(() -> {
                try {
                    startLatch.await(); // Synchronize start of all threads

                    SetMultipleAgentQueueRequest payload = new SetMultipleAgentQueueRequest(
                            "9897c83e-1a32-11e9-ab14-d663bd873d93",
                            "58208640-ecbb-4220-92f0-274a5bc4e2d7",
                            sampleAgentIds,
                            "21439c94-e1e2-4bcd-8c01-075e8885a67b"
                    );

                    long reqStart = System.nanoTime();
                    Response response = RestAssured.given()
                            .contentType(ContentType.JSON)
                            .accept(ContentType.JSON)
                            .body(payload)
                            .when()
                            .post(ENDPOINT)
                            .then()
                            .extract()
                            .response();
                    long reqEnd = System.nanoTime();

                    long latencyMs = TimeUnit.NANOSECONDS.toMillis(reqEnd - reqStart);
                    int statusCode = response.getStatusCode();
                    boolean isSuccess = (statusCode < 500);

                    results.add(new RequestResult(requestId, Thread.currentThread().getName(), latencyMs, statusCode, isSuccess, new Date()));
                } catch (Exception e) {
                    long latencyMs = 0;
                    results.add(new RequestResult(requestId, Thread.currentThread().getName(), latencyMs, 500, false, new Date()));
                } finally {
                    finishLatch.countDown();
                }
            });
        }

        // Release all worker threads simultaneously
        startLatch.countDown();

        // Wait for all requests to finish
        boolean completedInTime = finishLatch.await(5, TimeUnit.MINUTES);
        long overallEndTime = System.nanoTime();

        executor.shutdown();

        double totalDurationSec = (overallEndTime - overallStartTime) / 1_000_000_000.0;
        processAndReportPerformanceResults(results, totalDurationSec);

        Assert.assertTrue(completedInTime, "Performance test timed out before executing all requests.");
    }

    private void processAndReportPerformanceResults(List<RequestResult> results, double totalDurationSec) {
        if (results.isEmpty()) {
            System.err.println("No performance test results recorded!");
            return;
        }

        List<Long> latencies = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        Map<Integer, Integer> statusDistribution = new HashMap<>();

        for (RequestResult r : results) {
            latencies.add(r.latencyMs);
            statusDistribution.put(r.statusCode, statusDistribution.getOrDefault(r.statusCode, 0) + 1);
            if (r.isSuccess) {
                successCount++;
            } else {
                failureCount++;
            }
        }

        Collections.sort(latencies);

        long minLatency = latencies.get(0);
        long maxLatency = latencies.get(latencies.size() - 1);
        double avgLatency = latencies.stream().mapToLong(Long::longValue).average().orElse(0.0);

        long p50 = getPercentile(latencies, 50);
        long p90 = getPercentile(latencies, 90);
        long p95 = getPercentile(latencies, 95);
        long p99 = getPercentile(latencies, 99);

        double throughputRps = totalDurationSec > 0 ? (results.size() / totalDurationSec) : 0.0;
        double successRate = (results.size() > 0) ? ((double) successCount / results.size() * 100.0) : 0.0;

        System.out.println("\n=============================================================");
        System.out.println("   PERFORMANCE TEST SUMMARY RESULTS - SET MULTIPLE AGENT QUEUE");
        System.out.println("=============================================================");
        System.out.println(String.format("Total Requests Executed: %d", results.size()));
        System.out.println(String.format("Total Load Test Duration: %.2f seconds", totalDurationSec));
        System.out.println(String.format("Throughput (RPS)       : %.2f req/sec", throughputRps));
        System.out.println(String.format("Success Rate           : %.1f%% (%d Passed / %d Failed)", successRate, successCount, failureCount));
        System.out.println("-------------------------------------------------------------");
        System.out.println(String.format("Min Latency            : %d ms", minLatency));
        System.out.println(String.format("Max Latency            : %d ms", maxLatency));
        System.out.println(String.format("Average Latency        : %.2f ms", avgLatency));
        System.out.println("-------------------------------------------------------------");
        System.out.println(String.format("p50 (Median Latency)   : %d ms", p50));
        System.out.println(String.format("p90 Latency            : %d ms", p90));
        System.out.println(String.format("p95 Latency            : %d ms", p95));
        System.out.println(String.format("p99 Latency            : %d ms", p99));
        System.out.println("-------------------------------------------------------------");
        System.out.println("HTTP Status Code Breakdown: " + statusDistribution);
        System.out.println("=============================================================\n");

        if (failureCount > 0) {
            String bugSummary = "[PERFORMANCE BUG] High Error Rate on Set Multiple Agent Queue API";
            String bugDesc = String.format("Performance Test executed with %d threads and %d requests.\nThroughput: %.2f RPS\nFailure Rate: %d failed out of %d requests.\nStatus Distribution: %s",
                    concurrency, totalRequests, throughputRps, failureCount, results.size(), statusDistribution.toString());
            JiraUtil.createJiraTicketOnFailure(bugSummary, bugDesc);
        }

        exportPerformanceExcelReport(results, concurrency, totalRequests, totalDurationSec, throughputRps, successRate, minLatency, maxLatency, avgLatency, p50, p90, p95, p99);
    }

    private long getPercentile(List<Long> sortedLatencies, double percentile) {
        if (sortedLatencies.isEmpty()) return 0;
        int index = (int) Math.ceil((percentile / 100.0) * sortedLatencies.size()) - 1;
        index = Math.max(0, Math.min(index, sortedLatencies.size() - 1));
        return sortedLatencies.get(index);
    }

    private void exportPerformanceExcelReport(List<RequestResult> results, int threads, int reqCount, double totalSec, double rps, double successPct,
                                               long minMs, long maxMs, double avgMs, long p50Ms, long p90Ms, long p95Ms, long p99Ms) {
        String[] fileNames = {"Performance_Test_Results.xlsx", "TestExecutionResults.xlsx"};
        String sheetName = "Agent Queue Performance";

        for (String fileName : fileNames) {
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

                Sheet sheet = wb.createSheet(sheetName);

                // Styles
                CellStyle headerStyle = wb.createCellStyle();
                Font hFont = wb.createFont();
                hFont.setBold(true);
                hFont.setColor(IndexedColors.WHITE.getIndex());
                headerStyle.setFont(hFont);
                headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                headerStyle.setAlignment(HorizontalAlignment.CENTER);

                CellStyle sectionStyle = wb.createCellStyle();
                Font sFont = wb.createFont();
                sFont.setBold(true);
                sFont.setColor(IndexedColors.WHITE.getIndex());
                sectionStyle.setFont(sFont);
                sectionStyle.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
                sectionStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                CellStyle passStyle = wb.createCellStyle();
                Font passFont = wb.createFont();
                passFont.setBold(true);
                passFont.setColor(IndexedColors.DARK_GREEN.getIndex());
                passStyle.setFont(passFont);
                passStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                passStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                CellStyle failStyle = wb.createCellStyle();
                Font failFont = wb.createFont();
                failFont.setBold(true);
                failFont.setColor(IndexedColors.DARK_RED.getIndex());
                failStyle.setFont(failFont);
                failStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
                failStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                // Section 1: Load Test Executive Metrics
                Row r0 = sheet.createRow(0);
                Cell c0 = r0.createCell(0);
                c0.setCellValue("Set Multiple Agent Queue API - Performance Load Summary");
                c0.setCellStyle(headerStyle);

                Object[][] summaryData = {
                        {"Concurrent Virtual Users (Threads)", threads},
                        {"Total Requests Executed", reqCount},
                        {"Total Duration (sec)", String.format("%.2f", totalSec)},
                        {"Throughput (Requests Per Second)", String.format("%.2f req/sec", rps)},
                        {"Success Rate", String.format("%.1f%%", successPct)},
                        {"Min Latency (ms)", minMs},
                        {"Max Latency (ms)", maxMs},
                        {"Average Latency (ms)", String.format("%.2f", avgMs)},
                        {"50th Percentile (p50 / Median)", p50Ms + " ms"},
                        {"90th Percentile (p90)", p90Ms + " ms"},
                        {"95th Percentile (p95)", p95Ms + " ms"},
                        {"99th Percentile (p99)", p99Ms + " ms"}
                };

                int rowIdx = 2;
                Row sHead = sheet.createRow(1);
                sHead.createCell(0).setCellValue("Performance Metric");
                sHead.getCell(0).setCellStyle(sectionStyle);
                sHead.createCell(1).setCellValue("Value");
                sHead.getCell(1).setCellStyle(sectionStyle);

                for (Object[] row : summaryData) {
                    Row r = sheet.createRow(rowIdx++);
                    r.createCell(0).setCellValue(row[0].toString());
                    r.createCell(1).setCellValue(row[1].toString());
                }

                // Section 2: Individual Request Log Table
                rowIdx += 2;
                Row tableHeader = sheet.createRow(rowIdx++);
                String[] headers = {"Req #", "Worker Thread", "Latency (ms)", "Status Code", "Status", "Timestamp"};
                for (int i = 0; i < headers.length; i++) {
                    Cell c = tableHeader.createCell(i);
                    c.setCellValue(headers[i]);
                    c.setCellStyle(headerStyle);
                }

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
                for (RequestResult res : results) {
                    Row r = sheet.createRow(rowIdx++);
                    r.createCell(0).setCellValue(res.requestId);
                    r.createCell(1).setCellValue(res.threadName);
                    r.createCell(2).setCellValue(res.latencyMs);
                    r.createCell(3).setCellValue(res.statusCode);

                    Cell stCell = r.createCell(4);
                    stCell.setCellValue(res.isSuccess ? "PASSED" : "FAILED");
                    stCell.setCellStyle(res.isSuccess ? passStyle : failStyle);

                    r.createCell(5).setCellValue(sdf.format(res.timestamp));
                }

                for (int i = 0; i < 6; i++) {
                    sheet.autoSizeColumn(i);
                }

                try (FileOutputStream fos = new FileOutputStream(file)) {
                    wb.write(fos);
                }
                wb.close();

                System.out.println("Performance Report updated in: " + file.getAbsolutePath() + " (Sheet: " + sheetName + ")");
            } catch (Exception e) {
                System.err.println("Error saving performance report to " + fileName + ": " + e.getMessage());
            }
        }
    }

    private static class RequestResult {
        int requestId;
        String threadName;
        long latencyMs;
        int statusCode;
        boolean isSuccess;
        Date timestamp;

        RequestResult(int requestId, String threadName, long latencyMs, int statusCode, boolean isSuccess, Date timestamp) {
            this.requestId = requestId;
            this.threadName = threadName;
            this.latencyMs = latencyMs;
            this.statusCode = statusCode;
            this.isSuccess = isSuccess;
            this.timestamp = timestamp;
        }
    }
}
