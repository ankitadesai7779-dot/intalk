package com.intalk.utils;

import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.text.SimpleDateFormat;
import java.util.Date;

public class JiraListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        String className = result.getTestClass().getRealClass().getSimpleName();
        String methodName = result.getName();
        String summary = "[AUTOMATION BUG] " + className + "." + methodName + " Failed";

        StringBuilder description = new StringBuilder();
        description.append("Test Execution Failure Report\n");
        description.append("--------------------------------------------------\n");
        description.append("Test Class: ").append(className).append("\n");
        description.append("Test Method: ").append(methodName).append("\n");
        description.append("Execution Time: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append("\n");

        try {
            WebDriver driver = DriverManager.getDriver();
            if (driver != null) {
                description.append("Target Page URL: ").append(driver.getCurrentUrl()).append("\n");
            }
        } catch (Exception ignored) {}

        if (result.getThrowable() != null) {
            description.append("\nError Message: ").append(result.getThrowable().getMessage()).append("\n\n");
            description.append("Stack Trace:\n");
            StackTraceElement[] stack = result.getThrowable().getStackTrace();
            for (int i = 0; i < Math.min(10, stack.length); i++) {
                description.append("  at ").append(stack[i].toString()).append("\n");
            }
        }

        // Trigger automatic Jira ticket creation
        String jiraTicketId = JiraUtil.createJiraTicketOnFailure(summary, description.toString());
        result.setAttribute("jiraTicketId", jiraTicketId);
    }
}
