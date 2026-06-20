package com.jobez.web.driver;

import org.openqa.selenium.WebDriver;

public final class WebDriverManager {

    private static final ThreadLocal<WebDriver> WEB_DRIVER = new ThreadLocal<>();

    private WebDriverManager() {
    }

    public static void setDriver(WebDriver driver) {
        WEB_DRIVER.set(driver);
    }

    public static WebDriver getDriver() {
        WebDriver driver = WEB_DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("Web WebDriver is not initialized for the current thread");
        }
        return driver;
    }

    public static boolean isInitialized() {
        return WEB_DRIVER.get() != null;
    }

    public static void quitDriver() {
        WebDriver driver = WEB_DRIVER.get();
        if (driver != null) {
            driver.quit();
            WEB_DRIVER.remove();
        }
    }
}
