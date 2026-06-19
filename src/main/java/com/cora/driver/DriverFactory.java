package com.cora.driver;

import com.cora.config.ConfigReader;
import com.cora.enums.BrowserType;
import com.cora.enums.Platform;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        Platform platform = Platform.from(ConfigReader.get("platform", "WEB"));

        return switch (platform) {
            case WEB -> createWebDriver();
            case ANDROID -> createAndroidDriver();
            case IOS -> createIosDriver();
        };
    }

    private static WebDriver createWebDriver() {
        BrowserType browser = BrowserType.from(ConfigReader.get("browser", "chrome"));
        WebDriver driver = switch (browser) {
            case CHROME -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--start-maximized");
                options.addArguments("--disable-notifications");
                yield new ChromeDriver(options);
            }
            case FIREFOX -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = new FirefoxOptions();
                options.addArguments("--width=1920", "--height=1080");
                yield new FirefoxDriver(options);
            }
            case EDGE -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions options = new EdgeOptions();
                options.addArguments("--start-maximized");
                yield new EdgeDriver(options);
            }
        };

        applyTimeouts(driver);
        driver.get(ConfigReader.get("admin.base.url"));
        return driver;
    }

    private static AppiumDriver createAndroidDriver() {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("platformName", ConfigReader.get("android.platform.name"));
        capabilities.setCapability("appium:automationName", ConfigReader.get("android.automation.name"));
        capabilities.setCapability("appium:deviceName", ConfigReader.get("android.device.name"));
        capabilities.setCapability("appium:appPackage", ConfigReader.get("android.app.package"));
        capabilities.setCapability("appium:appActivity", ConfigReader.get("android.app.activity"));
        capabilities.setCapability("appium:noReset", ConfigReader.getBoolean("android.no.reset", true));
        capabilities.setCapability("appium:fullReset", ConfigReader.getBoolean("android.full.reset", false));
        capabilities.setCapability("appium:autoGrantPermissions", true);
        capabilities.setCapability("appium:ignoreHiddenApiPolicyError", true);
        capabilities.setCapability("appium:newCommandTimeout", 300);

        String appPath = ConfigReader.get("android.app.path", "");
        if (!appPath.isBlank()) {
            capabilities.setCapability("appium:app", appPath);
        }

        AndroidDriver driver = new AndroidDriver(appiumServerUrl(), capabilities);
        applyTimeouts(driver);
        return driver;
    }

    private static AppiumDriver createIosDriver() {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("platformName", ConfigReader.get("ios.platform.name"));
        capabilities.setCapability("appium:automationName", ConfigReader.get("ios.automation.name"));
        capabilities.setCapability("appium:deviceName", ConfigReader.get("ios.device.name"));
        capabilities.setCapability("appium:bundleId", ConfigReader.get("ios.bundle.id"));
        capabilities.setCapability("appium:noReset", ConfigReader.getBoolean("ios.no.reset", true));
        capabilities.setCapability("appium:fullReset", ConfigReader.getBoolean("ios.full.reset", false));
        capabilities.setCapability("appium:newCommandTimeout", 300);

        String udid = ConfigReader.get("ios.udid", "");
        if (!udid.isBlank()) {
            capabilities.setCapability("appium:udid", udid);
        }

        String appPath = ConfigReader.get("ios.app.path", "");
        if (!appPath.isBlank()) {
            capabilities.setCapability("appium:app", appPath);
        }

        IOSDriver driver = new IOSDriver(appiumServerUrl(), capabilities);
        applyTimeouts(driver);
        return driver;
    }

    private static URL appiumServerUrl() {
        try {
            return new URL(ConfigReader.get("appium.server.url"));
        } catch (MalformedURLException exception) {
            throw new IllegalStateException("Invalid Appium server URL", exception);
        }
    }

    private static void applyTimeouts(WebDriver driver) {
        int implicitWait = ConfigReader.getInt("implicit.wait.seconds", 0);
        int explicitWait = ConfigReader.getInt("explicit.wait.seconds", 15);

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(explicitWait));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(explicitWait));
    }
}
