package com.intalk.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class DriverManager {
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    public static WebDriver getDriver() {
        if (driverThreadLocal.get() == null) {
            String localChromedriver = System.getProperty("chrome.driver.path");
            try {
                if (localChromedriver != null && !localChromedriver.trim().isEmpty()) {
                    System.setProperty("webdriver.chrome.driver", localChromedriver);
                    System.out.println("Using local chromedriver: " + localChromedriver);
                } else {
                    WebDriverManager.chromedriver().setup();
                }
            } catch (Exception e) {
                System.err.println("Failed to setup chromedriver via WebDriverManager: " + e.getMessage());
            }
            ChromeOptions options = new ChromeOptions();
            
            // Allow toggling headless mode via system property -Dheadless (default false for visible browser UI execution)
            boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
            if (headless) {
                options.addArguments("--headless=new");
            }

            // Suppress microphone / camera permission prompts (as shown in user screenshot)
            options.addArguments("--use-fake-ui-for-media-stream");
            options.addArguments("--use-fake-device-for-media-stream");

            Map<String, Object> prefs = new HashMap<>();
            prefs.put("profile.default_content_setting_values.media_stream_mic", 1); // 1 = Allow
            prefs.put("profile.default_content_setting_values.notifications", 1);
            options.setExperimentalOption("prefs", prefs);

            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--remote-allow-origins=*");
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-popup-blocking");
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-infobars");
            options.addArguments("--start-maximized");
            options.addArguments("--window-size=1920,1080");

            WebDriver driver;
            try {
                driver = new ChromeDriver(options);
            } catch (Exception e) {
                System.err.println("Could not start ChromeDriver: " + e.getMessage());
                throw e;
            }
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            try {
                driver.manage().window().maximize();
            } catch (Exception ignored) {}
            driverThreadLocal.set(driver);
        }
        return driverThreadLocal.get();
    }

    public static WebDriver getExistingDriver() {
        return driverThreadLocal.get();
    }

    public static void quitDriver() {
        if (driverThreadLocal.get() != null) {
            try {
                driverThreadLocal.get().quit();
            } catch (Exception ignored) {
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}
