package com.intalk.pages;

import com.intalk.utils.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {

    private final By sidebar = By.xpath("//*[contains(@class, 'ts-sidebar') or contains(@class, 'sidebar') or contains(@class, 'drawer')]");
    private final By settingsLink = By.xpath("//a[contains(@href,'/settings')]");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    @Step("Hover sidebar and click Settings link (or navigate to /settings)")
    public void goToSettings() {
        try {
            if (isDisplayed(settingsLink)) {
                click(settingsLink);
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                return;
            }
        } catch (Exception ignored) {}

        driver.get("https://qapublic.intalk.cc/intalk/settings");
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
    }
}
