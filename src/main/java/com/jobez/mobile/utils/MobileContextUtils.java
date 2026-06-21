package com.jobez.mobile.utils;

import com.jobez.mobile.driver.MobileDriverManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.remote.SupportsContextSwitching;

import java.util.Set;

/**
 * Context switching for hybrid Ionic apps (NATIVE_APP ↔ WEBVIEW).
 */
public final class MobileContextUtils {

    private MobileContextUtils() {
    }

    public static String getCurrentContext() {
        return contextDriver().getContext();
    }

    public static void switchToNativeContext() {
        contextDriver().context("NATIVE_APP");
    }

    public static void switchToWebViewContext() {
        Set<String> contexts = contextDriver().getContextHandles();
        for (String context : contexts) {
            if (context.contains("WEBVIEW")) {
                contextDriver().context(context);
                return;
            }
        }
        throw new IllegalStateException("No WEBVIEW context found. Available: " + contexts);
    }

    public static void switchToWebViewContext(String partialName) {
        Set<String> contexts = contextDriver().getContextHandles();
        for (String context : contexts) {
            if (context.contains(partialName)) {
                contextDriver().context(context);
                return;
            }
        }
        throw new IllegalStateException(
                "No WEBVIEW context matching '" + partialName + "'. Available: " + contexts
        );
    }

    public static void inWebView(Runnable action) {
        SupportsContextSwitching contextDriver = contextDriver();
        String originalContext = contextDriver.getContext();
        try {
            if (!originalContext.contains("WEBVIEW")) {
                switchToWebViewContext();
            }
            action.run();
        } finally {
            if (!originalContext.equals(contextDriver.getContext())) {
                contextDriver.context(originalContext);
            }
        }
    }

    private static SupportsContextSwitching contextDriver() {
        AppiumDriver driver = MobileDriverManager.getDriver();
        if (driver instanceof SupportsContextSwitching contextSwitching) {
            return contextSwitching;
        }
        throw new IllegalStateException("Driver does not support context switching: " + driver.getClass().getName());
    }
}
