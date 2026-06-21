package com.jobez.mobile.base;

import com.jobez.common.enums.PlatformType;
import com.jobez.mobile.config.DeviceRouter;
import com.jobez.mobile.config.MobileConfigReader;
import com.jobez.mobile.driver.MobileDriverFactory;
import com.jobez.mobile.driver.MobileDriverManager;
import io.appium.java_client.AppiumDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public abstract class MobileBaseTest {

    protected AppiumDriver mobileDriver;

    @BeforeMethod(alwaysRun = true)
    @Parameters({"mobilePlatform"})
    public void setUpMobile(@Optional String mobilePlatform) {
        PlatformType platform = resolveMobilePlatform(mobilePlatform);
        DeviceRouter.acquire(platform);
        try {
            mobileDriver = MobileDriverFactory.createDriver(platform);
            MobileDriverManager.setDriver(mobileDriver);
        } catch (RuntimeException exception) {
            DeviceRouter.releaseCurrent();
            throw exception;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownMobile() {
        try {
            MobileDriverManager.quitDriver();
        } finally {
            DeviceRouter.releaseCurrent();
            mobileDriver = null;
        }
    }

    protected PlatformType currentMobilePlatform() {
        return PlatformType.from(MobileConfigReader.get("mobile.platform", "ANDROID"));
    }

    private PlatformType resolveMobilePlatform(String mobilePlatform) {
        if (mobilePlatform != null && !mobilePlatform.isBlank()) {
            return PlatformType.from(mobilePlatform);
        }
        return currentMobilePlatform();
    }
}
