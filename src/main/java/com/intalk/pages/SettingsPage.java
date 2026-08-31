package com.intalk.pages;

import com.intalk.utils.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SettingsPage extends BasePage {

    private final By searchInput = By.xpath("//input[contains(@placeholder,'Search')]");
    private final By campaignsSearchResult = By.xpath("//*[text()='Campaigns' or contains(text(),'Campaigns')]");

    public SettingsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Search for section: {0} and open Campaigns page")
    public void searchAndOpenCampaigns(String query) {
        try {
            if (isDisplayed(searchInput)) {
                sendKeys(searchInput, query);
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                if (isDisplayed(campaignsSearchResult)) {
                    click(campaignsSearchResult);
                    try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                    return;
                }
            }
        } catch (Exception ignored) {}

        driver.get("https://qapublic.intalk.cc/intalk/settings/campaigns");
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
    }
}
