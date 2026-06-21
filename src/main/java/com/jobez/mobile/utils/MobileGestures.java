package com.jobez.mobile.utils;

import com.jobez.mobile.driver.MobileDriverManager;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Collections;
import java.util.function.Supplier;

/**
 * Reusable mobile gesture helpers (tap, swipe, scroll) for Appium drivers.
 */
public final class MobileGestures {

    private static final int DEFAULT_SWIPE_DURATION_MS = 600;
    private static final int MAX_SCROLL_ATTEMPTS = 8;

    private MobileGestures() {
    }

    public static void tapAt(int x, int y) {
        AppiumDriver driver = getDriver();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(tap));
    }

    public static void tapOnElement(WebElement element) {
        Point location = element.getLocation();
        Dimension size = element.getSize();
        tapAt(location.getX() + (size.getWidth() / 2), location.getY() + (size.getHeight() / 2));
    }

    public static void swipeUp() {
        swipeVertical(0.75, 0.25);
    }

    public static void swipeDown() {
        swipeVertical(0.25, 0.75);
    }

    public static void swipeLeft() {
        swipeHorizontal(0.75, 0.25);
    }

    public static void swipeRight() {
        swipeHorizontal(0.25, 0.75);
    }

    public static void scrollToBottom() {
        swipeUp();
    }

    public static void scrollToTop() {
        swipeDown();
    }

    public static void swipeOnElement(WebElement element, SwipeDirection direction) {
        Point location = element.getLocation();
        Dimension size = element.getSize();
        int centerX = location.getX() + (size.getWidth() / 2);
        int centerY = location.getY() + (size.getHeight() / 2);
        int deltaX = size.getWidth() / 3;
        int deltaY = size.getHeight() / 3;

        int endX = centerX;
        int endY = centerY;
        switch (direction) {
            case UP -> endY = centerY - deltaY;
            case DOWN -> endY = centerY + deltaY;
            case LEFT -> endX = centerX - deltaX;
            case RIGHT -> endX = centerX + deltaX;
        }

        performSwipe(centerX, centerY, endX, endY);
    }

    public static void scrollUntilVisible(Supplier<WebElement> elementSupplier) {
        MobileElementUtils elementUtils = new MobileElementUtils();
        for (int attempt = 0; attempt < MAX_SCROLL_ATTEMPTS; attempt++) {
            WebElement element = elementSupplier.get();
            if (elementUtils.isDisplayed(element)) {
                return;
            }
            swipeUp();
        }
        throw new IllegalStateException("Element not visible after " + MAX_SCROLL_ATTEMPTS + " scroll attempts");
    }

    private static void swipeVertical(double startYRatio, double endYRatio) {
        AppiumDriver driver = getDriver();
        Dimension size = driver.manage().window().getSize();
        int centerX = size.getWidth() / 2;
        int startY = (int) (size.getHeight() * startYRatio);
        int endY = (int) (size.getHeight() * endYRatio);
        performSwipe(centerX, startY, centerX, endY);
    }

    private static void swipeHorizontal(double startXRatio, double endXRatio) {
        AppiumDriver driver = getDriver();
        Dimension size = driver.manage().window().getSize();
        int centerY = size.getHeight() / 2;
        int startX = (int) (size.getWidth() * startXRatio);
        int endX = (int) (size.getWidth() * endXRatio);
        performSwipe(startX, centerY, endX, centerY);
    }

    private static void performSwipe(int startX, int startY, int endX, int endY) {
        AppiumDriver driver = getDriver();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(
                Duration.ofMillis(DEFAULT_SWIPE_DURATION_MS),
                PointerInput.Origin.viewport(),
                endX,
                endY
        ));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(swipe));
    }

    private static AppiumDriver getDriver() {
        return MobileDriverManager.getDriver();
    }
}
