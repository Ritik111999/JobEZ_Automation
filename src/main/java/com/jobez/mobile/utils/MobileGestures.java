package com.jobez.mobile.utils;

import com.jobez.mobile.driver.MobileDriverManager;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Collections;

/**
 * Reusable mobile gesture helpers (tap, swipe, scroll) for Appium drivers.
 */
public final class MobileGestures {

    private MobileGestures() {
    }

    public static void tapAt(int x, int y) {
        AppiumDriver driver = MobileDriverManager.getDriver();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(tap));
    }

    public static void swipeUp() {
        swipeVertical(0.75, 0.25);
    }

    public static void swipeDown() {
        swipeVertical(0.25, 0.75);
    }

    public static void scrollToBottom() {
        swipeUp();
    }

    private static void swipeVertical(double startYRatio, double endYRatio) {
        AppiumDriver driver = MobileDriverManager.getDriver();
        Dimension size = driver.manage().window().getSize();
        int centerX = size.getWidth() / 2;
        int startY = (int) (size.getHeight() * startYRatio);
        int endY = (int) (size.getHeight() * endYRatio);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), centerX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(swipe));
    }
}
