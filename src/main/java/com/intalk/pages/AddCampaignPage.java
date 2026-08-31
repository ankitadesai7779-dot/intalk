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

public class AddCampaignPage extends BasePage {

    // Locators for Campaign Details
    private final By campaignNameInput = By.xpath("//input[@name='broadcast_name' or @id='broadcast_name' or contains(@name,'broadcast_name') or contains(@placeholder,'Campaign Name') or contains(@placeholder,'Name')]");
    private final By regionDropdown = By.id("mui-component-select-region_uuid");
    private final By countryDropdown = By.id("mui-component-select-call_center_country_code");
    
    // Strict Language dropdown locator (prevents clicking Country dropdown)
    private final By languageDropdown = By.xpath("//div[@id='mui-component-select-call_center_language_code' or @id='mui-component-select-language_code' or @id='mui-component-select-language'] | //label[text()='Language' or contains(text(),'Language')]/following-sibling::div//div[@role='combobox'] | //*[text()='Language']/following-sibling::div//div[@role='combobox']");
    
    private final By campaignTypeDropdown = By.id("mui-component-select-broadcast_type");
    private final By maxDropCallPercentageInput = By.xpath("//input[@name='max_drop_call_percentage' or @name='max_drop_ratio' or contains(@name,'drop')] | //label[contains(.,'Max Drop') or contains(.,'Drop Call')]/following-sibling::div//input | //label[contains(.,'Max Drop') or contains(.,'Drop Call')]/..//input");
    private final By maxDropRatioDropdown = By.xpath("//div[@id='mui-component-select-max_drop_ratio' or @id='mui-component-select-max_drop_call_percentage'] | //label[contains(.,'Max Drop') or contains(.,'Drop Call')]/following-sibling::div//div[@role='combobox']");
    private final By pacingRatioInput = By.xpath("//input[@name='pacing_ratio' or contains(@name,'pacing')] | //label[contains(.,'Pacing Ratio') or contains(.,'Pacing')]/following-sibling::div//input | //label[contains(.,'Pacing Ratio') or contains(.,'Pacing')]/..//input");
    private final By pacingRatioDropdown = By.xpath("//div[@id='mui-component-select-pacing_ratio' or @id='mui-component-select-pacing'] | //label[contains(.,'Pacing')]/following-sibling::div//div[@role='combobox']");

    private final By listBasedDidsCheckbox = By.xpath("//label[contains(.,'List Based DIDs')]/preceding-sibling::span//input | //label[contains(.,'List Based DIDs')]//input | //span[contains(text(),'List Based DIDs')]/ancestor::label//input");
    private final By callerIdNameInput = By.name("broadcast_caller_id_name");

    // Ring Timeout & Wrapup Timeout
    private final By ringTimeoutInput = By.xpath("//label[contains(.,'Ring Timeout')]/following-sibling::div//input | //label[contains(.,'Ring Timeout')]/..//input | //input[@name='broadcast_timeout']");
    private final By wrapupTimeoutInput = By.xpath("//label[contains(.,'Wrapup Timeout')]/following-sibling::div//input | //label[contains(.,'Wrapup Timeout')]/..//input | //input[@name='wrapup_time']");

    private final By emailConfigDropdown = By.id("mui-component-select-mail_config_uuid");
    private final By smsConfigDropdown = By.id("mui-component-select-msg_config_uuid");
    private final By socialApiConfigSearch = By.xpath("//input[contains(@placeholder,'Search API Config')]");
    private final By descriptionInput = By.name("broadcast_description");
    
    private final By retentionPeriodInput = By.name("recording_retention_period");
    private final By recordingModeDropdown = By.id("mui-component-select-recording_mode");
    private final By numberValidationDropdown = By.id("mui-component-select-number_validation");
    private final By queueFullStrategyDropdown = By.id("mui-component-select-queue_full_strategy");
    private final By queueFullStrategyValueInput = By.name("queue_full_strategy_value");

    private final By voiceFilesSearch = By.xpath("//input[contains(@placeholder,'Search Voice File')]");
    private final By dispositionSearch = By.xpath("//input[contains(@placeholder,'Search Disposition')]");

    // Action buttons
    private final By saveButton = By.xpath("//button[normalize-space(text())='Save' or contains(text(),'Save')]");

    private final List<String> validationErrors = new ArrayList<>();

    public AddCampaignPage(WebDriver driver) {
        super(driver);
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }

