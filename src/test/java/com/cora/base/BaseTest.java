package com.cora.base;

import com.cora.config.ConfigReader;
import com.cora.driver.DriverFactory;
import com.cora.driver.DriverManager;
import com.cora.enums.Platform;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    @Parameters({"platform"})
    public void setUp(@Optional String platform) {
        if (platform != null && !platform.isBlank()) {
            System.setProperty("platform", platform);
        }

        driver = DriverFactory.createDriver();
        DriverManager.setDriver(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    protected Platform currentPlatform() {
        return Platform.from(ConfigReader.get("platform", "WEB"));
    }
}
