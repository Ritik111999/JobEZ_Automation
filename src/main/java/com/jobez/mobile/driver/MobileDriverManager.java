package com.jobez.mobile.driver;

import io.appium.java_client.AppiumDriver;

public final class MobileDriverManager {

    private static final ThreadLocal<AppiumDriver> MOBILE_DRIVER = new ThreadLocal<>();

    private MobileDriverManager() {
    }

    public static void setDriver(AppiumDriver driver) {
        MOBILE_DRIVER.set(driver);
    }

    public static AppiumDriver getDriver() {
        AppiumDriver driver = MOBILE_DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("Mobile AppiumDriver is not initialized for the current thread");
        }
        return driver;
    }

    public static boolean isInitialized() {
        return MOBILE_DRIVER.get() != null;
    }

    public static void quitDriver() {
        AppiumDriver driver = MOBILE_DRIVER.get();
        if (driver != null) {
            driver.quit();
            MOBILE_DRIVER.remove();
        }
    }
}
