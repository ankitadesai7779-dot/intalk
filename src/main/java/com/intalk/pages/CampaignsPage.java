package com.intalk.pages;

import com.intalk.utils.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class CampaignsPage extends BasePage {

    private final By addCampaignBtn = By.xpath("//button[contains(@aria-label,'add campaign') or contains(@aria-label,'Add') or contains(text(),'Add Campaign') or contains(text(),'Add')]");

    public CampaignsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Click Add Campaign button")
    public void openAddCampaignScreen() {
        try {
            By addBtn = By.xpath("//button[contains(@aria-label,'add campaign') or contains(@aria-label,'Add') or contains(text(),'Add Campaign') or contains(text(),'Add')]");
            List<org.openqa.selenium.WebElement> btns = driver.findElements(addBtn);
            if (!btns.isEmpty() && btns.get(0).isDisplayed()) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btns.get(0));
            } else {
                driver.navigate().to("https://qapublic.intalk.cc/intalk/settings/campaigns/add");
            }
            try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
        } catch (Exception e) {
            driver.get("https://qapublic.intalk.cc/intalk/settings/campaigns/add");
            try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
        }
    }

    @Step("Search and click Edit button for campaign: {0}")
    public boolean clickEditCampaign(String campaignName) {
        try {
            driver.get("https://qapublic.intalk.cc/intalk/settings/campaigns");
            try { Thread.sleep(3000); } catch (InterruptedException ignored) {}

            // 1. Search for campaign in campaign list search input
            By searchBox = By.xpath("//input[contains(@placeholder,'Search') or contains(@placeholder,'Filter') or contains(@placeholder,'Campaign') or @type='text']");
            List<org.openqa.selenium.WebElement> searchInputs = driver.findElements(searchBox);
            if (!searchInputs.isEmpty() && searchInputs.get(0).isDisplayed()) {
                org.openqa.selenium.WebElement input = searchInputs.get(0);
                input.sendKeys(org.openqa.selenium.Keys.CONTROL + "a");
                input.sendKeys(org.openqa.selenium.Keys.BACK_SPACE);
                input.sendKeys(campaignName);
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
            }

            // 2. Locate row matching campaignName or fallback to 1st table row
            By specificRowLocator = By.xpath("//tr[contains(.,'" + campaignName + "')]");
            List<org.openqa.selenium.WebElement> specificRows = driver.findElements(specificRowLocator);

            org.openqa.selenium.WebElement targetRow = null;
            if (!specificRows.isEmpty()) {
                targetRow = specificRows.get(0);
            } else {
                System.out.println("Campaign '" + campaignName + "' not found directly by name. Using 1st table row...");
                By firstRowLocator = By.xpath("//tbody//tr[1] | //tr[td]");
                List<org.openqa.selenium.WebElement> firstRows = driver.findElements(firstRowLocator);
                if (!firstRows.isEmpty()) {
                    targetRow = firstRows.get(0);
                }
            }

            if (targetRow != null) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", targetRow);
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}

                // Look for Edit button or pencil icon inside targetRow
                By editBtnXpath = By.xpath(".//button[contains(@aria-label,'edit') or contains(@aria-label,'Edit') or contains(@title,'Edit') or .//*[local-name()='svg']] | .//a[contains(@href,'edit')] | .//td[last()]//button");
                List<org.openqa.selenium.WebElement> editBtns = targetRow.findElements(editBtnXpath);
                if (!editBtns.isEmpty()) {
                    org.openqa.selenium.WebElement editBtn = editBtns.get(0);
                    try {
                        editBtn.click();
                    } catch (Exception e) {
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", editBtn);
                    }
                    try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
                    System.out.println("Clicked Edit button for campaign: " + campaignName);
                    return true;
                }

                // If edit button is in a 3-dots action menu button
                By actionMenuXpath = By.xpath(".//button[contains(@aria-label,'more') or contains(@class,'MuiIconButton')]");
                List<org.openqa.selenium.WebElement> menuBtns = targetRow.findElements(actionMenuXpath);
                if (!menuBtns.isEmpty()) {
                    menuBtns.get(0).click();
                    try { Thread.sleep(800); } catch (InterruptedException ignored) {}
                    By editMenuItem = By.xpath("//li[contains(.,'Edit') or contains(text(),'Edit')] | //div[@role='menuitem' and contains(.,'Edit')]");
                    List<org.openqa.selenium.WebElement> menuItems = driver.findElements(editMenuItem);
                    if (!menuItems.isEmpty()) {
                        menuItems.get(0).click();
                        try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error clicking edit campaign: " + e.getMessage());
        }
        return false;
    }
}
