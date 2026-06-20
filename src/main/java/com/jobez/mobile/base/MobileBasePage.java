package com.jobez.mobile.base;

import com.jobez.mobile.config.MobileConfigReader;
import com.jobez.mobile.driver.MobileDriverManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumFluentWait;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

/**
 * Core base page for mobile POMs using Appium's dual-locator {@code PageFactory} pattern.
 * Single script runs on Android and iOS via {@code @AndroidFindBy} + {@code @iOSXCUITFindBy}.
 */
public abstract class MobileBasePage {

    protected final AppiumDriver driver;
    protected final AppiumFluentWait<AppiumDriver> wait;
    protected final int explicitWaitSeconds;

    protected MobileBasePage() {
        this(MobileDriverManager.getDriver());
    }

    protected MobileBasePage(AppiumDriver driver) {
        this.driver = driver;
        this.explicitWaitSeconds = MobileConfigReader.getInt("mobile.explicit.wait.seconds", 15);
        Duration waitDuration = Duration.ofSeconds(explicitWaitSeconds);

        this.wait = new AppiumFluentWait<>(driver);
        this.wait.withTimeout(waitDuration);

        PageFactory.initElements(new AppiumFieldDecorator(driver, waitDuration), this);
    }

    protected void clickWhenVisible(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    protected void sendKeysWhenVisible(WebElement element, String text) {
        WebElement visible = wait.until(ExpectedConditions.visibilityOf(element));
        visible.clear();
        visible.sendKeys(text);
    }

    protected String getTextWhenVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element)).getText().trim();
    }

    protected boolean isVisible(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).isDisplayed();
        } catch (RuntimeException exception) {
            return false;
        }
    }
}
