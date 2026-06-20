package com.jobez.web.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures WebDriver or Appium screenshots and returns the saved file path.
 */
public final class ScreenshotUtils {

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    public static String captureScreenshot(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot takesScreenshot)) {
            return null;
        }

        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String sanitizedTestName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path screenshotDir = Path.of(System.getProperty("user.dir"), "test-output", "screenshots");

        try {
            Files.createDirectories(screenshotDir);
        } catch (IOException exception) {
            throw new RuntimeException("Failed to create screenshot directory: " + screenshotDir, exception);
        }

        String fileName = sanitizedTestName + "_" + timestamp + ".png";
        Path filePath = screenshotDir.resolve(fileName);
        File screenshotFile = takesScreenshot.getScreenshotAs(OutputType.FILE);

        try {
            FileUtils.copyFile(screenshotFile, filePath.toFile());
            return filePath.toString();
        } catch (IOException exception) {
            throw new RuntimeException("Failed to save screenshot: " + filePath, exception);
        }
    }
}