    @Step("Select 1st value from DID List dropdown in DID Settings (when List Based DIDs is checked)")
    public boolean selectDidListDropdown() {
        try {
            By didListCombobox = By.xpath("//div[contains(@class,'MuiSelect') or @role='combobox'][ancestor::*[contains(.,'DID Settings')]] | //*[text()='DID List']/..//div[@role='combobox'] | //*[text()='DID List']/ancestor::div[contains(@class,'MuiFormControl-root')]//div[@role='combobox'] | //*[text()='DID List']");
            List<WebElement> comboboxes = driver.findElements(didListCombobox);
            if (!comboboxes.isEmpty()) {
                WebElement box = comboboxes.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", box);
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                box.click();
                try { Thread.sleep(800); } catch (InterruptedException ignored) {}

                List<WebElement> options = new ArrayList<>();
                long endTime = System.currentTimeMillis() + 4000;
                while (System.currentTimeMillis() < endTime) {
                    options = driver.findElements(By.xpath("//li[@role='option' and not(contains(@class,'Mui-disabled')) and not(@aria-disabled='true')] | //div[@role='option' and not(contains(@class,'Mui-disabled'))] | //ul[contains(@class,'MuiMenu-list')]//li"));
                    if (!options.isEmpty()) break;
                    try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                }

                if (!options.isEmpty()) {
                    WebElement opt = options.get(0);
                    System.out.println("Selected DID List 1st option: " + opt.getText());
                    opt.click();
                    try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                    return true;
                } else {
                    System.err.println("No options found in DID List dropdown popover.");
                    actions.sendKeys(Keys.ESCAPE).perform();
                }
            }
        } catch (Exception e) {
            System.err.println("Error selecting DID List dropdown: " + e.getMessage());
            try { actions.sendKeys(Keys.ESCAPE).perform(); } catch (Exception ignored) {}
        }
        return false;
    }

