package com.jobez.e2e.support;

import com.jobez.mobile.driver.MobileDriverManager;
import com.jobez.web.driver.WebDriverManager;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebDriver;

/**
 * Guard helpers for E2E tests that require both drivers on the same thread.
 */
public final class DualDriverSupport {

    private DualDriverSupport() {
    }

    public static AppiumDriver requireMobileDriver() {
        if (!MobileDriverManager.isInitialized()) {
            throw new IllegalStateException("Mobile AppiumDriver is not initialized for this E2E test thread");
        }
        return MobileDriverManager.getDriver();
    }

    public static WebDriver requireWebDriver() {
        if (!WebDriverManager.isInitialized()) {
            throw new IllegalStateException("Web WebDriver is not initialized for this E2E test thread");
        }
        return WebDriverManager.getDriver();
    }

    public static void assertBothDriversReady() {
        requireMobileDriver();
        requireWebDriver();
    }
}
