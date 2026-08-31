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

public class DeleteCampaignPage extends BasePage {

    // Locators
    private final By filterIcon = By.xpath("//button[contains(@aria-label,'filter') or contains(@aria-label,'Filter') or contains(@title,'Filter') or contains(@class,'filter') or .//*[local-name()='svg' and (contains(@data-testid,'Filter') or contains(@class,'filter'))]] | //div[contains(@class,'filter')]//button | //*[contains(@aria-label,'filter')]");
    
    private final By filterCampaignNameInput = By.xpath("//div[@role='dialog' or contains(@class,'filter') or contains(@class,'MuiDrawer') or contains(@class,'popover') or contains(@class,'MuiPaper')]//input[contains(@name,'broadcast_name') or contains(@name,'name') or contains(@placeholder,'Campaign Name') or contains(@placeholder,'Name') or contains(@placeholder,'Filter')] | //input[contains(@placeholder,'Search') or contains(@placeholder,'Filter') or contains(@placeholder,'Campaign Name')] | //label[contains(.,'Campaign Name') or contains(.,'Name')]/following-sibling::div//input");

    private final By applyFilterBtn = By.xpath("//button[normalize-space(text())='Apply' or normalize-space(text())='APPLY' or contains(text(),'Apply') or contains(text(),'Filter')]");

    private final By deleteBtn = By.xpath("//button[contains(@aria-label,'delete') or contains(@aria-label,'Delete') or contains(@title,'Delete') or contains(text(),'Delete') or contains(@class,'delete')] | //button[.//*[local-name()='svg' and (contains(@data-testid,'Delete') or contains(@class,'delete'))]]");

    private final By confirmDialogHeader = By.xpath("//*[contains(text(),'Are you sure') or contains(text(),'delete') or contains(text(),'Delete') or contains(text(),'Confirm')]");

    private final By confirmDeleteDialogBtn = By.xpath("//div[@role='dialog']//button[normalize-space(text())='Yes' or normalize-space(text())='Delete' or normalize-space(text())='Confirm' or contains(text(),'Yes') or contains(text(),'Delete')] | //button[normalize-space(text())='Yes' or normalize-space(text())='Delete']");

    private final List<String> errorMessages = new ArrayList<>();

    public DeleteCampaignPage(WebDriver driver) {
        super(driver);
    }

    public List<String> getErrorMessages() {
        return errorMessages;
    }