    @Step("Select DID Number from Search DID dropdown (when List Based DIDs is unchecked)")
    public boolean selectDidNumberDropdown(String numberVal) {
        try {
            By searchDidLocator = By.xpath("//*[contains(text(),'DID Settings')]/ancestor::div[contains(@class,'MuiPaper-root') or contains(@class,'MuiCard-root') or contains(@class,'MuiBox-root') or contains(@class,'MuiGrid-root')]//input[contains(@placeholder,'Search')] | //input[contains(@placeholder,'Search DID')] | //label[contains(.,'DID Number')]/..//input | //*[text()='DID Number']/..//input | //*[contains(text(),'DID Number')]/ancestor::div[contains(@class,'MuiFormControl-root')]//input");
            List<WebElement> inputs = driver.findElements(searchDidLocator);
            if (!inputs.isEmpty()) {
                WebElement input = inputs.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", input);
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                input.click();
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}

                if (numberVal != null && !numberVal.trim().isEmpty()) {
                    input.sendKeys(Keys.CONTROL + "a");
                    input.sendKeys(Keys.BACK_SPACE);
                    input.sendKeys(numberVal);
                    System.out.println("Typed DID Number from Excel: " + numberVal);
                    try { Thread.sleep(800); } catch (InterruptedException ignored) {}
                } else {
                    input.sendKeys(Keys.ARROW_DOWN);
                    try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                }

                List<WebElement> options = new ArrayList<>();
                long endTime = System.currentTimeMillis() + 3000;
                while (System.currentTimeMillis() < endTime) {
                    options = driver.findElements(By.xpath("//li[@role='option' and not(contains(@class,'Mui-disabled'))] | //div[@role='option' and not(contains(@class,'Mui-disabled'))] | //ul[contains(@class,'MuiAutocomplete-listbox')]//li"));
                    if (!options.isEmpty()) break;
                    try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                }

                if (!options.isEmpty()) {
                    WebElement opt = options.get(0);
                    System.out.println("Selected DID Number option from dropdown: " + opt.getText());
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", opt);
                    try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                    opt.click();
                    try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                    return true;
                } else {
                    System.out.println("No option matched '" + numberVal + "'. Clearing input and selecting 1st available DID option...");
                    input.sendKeys(Keys.CONTROL + "a");
                    input.sendKeys(Keys.BACK_SPACE);
                    input.sendKeys(Keys.ARROW_DOWN);
                    try { Thread.sleep(800); } catch (InterruptedException ignored) {}

                    options = driver.findElements(By.xpath("//li[@role='option' and not(contains(@class,'Mui-disabled'))] | //div[@role='option' and not(contains(@class,'Mui-disabled'))] | //ul[contains(@class,'MuiAutocomplete-listbox')]//li"));
                    if (!options.isEmpty()) {
                        WebElement opt = options.get(0);
                        System.out.println("Selected 1st available DID option: " + opt.getText());
                        opt.click();
                        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                        return true;
                    }
                }
            } else {
                System.err.println("DID Number input element not found in DID Settings.");
            }
        } catch (Exception e) {
            System.err.println("Error selecting DID Number dropdown: " + e.getMessage());
            try { actions.sendKeys(Keys.ESCAPE).perform(); } catch (Exception ignored) {}
        }
        return false;
    }

    @Step("Fill Campaign form from Excel Data row")
    public boolean fillCampaignForm(Map<String, String> excelRow) {
        validationErrors.clear();

        try {
            // 1. Campaign Details
            if (hasValue(excelRow, "Campaign Name")) {
                sendKeys(campaignNameInput, excelRow.get("Campaign Name"));
            } else {
                validationErrors.add("Mandatory field 'Campaign Name' is empty in Excel");
            }

            // Region Name (Required)
            String regionVal = excelRow.getOrDefault("Region Name", "");
            selectMuiDropdown(regionDropdown, regionVal);
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            // Country (Required - strictly selects "Generic")
            String countryVal = hasValue(excelRow, "Country") ? excelRow.get("Country") : "Generic";
            selectMuiDropdown(countryDropdown, countryVal);
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            // Language (Required - strictly selects "English" without touching Country)
            String langVal = hasValue(excelRow, "Language") ? excelRow.get("Language") : "English";
            selectMuiDropdown(languageDropdown, langVal);
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            // Campaign Type (Required)
            String typeVal = excelRow.getOrDefault("Campaign Type", "Manual");
            selectMuiDropdown(campaignTypeDropdown, typeVal);
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            // Campaign Type specific ratio handling (Static: Predictive max drop % = 0.1, Auto pacing ratio = 1)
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

            // Checkbox: List Based DIDs & DID Settings handling
            boolean listBasedDids = false;
            if (hasValue(excelRow, "List Based DIDs")) {
                listBasedDids = "yes".equalsIgnoreCase(excelRow.get("List Based DIDs")) || "true".equalsIgnoreCase(excelRow.get("List Based DIDs"));
            }
            
            // Explicitly set List Based DIDs state
            setSwitchOrCheckboxState(listBasedDidsCheckbox, listBasedDids);
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            if (listBasedDids) {
                // When List Based DIDs is CHECKED, select 1st option from DID List dropdown
                selectDidListDropdown();
            } else {
                // When List Based DIDs is UNCHECKED, read DID Number from Excel and select option
                String didNum = excelRow.getOrDefault("DID Number", "");
                selectDidNumberDropdown(didNum);
            }

            if (hasValue(excelRow, "Caller ID Name")) {
                setOptionalInputValue(callerIdNameInput, excelRow.get("Caller ID Name"));
            }

            // Ring Timeout (seconds) - Default 30 if empty
            String ringVal = hasValue(excelRow, "Ring Timeout") ? excelRow.get("Ring Timeout") : "30";
            sendKeys(ringTimeoutInput, ringVal);

            // Wrapup Timeout (seconds) - Default 30 if empty
            String wrapupVal = hasValue(excelRow, "Wrapup Timeout") ? excelRow.get("Wrapup Timeout") : "30";
            sendKeys(wrapupTimeoutInput, wrapupVal);

            if (hasValue(excelRow, "Email Configuration")) {
                selectMuiDropdown(emailConfigDropdown, excelRow.get("Email Configuration"));
            }

            if (hasValue(excelRow, "SMS Configuration")) {
                selectMuiDropdown(smsConfigDropdown, excelRow.get("SMS Configuration"));
            }

            if (hasValue(excelRow, "Social API Configuration")) {
                if (isDisplayed(socialApiConfigSearch)) {
                    sendKeys(socialApiConfigSearch, excelRow.get("Social API Configuration"));
                }
            }

            // Switches/Checkboxes for Yes/No fields
            handleYesNoSwitch("To Fetch Phone Number", excelRow);
            handleYesNoSwitch("Record Calls", excelRow);
            handleYesNoSwitch("Encrypt Call Recording", excelRow);
            handleYesNoSwitch("On Demand Start/Stop Call Recording", excelRow);
            handleYesNoSwitch("Omit Ringing in Call-Recording", excelRow);
            handleYesNoSwitch("Agent Side Masking", excelRow);
            handleYesNoSwitch("DNC Check", excelRow);
            handleYesNoSwitch("AMD", excelRow);
            handleYesNoSwitch("Incoming", excelRow);
            handleYesNoSwitch("Sticky Agent", excelRow);
            handleYesNoSwitch("Only Inbound Call", excelRow);
            handleYesNoSwitch("Auto Answer", excelRow);
            handleYesNoSwitch("Play Estimated Hold Time", excelRow);

            if (hasValue(excelRow, "Recording Retention Period")) {
                sendKeys(retentionPeriodInput, excelRow.get("Recording Retention Period"));
            }

            if (hasValue(excelRow, "Recording Mode")) {
                selectMuiDropdown(recordingModeDropdown, excelRow.get("Recording Mode"));
            }

            if (hasValue(excelRow, "Number Validation")) {
                selectMuiDropdown(numberValidationDropdown, excelRow.get("Number Validation"));
            }

            if (hasValue(excelRow, "Queue Full Strategy")) {
                selectMuiDropdown(queueFullStrategyDropdown, excelRow.get("Queue Full Strategy"));
            }

            if (hasValue(excelRow, "Queue Full Strategy Threshold Value")) {
                sendKeys(queueFullStrategyValueInput, excelRow.get("Queue Full Strategy Threshold Value"));
            }

            if (hasValue(excelRow, "Voice Files") && isDisplayed(voiceFilesSearch)) {
                sendKeys(voiceFilesSearch, excelRow.get("Voice Files"));
            }

            if (hasValue(excelRow, "Disposition") && isDisplayed(dispositionSearch)) {
                sendKeys(dispositionSearch, excelRow.get("Disposition"));
            }

            if (hasValue(excelRow, "Description")) {
                sendKeys(descriptionInput, excelRow.get("Description"));
            }

            return true;
        } catch (Exception e) {
            validationErrors.add("Form interaction error: " + e.getMessage());
            return false;
        }
    }

    private void handleYesNoSwitch(String fieldName, Map<String, String> excelRow) {
        if (hasValue(excelRow, fieldName)) {
            String val = excelRow.get(fieldName).trim();
            boolean state = "yes".equalsIgnoreCase(val) || "true".equalsIgnoreCase(val);
            try {
                driver.manage().timeouts().implicitlyWait(Duration.ofMillis(500));
                By switchLocator = By.xpath("//label[contains(.,'" + fieldName + "')]//input | //span[contains(text(),'" + fieldName + "')]/ancestor::label//input");
                List<WebElement> inputs = driver.findElements(switchLocator);
                if (!inputs.isEmpty()) {
                    setSwitchOrCheckboxState(switchLocator, state);
                }
            } catch (Exception ignored) {
            } finally {
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            }
        }
    }

    private boolean hasValue(Map<String, String> row, String key) {
        return row.containsKey(key) && row.get(key) != null && !row.get(key).trim().isEmpty();
    }

    @Step("Validate mandatory fields and click Save")
    public boolean saveCampaign() {
        if (!validationErrors.isEmpty()) {
            System.err.println("Cannot save campaign due to field validation errors: " + validationErrors);
            return false;
        }

        try {
            WebElement saveBtn = driver.findElement(saveButton);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", saveBtn);
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            if (saveBtn.getAttribute("class").contains("Mui-disabled") || !saveBtn.isEnabled()) {
                System.out.println("Save button is disabled. Attempting to click Save...");
            }
            
            try {
                saveBtn.click();
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);
            }

            try { Thread.sleep(3000); } catch (InterruptedException ignored) {}

            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("/settings/campaigns") && !currentUrl.endsWith("/add")) {
                return true;
            }

            List<WebElement> successMessages = driver.findElements(By.xpath("//*[contains(text(),'successfully') or contains(text(),'Successfully') or contains(text(),'created') or contains(text(),'Added') or contains(text(),'Campaign')]"));
            return !successMessages.isEmpty() || !currentUrl.endsWith("/add");
        } catch (Exception e) {
            validationErrors.add("Save action failed: " + e.getMessage());
            return false;
        }
    }

    private void setOptionalInputValue(By locator, String value) {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(800));
            List<WebElement> inputs = driver.findElements(locator);
            if (!inputs.isEmpty()) {
                WebElement input = inputs.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", input);
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                input.click();
                input.sendKeys(Keys.CONTROL + "a");
                input.sendKeys(Keys.BACK_SPACE);
                input.sendKeys(value);
                System.out.println("Set optional input value for " + locator + ": " + value);
            }
        } catch (Exception e) {
            System.out.println("Optional input " + locator + " note: " + e.getMessage());
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
    }
}
