package com.jobez.web.listeners;

import com.jobez.mobile.driver.MobileDriverManager;
import com.jobez.web.config.WebConfigReader;
import com.jobez.web.driver.WebDriverManager;
import com.jobez.web.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Lightweight TestNG listener for failure screenshots (web and mobile drivers).
 * Extent PDF reporting is deferred to a later step.
 */
public class WebTestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        if (!WebConfigReader.getBoolean("screenshot.on.fail", true)) {
            return;
        }

        WebDriver driver = resolveActiveDriver();
        if (driver == null) {
            return;
        }

        ScreenshotUtils.captureScreenshot(
                driver,
                result.getMethod().getMethodName() + "_T" + Thread.currentThread().threadId()
        );
    }

    private WebDriver resolveActiveDriver() {
        if (WebDriverManager.isInitialized()) {
            return WebDriverManager.getDriver();
        }
        if (MobileDriverManager.isInitialized()) {
            return MobileDriverManager.getDriver();
        }
        return null;
    }
}
