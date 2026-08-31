package com.intalk.utils;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.actions = new Actions(driver);
    }

    public void click(By locator) {
        WebElement elem = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", elem);
        try { Thread.sleep(200); } catch (InterruptedException ignored) {}
        elem.click();
    }

    public void sendKeys(By locator, String value) {
        WebElement elem = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", elem);
        try { Thread.sleep(200); } catch (InterruptedException ignored) {}
        elem.click();
        elem.sendKeys(Keys.CONTROL + "a");
        elem.sendKeys(Keys.BACK_SPACE);
        elem.sendKeys(value);
    }

    public String getText(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText().trim();
    }

    public boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Select option from MUI dropdown combobox safely with retry wait for API options
    public boolean selectMuiDropdown(By comboboxLocator, String optionText) {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(800));
            List<WebElement> selectElems = driver.findElements(comboboxLocator);
            if (selectElems.isEmpty() || !selectElems.get(0).isDisplayed()) {
                return false;
            }
            WebElement selectElem = selectElems.get(0);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", selectElem);
            try { Thread.sleep(300); } catch (InterruptedException ignored) {}
            selectElem.click();
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            List<WebElement> matchingOptions = new ArrayList<>();
            String cleanText = optionText != null ? optionText.trim() : "";
            
            // Extract core keyword, e.g. "Generic" from "Generic (XX)", "English" from "English - (en-XX)"
            String keyword = cleanText;
            if (cleanText.contains(" ")) {
                keyword = cleanText.split(" ")[0].trim();
            }

            long endTime = System.currentTimeMillis() + 4000;
            while (System.currentTimeMillis() < endTime) {
                if (!cleanText.isEmpty()) {
                    By optionLocator = By.xpath(
                        "//li[(contains(text(),'" + cleanText + "') or contains(text(),'" + keyword + "')) and not(contains(@class,'Mui-disabled'))] | " +
                        "//div[@role='option' and (contains(text(),'" + cleanText + "') or contains(text(),'" + keyword + "')) and not(contains(@class,'Mui-disabled'))]"
                    );
                    matchingOptions = driver.findElements(optionLocator);
                    if (!matchingOptions.isEmpty()) {
                        break;
                    }
                }
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
            }

            if (!matchingOptions.isEmpty()) {
                WebElement targetOption = matchingOptions.get(0);
                System.out.println("Selected MUI dropdown option for " + comboboxLocator + ": " + targetOption.getText());
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", targetOption);
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                targetOption.click();
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                return true;
            }

            // Fallback only if cleanText was empty
            if (cleanText.isEmpty()) {
                List<WebElement> allOptions = driver.findElements(By.xpath("//li[@role='option' and not(contains(@class,'Mui-disabled')) and not(@aria-disabled='true')] | //div[@role='option' and not(contains(@class,'Mui-disabled'))]"));
                if (!allOptions.isEmpty()) {
                    WebElement firstOpt = allOptions.get(0);
                    System.out.println("Fallback 1st option selected for empty optionText in " + comboboxLocator + ": " + firstOpt.getText());
                    firstOpt.click();
                    try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                    return true;
                }
            }

            System.err.println("No dropdown option matching '" + optionText + "' found for " + comboboxLocator);
            actions.sendKeys(Keys.ESCAPE).perform();
            return false;
        } catch (Exception e) {
            System.err.println("Failed to select dropdown option: " + e.getMessage());
            try { actions.sendKeys(Keys.ESCAPE).perform(); } catch (Exception ignored) {}
            return false;
        }
    }

    public void setSwitchOrCheckboxState(By containerLocator, boolean targetState) {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(500));
            List<WebElement> elems = driver.findElements(containerLocator);
            if (!elems.isEmpty()) {
                WebElement elem = elems.get(0);
                boolean isChecked = elem.isSelected() || elem.getAttribute("class").contains("checked") || elem.getAttribute("class").contains("Mui-checked");
                if (isChecked != targetState) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", elem);
                    try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                    elem.click();
                }
            }
        } catch (Exception e) {
            System.err.println("Could not toggle switch for " + containerLocator + ": " + e.getMessage());
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
    }

    public void hover(By locator) {
        WebElement elem = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        actions.moveToElement(elem).perform();
    }

    /**
     * Scans the current DOM page for any visible error messages, toasts, alerts, or error banners.
     * @return List of error message text strings found.
     */
    public List<String> detectDisplayedErrorMessages() {
        List<String> foundErrors = new ArrayList<>();
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(500));

            By errorLocators = By.xpath(
                "//div[contains(@class,'MuiAlert-standardError') or contains(@class,'MuiAlert-filledError') or contains(@class,'MuiAlert-root') and (contains(@class,'Error') or contains(@class,'error'))] | " +
                "//div[contains(@class,'toast-error') or contains(@class,'alert-danger') or contains(@class,'notification-error') or contains(@class,'MuiSnackbar-root')] | " +
                "//p[contains(@class,'Mui-error') and not(ancestor::div[contains(@style,'display: none')])] | " +
                "//span[contains(@class,'Mui-error') or contains(@class,'error-text')] | " +
                "//*[@role='alert' and not(ancestor::div[contains(@style,'display: none')])] | " +
                "//*[contains(@class,'error-message') or contains(@class,'errorMessage') or contains(@class,'error_message')]"
            );

            List<WebElement> errorElements = driver.findElements(errorLocators);
            for (WebElement elem : errorElements) {
                try {
                    if (elem.isDisplayed()) {
                        String text = elem.getText().trim();
                        if (!text.isEmpty() && !foundErrors.contains(text)) {
                            foundErrors.add(text);
                        }
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            System.err.println("Error while detecting error messages: " + e.getMessage());
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
        return foundErrors;
    }

    /**
     * Captures a screenshot of the current browser screen and attaches it to Allure.
     * @param name Name identifier for the screenshot file.
     * @return Absolute path of saved screenshot.
     */
    public String captureErrorScreenshot(String name) {
        try {
            String cleanName = name.replaceAll("[^a-zA-Z0-9_-]", "_") + "_" + System.currentTimeMillis();
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            File dir = new File("target/screenshots");
            if (!dir.exists()) dir.mkdirs();
            String destPath = "target/screenshots/" + cleanName + ".png";
            Files.write(Paths.get(destPath), bytes);
            AllureListener.saveScreenshot(cleanName);
            System.out.println("Error screenshot saved at: " + destPath);
            return new File(destPath).getAbsolutePath();
        } catch (Exception e) {
            System.err.println("Failed to capture error screenshot: " + e.getMessage());
            return "N/A";
        }
    }

    /**
     * Checks if any error message exists on the current page.
     * If an error message is found, captures a screenshot immediately and fails the test case.
     * @param stepContext Context description of where the check is executed (e.g. "Save Campaign", "Delete Campaign").
     */
    public void checkForErrorsAndFailIfPresent(String stepContext) {
        List<String> errorMessages = detectDisplayedErrorMessages();
        if (!errorMessages.isEmpty()) {
            String combinedErrorText = String.join(" | ", errorMessages);
            System.err.println("!!! [ERROR MESSAGE FOUND DURING " + stepContext + "] !!! : " + combinedErrorText);
            
            // Capture Screenshot showing the error message
            String screenshotPath = captureErrorScreenshot("ERROR_" + stepContext);
            
            // Fail the test case immediately with the exact error message text
            Assert.fail("TEST CASE FAILED - Error message detected during [" + stepContext + "]: '" 
                    + combinedErrorText + "'. Screenshot saved at: " + screenshotPath);
        }
    }
}
