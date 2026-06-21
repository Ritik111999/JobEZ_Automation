package com.jobez.e2e.base;

import com.jobez.common.enums.PlatformType;
import com.jobez.mobile.config.DeviceRouter;
import com.jobez.mobile.config.MobileConfigReader;
import com.jobez.mobile.driver.MobileDriverFactory;
import com.jobez.mobile.driver.MobileDriverManager;
import com.jobez.web.driver.WebDriverFactory;
import com.jobez.web.driver.WebDriverManager;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Base test for E2E cross-platform flows on a single thread.
 * Mobile driver starts first, web second; web quits first on teardown, mobile second.
 */
public abstract class CrossPlatformBaseTest {

    protected AppiumDriver mobileDriver;
    protected WebDriver webDriver;

    @BeforeMethod(alwaysRun = true)
    @Parameters({"mobilePlatform"})
    public void setUpCrossPlatform(@Optional String mobilePlatform) {
        PlatformType platform = resolveMobilePlatform(mobilePlatform);
        DeviceRouter.acquire(platform);
        try {
            mobileDriver = MobileDriverFactory.createDriver(platform);
            MobileDriverManager.setDriver(mobileDriver);

            webDriver = WebDriverFactory.createDriver();
            WebDriverManager.setDriver(webDriver);
        } catch (RuntimeException exception) {
            MobileDriverManager.quitDriver();
            DeviceRouter.releaseCurrent();
            throw exception;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownCrossPlatform() {
        try {
            WebDriverManager.quitDriver();
            webDriver = null;

            MobileDriverManager.quitDriver();
        } finally {
            DeviceRouter.releaseCurrent();
            mobileDriver = null;
        }
    }

    protected PlatformType currentMobilePlatform() {
        return PlatformType.from(MobileConfigReader.get("mobile.platform", "ANDROID"));
    }

    protected boolean bothDriversActive() {
        return MobileDriverManager.isInitialized() && WebDriverManager.isInitialized();
    }

    private PlatformType resolveMobilePlatform(String mobilePlatform) {
        if (mobilePlatform != null && !mobilePlatform.isBlank()) {
            return PlatformType.from(mobilePlatform);
        }
        return currentMobilePlatform();
    }
}
