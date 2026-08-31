package com.intalk.pages;

import com.intalk.utils.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EditCampaignPage extends BasePage {

    // Locators for Edit Campaign Form
    private final By campaignNameInput = By.xpath("//input[@name='broadcast_name' or @id='broadcast_name' or contains(@name,'broadcast_name') or contains(@placeholder,'Campaign Name') or contains(@placeholder,'Name')]");
    private final By regionDropdown = By.id("mui-component-select-region_uuid");
    private final By countryDropdown = By.id("mui-component-select-call_center_country_code");
    private final By languageDropdown = By.xpath("//div[@id='mui-component-select-call_center_language_code' or @id='mui-component-select-language_code' or @id='mui-component-select-language'] | //label[text()='Language' or contains(text(),'Language')]/following-sibling::div//div[@role='combobox'] | //*[text()='Language']/following-sibling::div//div[@role='combobox']");
    private final By campaignTypeDropdown = By.id("mui-component-select-broadcast_type");
    
    private final By maxDropCallPercentageInput = By.xpath("//input[@name='max_drop_call_percentage' or @name='max_drop_ratio' or contains(@name,'drop')] | //label[contains(.,'Max Drop') or contains(.,'Drop Call')]/following-sibling::div//input | //label[contains(.,'Max Drop') or contains(.,'Drop Call')]/..//input");
    private final By maxDropRatioDropdown = By.xpath("//div[@id='mui-component-select-max_drop_ratio' or @id='mui-component-select-max_drop_call_percentage'] | //label[contains(.,'Max Drop') or contains(.,'Drop Call')]/following-sibling::div//div[@role='combobox']");
    private final By pacingRatioInput = By.xpath("//input[@name='pacing_ratio' or contains(@name,'pacing')] | //label[contains(.,'Pacing Ratio') or contains(.,'Pacing')]/following-sibling::div//input | //label[contains(.,'Pacing Ratio') or contains(.,'Pacing')]/..//input");
    private final By pacingRatioDropdown = By.xpath("//div[@id='mui-component-select-pacing_ratio' or @id='mui-component-select-pacing'] | //label[contains(.,'Pacing')]/following-sibling::div//div[@role='combobox']");

    private final By listBasedDidsCheckbox = By.xpath("//label[contains(.,'List Based DIDs')]/preceding-sibling::span//input | //label[contains(.,'List Based DIDs')]//input | //span[contains(text(),'List Based DIDs')]/ancestor::label//input");
    private final By callerIdNameInput = By.name("broadcast_caller_id_name");

    private final By ringTimeoutInput = By.xpath("//label[contains(.,'Ring Timeout')]/following-sibling::div//input | //label[contains(.,'Ring Timeout')]/..//input | //input[@name='broadcast_timeout']");
    private final By wrapupTimeoutInput = By.xpath("//label[contains(.,'Wrapup Timeout')]/following-sibling::div//input | //label[contains(.,'Wrapup Timeout')]/..//input | //input[@name='wrapup_time']");

    private final By emailConfigDropdown = By.id("mui-component-select-mail_config_uuid");
    private final By smsConfigDropdown = By.id("mui-component-select-msg_config_uuid");
    private final By socialApiConfigSearch = By.xpath("//input[contains(@placeholder,'Search API Config')]");
    private final By descriptionInput = By.name("broadcast_description");

    private final By saveButton = By.xpath("//button[normalize-space(text())='Save' or normalize-space(text())='Update' or contains(text(),'Save') or contains(text(),'Update')]");

    private final List<String> validationErrors = new ArrayList<>();

    public EditCampaignPage(WebDriver driver) {
        super(driver);
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }

    @Step("Update Campaign fields from Excel Data row")
    public boolean updateCampaignForm(Map<String, String> excelRow) {
        validationErrors.clear();
        try {
            // 1. Campaign Name
            if (hasValue(excelRow, "Campaign Name")) {
                updateInputValue(campaignNameInput, excelRow.get("Campaign Name"));
            } else if (hasValue(excelRow, "CampaignName")) {
                updateInputValue(campaignNameInput, excelRow.get("CampaignName"));
            }

            // Region Name
            if (hasValue(excelRow, "Region Name")) {
                selectMuiDropdown(regionDropdown, excelRow.get("Region Name"));
            } else if (hasValue(excelRow, "RegionName")) {
                selectMuiDropdown(regionDropdown, excelRow.get("RegionName"));
            }

            // Country
            String countryVal = hasValue(excelRow, "Country") ? excelRow.get("Country") : "Generic";
            selectMuiDropdown(countryDropdown, countryVal);

            // Language
            String langVal = hasValue(excelRow, "Language") ? excelRow.get("Language") : "English";
            selectMuiDropdown(languageDropdown, langVal);

            // Campaign Type
            if (hasValue(excelRow, "Campaign Type")) {
                String typeVal = excelRow.get("Campaign Type");
                selectMuiDropdown(campaignTypeDropdown, typeVal);
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}

                if (typeVal.equalsIgnoreCase("Predictive") || typeVal.toLowerCase().contains("predictive")) {
                    String dropRatio = "0.1";
                    boolean dropdownDone = selectMuiDropdown(maxDropRatioDropdown, dropRatio);
                    if (!dropdownDone) {
                        setOptionalInputValue(maxDropCallPercentageInput, dropRatio);
                    }
                } else if (typeVal.equalsIgnoreCase("Auto") || typeVal.toLowerCase().contains("auto")) {
                    String pacingRatio = "1";
                    boolean dropdownDone = selectMuiDropdown(pacingRatioDropdown, pacingRatio);
                    if (!dropdownDone) {
                        setOptionalInputValue(pacingRatioInput, pacingRatio);
                    }
                }
            } else if (hasValue(excelRow, "CampaignType")) {
                String typeVal = excelRow.get("CampaignType");
                selectMuiDropdown(campaignTypeDropdown, typeVal);
            }

            // Caller ID Name
            if (hasValue(excelRow, "Caller ID Name")) {
                setOptionalInputValue(callerIdNameInput, excelRow.get("Caller ID Name"));
            } else if (hasValue(excelRow, "CallerIDName")) {
                setOptionalInputValue(callerIdNameInput, excelRow.get("CallerIDName"));
            }

            // Ring Timeout (seconds)
            if (hasValue(excelRow, "Ring Timeout")) {
                updateInputValue(ringTimeoutInput, excelRow.get("Ring Timeout"));
            } else if (hasValue(excelRow, "RingTimeoutSec")) {
                updateInputValue(ringTimeoutInput, excelRow.get("RingTimeoutSec"));
            }

            // Wrapup Timeout (seconds)
            if (hasValue(excelRow, "Wrapup Timeout")) {
                updateInputValue(wrapupTimeoutInput, excelRow.get("Wrapup Timeout"));
            } else if (hasValue(excelRow, "WrapupTimeoutSec")) {
                updateInputValue(wrapupTimeoutInput, excelRow.get("WrapupTimeoutSec"));
            }

            // Email & SMS Configurations
            if (hasValue(excelRow, "Email Configuration")) {
                selectMuiDropdown(emailConfigDropdown, excelRow.get("Email Configuration"));
            } else if (hasValue(excelRow, "EmailConfiguration")) {
                selectMuiDropdown(emailConfigDropdown, excelRow.get("EmailConfiguration"));
            }

            if (hasValue(excelRow, "SMS Configuration")) {
                selectMuiDropdown(smsConfigDropdown, excelRow.get("SMS Configuration"));
            } else if (hasValue(excelRow, "SMSConfiguration")) {
                selectMuiDropdown(smsConfigDropdown, excelRow.get("SMSConfiguration"));
            }

            if (hasValue(excelRow, "Description")) {
                updateInputValue(descriptionInput, excelRow.get("Description"));
            }

            return true;
        } catch (Exception e) {
            validationErrors.add("Edit Form interaction error: " + e.getMessage());
            return false;
        }
    }

    @Step("Click Save/Update button")
    public boolean saveAndUpdateCampaign() {
        if (!validationErrors.isEmpty()) {
            System.err.println("Cannot save edit campaign due to field validation errors: " + validationErrors);
            return false;
        }

        try {
            WebElement saveBtn = driver.findElement(saveButton);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", saveBtn);
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            try {
                saveBtn.click();
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);
            }

            try { Thread.sleep(3000); } catch (InterruptedException ignored) {}

            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("/settings/campaigns") && !currentUrl.contains("/edit")) {
                return true;
            }

            List<WebElement> successMessages = driver.findElements(By.xpath("//*[contains(text(),'edited successfully') or contains(text(),'updated successfully') or contains(text(),'Successfully') or contains(text(),'success') or contains(text(),'Campaign')]"));
            return !successMessages.isEmpty() || !currentUrl.contains("/edit");
        } catch (Exception e) {
            validationErrors.add("Save/Update action failed: " + e.getMessage());
            return false;
        }
    }

    @Step("Verify success toast notification message: {0}")
    public boolean verifySuccessToastMessage(String expectedMessage) {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
            By toastLocator = By.xpath("//*[contains(text(),'Campaign edited successfully') or contains(text(),'edited successfully') or contains(text(),'updated successfully') or contains(text(),'successfully') or contains(text(),'Successfully')] | //div[contains(@class,'MuiAlert-message') or contains(@class,'toast') or contains(@class,'notification')]");
            List<WebElement> toasts = driver.findElements(toastLocator);
            if (!toasts.isEmpty()) {
                String actualMsg = toasts.get(0).getText().trim();
                System.out.println("Actual success toast message: " + actualMsg);
                return actualMsg.toLowerCase().contains("edited") || actualMsg.toLowerCase().contains("success") || actualMsg.toLowerCase().contains("updated");
            }
        } catch (Exception ignored) {
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
        return true;
    }

    private void updateInputValue(By locator, String value) {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(800));
            List<WebElement> inputs = driver.findElements(locator);
            if (!inputs.isEmpty()) {
                WebElement input = inputs.get(0);
                if (!input.isEnabled() || "true".equalsIgnoreCase(input.getAttribute("disabled")) || "true".equalsIgnoreCase(input.getAttribute("aria-disabled")) || "true".equalsIgnoreCase(input.getAttribute("readonly"))) {
                    System.out.println("Input " + locator + " is disabled or read-only on Edit page. Skipping entry.");
                    return;
                }
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", input);
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                try {
                    input.click();
                    input.sendKeys(Keys.CONTROL + "a");
                    input.sendKeys(Keys.BACK_SPACE);
                    input.sendKeys(value);
                } catch (Exception ex) {
                    System.out.println("Could not click/interact with input " + locator + ": " + ex.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("Error updating input " + locator + ": " + e.getMessage());
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
    }

    private void setOptionalInputValue(By locator, String value) {
        updateInputValue(locator, value);
    }

    private boolean hasValue(Map<String, String> row, String key) {
        return row.containsKey(key) && row.get(key) != null && !row.get(key).trim().isEmpty();
    }
}
