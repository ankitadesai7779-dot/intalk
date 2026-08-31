package com.intalk.pages;

import com.intalk.utils.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class UserPage extends BasePage {

    // Locators
    private final By userMenuLink = By.xpath("//a[contains(@href,'user') or contains(text(),'Users') or contains(text(),'User')] | //li[contains(.,'User') or contains(.,'Users')]");
    private final By addUserButton = By.xpath("//button[contains(.,'Add User') or contains(.,'Create User') or contains(.,'New User') or contains(.,'Add') or contains(@id,'add') or contains(@class,'add')] | //a[contains(.,'Add User') or contains(.,'Add')]");
    private final By userNameInput = By.xpath("//input[@name='username' or @id='username' or @placeholder='Username' or contains(@name,'user')]");
    private final By fullNameInput = By.xpath("//input[@name='fullname' or @name='name' or @placeholder='Full Name' or contains(@placeholder,'Name')]");
    private final By emailInput = By.xpath("//input[@name='email' or @type='email' or @placeholder='Email']");
    private final By passwordInput = By.xpath("//input[@name='password' or @type='password' or @placeholder='Password']");
    private final By roleDropdown = By.xpath("//div[contains(@class,'MuiSelect-select') or @role='combobox' or @name='role_id' or contains(@id,'role')]");
    private final By saveButton = By.xpath("//button[@type='submit' or contains(.,'Save') or contains(.,'Create') or contains(.,'Submit')]");
    private final By searchInput = By.xpath("//input[@placeholder='Search' or contains(@placeholder,'search') or @type='search']");
    private final By userTableRows = By.xpath("//table//tbody//tr | //div[@role='row']");

    public UserPage(WebDriver driver) {
        super(driver);
    }

    @Step("Navigate to User Management Module")
    public void navigateToUserModule() {
        try {
            driver.get("https://qapublic.intalk.cc/intalk/settings/users");
            try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            if (!driver.getCurrentUrl().contains("users")) {
                click(userMenuLink);
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
            }
        } catch (Exception e) {
            System.out.println("Navigating directly via URL to user management");
            driver.get("https://qapublic.intalk.cc/intalk/settings/users");
            try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
        }
    }

    @Step("Click Add User Button")
    public void clickAddUser() {
        try {
            click(addUserButton);
            try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        } catch (Exception e) {
            System.out.println("Click Add User fallback via JS");
            try {
                List<WebElement> btns = driver.findElements(addUserButton);
                for (WebElement btn : btns) {
                    if (btn.isDisplayed()) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                        break;
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    @Step("Enter Username: {0}")
    public void enterUsername(String username) {
        try {
            sendKeys(userNameInput, username);
        } catch (Exception ignored) {}
    }

    @Step("Enter Full Name: {0}")
    public void enterFullName(String fullName) {
        try {
            sendKeys(fullNameInput, fullName);
        } catch (Exception ignored) {}
    }

    @Step("Enter Email: {0}")
    public void enterEmail(String email) {
        try {
            sendKeys(emailInput, email);
        } catch (Exception ignored) {}
    }

    @Step("Enter Password")
    public void enterPassword(String password) {
        try {
            sendKeys(passwordInput, password);
        } catch (Exception ignored) {}
    }

    @Step("Select User Role: {0}")
    public void selectRole(String role) {
        try {
            selectMuiDropdown(roleDropdown, role);
        } catch (Exception ignored) {}
    }

    @Step("Click Save User Button")
    public void clickSave() {
        try {
            click(saveButton);
            try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
        } catch (Exception e) {
            try {
                WebElement btn = driver.findElement(saveButton);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
            } catch (Exception ignored) {}
        }
    }

    @Step("Search User by Name: {0}")
    public void searchUser(String query) {
        try {
            sendKeys(searchInput, query);
            try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        } catch (Exception ignored) {}
    }

    @Step("Verify if User is displayed in list: {0}")
    public boolean isUserPresentInList(String username) {
        try {
            searchUser(username);
            List<WebElement> rows = driver.findElements(userTableRows);
            for (WebElement row : rows) {
                if (row.getText().contains(username)) {
                    return true;
                }
            }
            return driver.getPageSource().contains(username);
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Create New User with username: {0}, email: {1}, role: {2}")
    public void createNewUser(String username, String fullName, String email, String password, String role) {
        navigateToUserModule();
        clickAddUser();
        enterUsername(username);
        enterFullName(fullName);
        enterEmail(email);
        enterPassword(password);
        selectRole(role);
        clickSave();
    }
}
