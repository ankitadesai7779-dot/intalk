package com.intalk.utils;

import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class AllureListener implements ITestListener {

    @Attachment(value = "{0}", type = "image/png")
    public static byte[] saveScreenshot(String name) {
        try {
            WebDriver driver = DriverManager.getDriver();
            if (driver != null) {
                byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                try {
                    java.io.File dir = new java.io.File("target/screenshots");
                    if (!dir.exists()) dir.mkdirs();
                    String cleanName = name.replaceAll("[^a-zA-Z0-9_-]", "_");
                    java.nio.file.Files.write(java.nio.file.Paths.get("target/screenshots/" + cleanName + ".png"), bytes);
                } catch (Exception ignored) {}
                return bytes;
            }
        } catch (Exception e) {
            System.err.println("Could not capture screenshot: " + e.getMessage());
        }
        return new byte[0];
    }

    @Attachment(value = "Failure Screenshot", type = "image/png")
    public static byte[] saveScreenshotOnFailure() {
        return saveScreenshot("Failure_Screenshot");
    }

    @Attachment(value = "Page Source", type = "text/html")
    public static String savePageSource() {
        try {
            WebDriver driver = DriverManager.getDriver();
            if (driver != null) {
                return driver.getPageSource();
            }
        } catch (Exception e) {
            System.err.println("Could not capture page source for Allure: " + e.getMessage());
        }
        return "";
    }

    @Attachment(value = "{0}", type = "text/plain")
    public static String saveTextLog(String message) {
        return message;
    }

    @Override
    public void onTestFailure(ITestResult result) {
        saveScreenshotOnFailure();
        savePageSource();
        saveTextLog(result.getName() + " failed: " + result.getThrowable().getMessage());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        saveTextLog(result.getName() + " passed successfully.");
    }
}
