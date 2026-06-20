package com.jobez.mobile.driver;

import com.jobez.common.enums.PlatformType;
import com.jobez.mobile.config.MobileConfigReader;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Map;

public final class MobileDriverFactory {

    private MobileDriverFactory() {
    }

    public static AppiumDriver createDriver() {
        return createDriver(MobileConfigReader.getTargetPlatform());
    }

    public static AppiumDriver createDriver(PlatformType platform) {
        AppiumDriver driver = switch (platform) {
            case ANDROID -> createAndroidDriver();
            case IOS -> createIosDriver();
            case WEB -> throw new IllegalStateException(
                    "MobileDriverFactory does not support WEB. Use WebDriverFactory for Admin PWA."
            );
        };

        applyTimeouts(driver);
        return driver;
    }

    private static AndroidDriver createAndroidDriver() {
        Map<String, Object> capabilityMap = MobileConfigReader.getAndroidCapabilities().toCapabilityMap();
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilityMap.forEach(capabilities::setCapability);
        return new AndroidDriver(appiumServerUrl(), capabilities);
    }

    private static IOSDriver createIosDriver() {
        Map<String, Object> capabilityMap = MobileConfigReader.getIosCapabilities().toCapabilityMap();
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilityMap.forEach(capabilities::setCapability);
        return new IOSDriver(appiumServerUrl(), capabilities);
    }

    private static URL appiumServerUrl() {
        try {
            return new URL(MobileConfigReader.getAppiumServerUrl());
        } catch (MalformedURLException exception) {
            throw new IllegalStateException("Invalid Appium server URL", exception);
        }
    }

    private static void applyTimeouts(AppiumDriver driver) {
        int implicitWait = MobileConfigReader.getInt("mobile.implicit.wait.seconds", 0);
        int commandTimeout = MobileConfigReader.getInt("mobile.explicit.wait.seconds", 15);

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(commandTimeout));
    }
}