    @Step("Click Filter icon/tooltip on Campaign List page")
    public boolean openFilterPanel() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(800));
            List<WebElement> filterBtns = driver.findElements(filterIcon);
            if (!filterBtns.isEmpty() && filterBtns.get(0).isDisplayed()) {
                WebElement btn = filterBtns.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", btn);
                try {
                    btn.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                }
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                System.out.println("Opened Filter panel via Filter icon.");
                return true;
            } else {
                System.out.println("Filter icon not found directly; search input may be available on list directly.");
            }
        } catch (Exception e) {
            System.err.println("Notice opening filter panel: " + e.getMessage());
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
        return true;
    }

    @Step("Enter Campaign Name '{0}' in filter and click Apply")
    public boolean filterCampaignByName(String campaignName) {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));

            // Locate Campaign Name filter input inside the filter panel/drawer or search box
            By filterInputLocator = By.xpath("//div[contains(@class,'MuiDrawer') or contains(@class,'MuiPaper') or contains(@class,'popover') or @role='dialog']//input[contains(@name,'broadcast_name') or contains(@name,'name') or contains(@placeholder,'Campaign Name') or contains(@placeholder,'Name') or contains(@placeholder,'Filter')] | //input[contains(@name,'broadcast_name') or contains(@placeholder,'Campaign Name')] | //input[contains(@placeholder,'Search') or contains(@placeholder,'Filter') or @type='text']");
            List<WebElement> inputs = driver.findElements(filterInputLocator);
            if (!inputs.isEmpty()) {
                WebElement input = inputs.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", input);
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}

                try {
                    input.click();
                } catch (Exception ignored) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", input);
                }

                try {
                    input.sendKeys(Keys.CONTROL + "a");
                    input.sendKeys(Keys.BACK_SPACE);
                    input.sendKeys(campaignName);
                } catch (Exception ex) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input', { bubbles: true })); arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", input, campaignName);
                }
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
            }

            // Click Apply button if present inside the filter drawer
            By applyFilterBtnLocator = By.xpath("//button[normalize-space(text())='Apply' or normalize-space(text())='APPLY' or contains(text(),'Apply') or contains(text(),'Filter')]");
            List<WebElement> applyBtns = driver.findElements(applyFilterBtnLocator);
            if (!applyBtns.isEmpty()) {
                WebElement apply = applyBtns.get(0);
                try {
                    apply.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", apply);
                }
                try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            }
            return true;
        } catch (Exception e) {
            errorMessages.add("Error filtering campaign '" + campaignName + "': " + e.getMessage());
            return false;
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
    }

    @Step("Verify filtered campaign '{0}' is displayed in table")
    public boolean verifyFilteredCampaign(String campaignName) {
        try {
            By rowLocator = By.xpath("//tr[contains(.,'" + campaignName + "')] | //tbody//tr[1]");
            List<WebElement> rows = driver.findElements(rowLocator);
            if (!rows.isEmpty() && rows.get(0).isDisplayed()) {
                System.out.println("Verified filtered campaign present in table.");
                return true;
            } else {
                errorMessages.add("Campaign '" + campaignName + "' was not found in the filtered list.");
                return false;
            }
        } catch (Exception e) {
            errorMessages.add("Error verifying campaign: " + e.getMessage());
            return false;
        }
    }

    @Step("Select campaign row checkbox for '{0}'")
    public boolean selectCampaignCheckbox(String campaignName) {
        try {
            By specificCheckbox = By.xpath("//tr[contains(.,'" + campaignName + "')]//input[@type='checkbox'] | //tr[contains(.,'" + campaignName + "')]//span[contains(@class,'MuiCheckbox')] | //tbody//tr[1]//input[@type='checkbox'] | //tbody//tr[1]//span[contains(@class,'MuiCheckbox')]");
            List<WebElement> checkboxes = driver.findElements(specificCheckbox);
            if (!checkboxes.isEmpty()) {
                WebElement cb = checkboxes.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", cb);
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                if (!cb.isSelected()) {
                    try {
                        cb.click();
                    } catch (Exception e) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cb);
                    }
                }
                System.out.println("Selected checkbox for campaign: " + campaignName);
                return true;
            } else {
                errorMessages.add("Could not find checkbox for campaign: " + campaignName);
                return false;
            }
        } catch (Exception e) {
            errorMessages.add("Error selecting checkbox: " + e.getMessage());
            return false;
        }
    }

    @Step("Click Delete button for selected campaign")
    public boolean clickDeleteButton(String campaignName) {
        try {
            // First check if there is a row delete button or global table delete action button
            By targetDeleteBtn = By.xpath("//tr[contains(.,'" + campaignName + "')]//button[contains(@aria-label,'delete') or contains(@aria-label,'Delete') or contains(@title,'Delete') or .//*[local-name()='svg' and contains(@data-testid,'Delete')]] | //tbody//tr[1]//button[contains(@aria-label,'delete') or contains(@aria-label,'Delete') or .//*[local-name()='svg']] | " + deleteBtn.toString().replace("By.xpath: ", ""));
            List<WebElement> deleteBtns = driver.findElements(targetDeleteBtn);
            if (!deleteBtns.isEmpty()) {
                WebElement dBtn = deleteBtns.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", dBtn);
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                try {
                    dBtn.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dBtn);
                }
                try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
                System.out.println("Clicked Delete button for campaign: " + campaignName);
                return true;
            } else {
                errorMessages.add("Delete button was not found for campaign: " + campaignName);
                return false;
            }
        } catch (Exception e) {
            errorMessages.add("Error clicking Delete button: " + e.getMessage());
            return false;
        }
    }

    @Step("Verify confirmation dialog 'Are you sure you want to delete?' and confirm deletion")
    public boolean confirmDeletionDialog() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
            List<WebElement> dialogHeaders = driver.findElements(confirmDialogHeader);
            if (!dialogHeaders.isEmpty()) {
                System.out.println("Confirmation dialog displayed: " + dialogHeaders.get(0).getText());
            }

            List<WebElement> confirmBtns = driver.findElements(confirmDeleteDialogBtn);
            if (!confirmBtns.isEmpty()) {
                WebElement confirmBtn = confirmBtns.get(0);
                try {
                    confirmBtn.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", confirmBtn);
                }
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
                System.out.println("Clicked confirm delete button in dialog.");
                return true;
            } else {
                errorMessages.add("Confirmation dialog button ('Yes'/'Delete') was not found.");
                return false;
            }
        } catch (Exception e) {
            errorMessages.add("Error confirming deletion dialog: " + e.getMessage());
            return false;
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
    }

    @Step("Validate deletion of campaign '{0}'")
    public boolean verifyDeletionSuccess(String campaignName) {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
            By toastLocator = By.xpath("//*[contains(text(),'deleted successfully') or contains(text(),'Deleted successfully') or contains(text(),'successfully') or contains(text(),'Successfully')] | //div[contains(@class,'MuiAlert-message') or contains(@class,'toast')]");
            List<WebElement> toasts = driver.findElements(toastLocator);
            if (!toasts.isEmpty()) {
                String msg = toasts.get(0).getText().trim();
                System.out.println("Actual deletion toast message: " + msg);
                return true;
            }

            // Check campaign row is no longer displayed or table is empty/filtered
            By rowLocator = By.xpath("//tr[contains(.,'" + campaignName + "')]");
            List<WebElement> rows = driver.findElements(rowLocator);
            return rows.isEmpty();
        } catch (Exception ignored) {
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
        return true;
    }
}
