package com.jobez.mobile.utils;

import com.jobez.common.util.TestFileUtils;
import com.jobez.common.enums.PlatformType;
import com.jobez.mobile.config.MobileConfigReader;
import com.jobez.mobile.driver.MobileDriverManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.nio.file.Path;

/**
 * File upload helpers for Android and iOS (native + hybrid WebView file inputs).
 */
public final class MobileFileUploadUtils {

    private static final String ANDROID_DEVICE_DIR = "/sdcard/Download/";

    private MobileFileUploadUtils() {
    }

    public static void uploadFile(WebElement fileInput, String filePath) {
        Path localFile = TestFileUtils.resolve(filePath);
        PlatformType platform = MobileConfigReader.getTargetPlatform();
        String devicePath = switch (platform) {
            case ANDROID -> pushFileToDevice(localFile, ANDROID_DEVICE_DIR + localFile.getFileName());
            case IOS -> pushFileToDevice(localFile, iosDocumentsPath(localFile.getFileName().toString()));
            case WEB -> throw new IllegalStateException("Use WebElementUtils.uploadFile for Admin PWA.");
        };

        Runnable setFileOnInput = () -> fileInput.sendKeys(devicePath);

        if (isWebViewContext()) {
            setFileOnInput.run();
        } else {
            MobileContextUtils.inWebView(setFileOnInput);
        }
    }

    public static void uploadFileAndroid(String filePath) {
        Path localFile = TestFileUtils.resolve(filePath);
        pushFileToDevice(localFile, ANDROID_DEVICE_DIR + localFile.getFileName());
    }

    public static void uploadFileIos(String filePath) {
        Path localFile = TestFileUtils.resolve(filePath);
        pushFileToDevice(localFile, iosDocumentsPath(localFile.getFileName().toString()));
    }

    public static String pushFileToDevice(Path localFile, String devicePath) {
        AppiumDriver driver = MobileDriverManager.getDriver();
        try {
            if (driver instanceof AndroidDriver androidDriver) {
                androidDriver.pushFile(devicePath, localFile.toFile());
                return devicePath;
            }
            if (driver instanceof IOSDriver iosDriver) {
                iosDriver.pushFile(devicePath, localFile.toFile());
                return devicePath;
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to push file to device: " + devicePath, exception);
        }
        throw new IllegalStateException("Unsupported driver for mobile file upload: " + driver.getClass().getName());
    }

    public static void uploadImage(WebElement trigger, String imagePath) {
        uploadFile(trigger, imagePath);
    }

    public static void uploadDocument(WebElement trigger, String documentPath) {
        uploadFile(trigger, documentPath);
    }

    public static Path resolveTestFile(String fileNameOrPath) {
        return TestFileUtils.resolve(fileNameOrPath);
    }

    private static String iosDocumentsPath(String fileName) {
        String bundleId = MobileConfigReader.get("ios.bundle.id", "io.jobez.com");
        return "@" + bundleId + ":documents/" + fileName;
    }

    private static boolean isWebViewContext() {
        return MobileContextUtils.getCurrentContext().contains("WEBVIEW");
    }
}
