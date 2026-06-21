package com.jobez.mobile.utils;

import com.jobez.mobile.config.MobileConfigReader;
import com.jobez.mobile.driver.MobileDriverManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumFluentWait;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.util.Collections;
import java.util.function.Supplier;

/**
 * Reusable element interactions for mobile POMs (Android + iOS, dual-locator WebElements).
 */
public class MobileElementUtils {

    private final AppiumDriver driver;
    private final AppiumFluentWait<AppiumDriver> wait;

    public MobileElementUtils() {
        this(MobileDriverManager.getDriver());
    }

    public MobileElementUtils(AppiumDriver driver) {
        this.driver = driver;
        Duration waitDuration = Duration.ofSeconds(
                MobileConfigReader.getInt("mobile.explicit.wait.seconds", 15)
        );
        this.wait = new AppiumFluentWait<>(driver);
        this.wait.withTimeout(waitDuration);
    }

    public void click(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    public void sendKeys(WebElement element, String text) {
        WebElement visible = wait.until(ExpectedConditions.visibilityOf(element));
        visible.clear();
        visible.sendKeys(text);
    }

    public void sendKeysWithoutClear(WebElement element, String text) {
        wait.until(ExpectedConditions.visibilityOf(element)).sendKeys(text);
    }

    public String getText(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element)).getText().trim();
    }

    public String getAttribute(WebElement element, String attributeName) {
        return wait.until(ExpectedConditions.visibilityOf(element)).getAttribute(attributeName);
    }

    public boolean isDisplayed(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).isDisplayed();
        } catch (RuntimeException exception) {
            return false;
        }
    }

    public boolean isEnabled(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).isEnabled();
        } catch (RuntimeException exception) {
            return false;
        }
    }

    public void tap(WebElement element) {
        MobileGestures.tapOnElement(element);
    }

    public void longPress(WebElement element, int durationMs) {
        Point location = element.getLocation();
        Dimension size = element.getSize();
        int centerX = location.getX() + (size.getWidth() / 2);
        int centerY = location.getY() + (size.getHeight() / 2);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence longPress = new Sequence(finger, 1);
        longPress.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, centerY));
        longPress.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        longPress.addAction(finger.createPointerMove(Duration.ofMillis(durationMs), PointerInput.Origin.viewport(), centerX, centerY));
        longPress.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(longPress));
    }

    public void scrollToElement(WebElement element) {
        MobileGestures.scrollUntilVisible(() -> element);
    }

    public void hideKeyboard() {
        if (driver instanceof AndroidDriver androidDriver) {
            androidDriver.hideKeyboard();
        } else if (driver instanceof IOSDriver iosDriver) {
            iosDriver.hideKeyboard();
        }
    }

    public void waitForSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(exception);
        }
    }

    public AppiumDriver getDriver() {
        return driver;
    }
}
