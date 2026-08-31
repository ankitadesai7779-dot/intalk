package com.intalk.pages;

import com.intalk.utils.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class LoginPage extends BasePage {

    private final By userIdInput = By.xpath("//input[@name='username' or @id='username' or @placeholder='Username' or contains(@name,'user') or contains(@id,'user') or @type='text']");
    private final By passwordInput = By.xpath("//input[@name='password' or @id='password' or @placeholder='Password' or contains(@name,'pass') or contains(@id,'pass') or @type='password']");
    private final By loginButton = By.xpath("//button[@type='submit' or contains(.,'Login') or contains(.,'LOGIN') or contains(.,'Sign In')]");
    private final By nextButton = By.xpath("//button[contains(translate(text(),'NEXT','next'),'next')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Application URL: {0}")
    public void openApplication(String url) {
        try {
            driver.get(url);
            try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
        } catch (Exception e) {
            System.err.println("openApplication failed: " + e.getMessage());
        }
    }

    @Step("Enter User ID: {0}")
    public void enterUserId(String userId) {
        if (userId == null || userId.isEmpty()) return;
        try {
            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(userIdInput));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
            el.clear();
            el.sendKeys(userId);
            return;
        } catch (Exception e) {
            System.out.println("userIdInput primary locate failed, trying fallbacks: " + e.getMessage());
        }

        By[] fallbacks = new By[]{
            By.name("username"),
            By.id("username"),
            By.xpath("//input[contains(@id,'user') or contains(@name,'user')]"),
            By.xpath("//input[@type='text']")
        };
        for (By b : fallbacks) {
            try {
                List<WebElement> els = driver.findElements(b);
                for (WebElement el : els) {
                    if (el.isDisplayed()) {
                        el.clear();
                        el.sendKeys(userId);
                        return;
                    }
                }
            } catch (Exception ignored) {}
        }
        System.err.println("enterUserId: could not locate user input field");
    }

    @Step("Enter Password")
    public void enterPassword(String password) {
        if (password == null || password.isEmpty()) return;
        try {
            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(passwordInput));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
            el.clear();
            el.sendKeys(password);
            return;
        } catch (Exception e) {
            System.out.println("passwordInput primary locate failed, trying fallbacks: " + e.getMessage());
        }

        By[] fallbacks = new By[]{
            By.name("password"),
            By.id("password"),
            By.xpath("//input[@type='password']"),
            By.xpath("//input[contains(@id,'pass') or contains(@name,'pass')]")
        };
        for (By b : fallbacks) {
            try {
                List<WebElement> els = driver.findElements(b);
                for (WebElement el : els) {
                    if (el.isDisplayed()) {
                        el.clear();
                        el.sendKeys(password);
                        return;
                    }
                }
            } catch (Exception ignored) {}
        }
        System.err.println("enterPassword: could not locate password input field");
    }

    @Step("Click Login button")
    public void clickLogin() {
        try {
            click(loginButton);
        } catch (Exception e) {
            System.out.println("Clicking login via Javascript fallback");
            try {
                WebElement btn = driver.findElement(loginButton);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            } catch (Exception ignored) {}
        }
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}

        // Handle Force Login if displayed
        try {
            List<WebElement> btns = driver.findElements(By.xpath("//button[contains(.,'Force Login') or contains(.,'force')]"));
            for (WebElement btn : btns) {
                if (btn.isDisplayed()) {
                    btn.click();
                    try { Thread.sleep(2500); } catch (InterruptedException ignored) {}
                    break;
                }
            }
        } catch (Exception ignored) {}
    }

    @Step("Click Next button post login")
    public void clickNextIfPresent() {
        try {
            List<WebElement> nextBtns = driver.findElements(nextButton);
            for (WebElement nb : nextBtns) {
                if (nb.isDisplayed()) {
                    nb.click();
                    try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
                    break;
                }
            }
        } catch (Exception ignored) {}
    }

    @Step("Login to Intalk application with User ID: {1}")
    public void login(String url, String userId, String password) {
        openApplication(url);
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl.contains("/dashboard") || currentUrl.contains("/settings") || currentUrl.contains("/campaigns")) {
            System.out.println("Already logged in. Skipping login steps.");
            return;
        }
        enterUserId(userId);
        enterPassword(password);
        clickLogin();
        clickNextIfPresent();
    }

    @Step("Get error message or toast message on page")
    public String getErrorMessage() {
        try {
            By errorLocator = By.xpath("//*[contains(@class,'error') or contains(@class,'alert') or contains(@class,'toast') or contains(@class,'danger') or contains(@class,'invalid-feedback') or contains(@id,'error') or contains(text(),'invalid') or contains(text(),'Invalid') or contains(text(),'required') or contains(text(),'Required')]");
            List<WebElement> errors = driver.findElements(errorLocator);
            for (WebElement err : errors) {
                if (err.isDisplayed() && !err.getText().trim().isEmpty()) {
                    return err.getText().trim();
                }
            }
        } catch (Exception ignored) {}
        return "";
    }

    @Step("Check if password field is masked")
    public boolean isPasswordMasked() {
        try {
            WebElement el = driver.findElement(passwordInput);
            String type = el.getAttribute("type");
            return "password".equalsIgnoreCase(type);
        } catch (Exception e) {
            return true;
        }
    }

    @Step("Get entered User ID value")
    public String getEnteredUserId() {
        try {
            WebElement el = driver.findElement(userIdInput);
            return el.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Get entered Password value")
    public String getEnteredPassword() {
        try {
            WebElement el = driver.findElement(passwordInput);
            return el.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Check if Forgot Password link is present")
    public boolean isForgotPasswordLinkPresent() {
        try {
            List<WebElement> els = driver.findElements(By.xpath("//a[contains(translate(text(),'FORGOT PASSWORD','forgot password'),'forgot') or contains(.,'Forgot')]"));
            for (WebElement el : els) {
                if (el.isDisplayed()) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    @Step("Logout if logged in")
    public void logoutIfLoggedIn() {
        try {
            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("/dashboard") || currentUrl.contains("/settings") || currentUrl.contains("/campaigns")) {
                List<WebElement> logoutBtns = driver.findElements(By.xpath("//*[contains(translate(text(),'LOGOUT','logout'),'logout') or contains(@href,'logout') or contains(@id,'logout')]"));
                for (WebElement btn : logoutBtns) {
                    if (btn.isDisplayed()) {
                        btn.click();
                        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
                        return;
                    }
                }
                // Fallback: clear cookies and navigate
                driver.manage().deleteAllCookies();
                driver.get("https://qapublic.intalk.cc/intalk");
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
            }
        } catch (Exception ignored) {}
    }
}
