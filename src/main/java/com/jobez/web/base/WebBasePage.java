package com.jobez.web.base;

import com.jobez.web.config.WebConfigReader;
import com.jobez.web.driver.WebDriverManager;
import com.jobez.web.utils.WebElementUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.net.URI;

/**
 * Abstract base for Admin PWA Page Object classes.
 * Uses {@link By} locators via {@link WebElementUtils} to reduce stale-element failures.
 */
public abstract class WebBasePage {

    private static final By[] DEFAULT_ADMIN_LOADERS = {
            By.cssSelector("[class*='loading']"),
            By.cssSelector("[class*='spinner']"),
            By.cssSelector("ion-loading"),
            By.cssSelector(".loader")
    };

    protected final WebDriver driver;
    protected final WebElementUtils utils;

    protected WebBasePage() {
        this(WebDriverManager.getDriver());
    }

    protected WebBasePage(WebDriver driver) {
        this.driver = driver;
        this.utils = new WebElementUtils(driver);
    }

    protected void openAdminPath(String path) {
        navigateWithRetry(path);
    }

    protected boolean isOnPage(String urlFragment) {
        return utils.getCurrentUrl().contains(urlFragment);
    }

    protected void waitForAdminPageReady() {
        for (By loader : DEFAULT_ADMIN_LOADERS) {
            try {
                utils.waitForLoaderToDisappear(loader);
            } catch (RuntimeException ignored) {
                // Loader selector not present on this screen
            }
        }
        utils.waitForPageLoad();
    }

    /** Retries {@code driver.get()} when Chrome page-load is slow under parallel load. */
    protected void navigateWithRetry(String path) {
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        String url = adminSiteOrigin() + normalizedPath;
        int maxAttempts = WebConfigReader.getInt("navigation.retry.count", 2);

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                driver.get(url);
                return;
            } catch (RuntimeException exception) {
                if (attempt == maxAttempts) {
                    throw exception;
                }
            }
        }
    }

    protected String adminSiteOrigin() {
        URI uri = URI.create(WebConfigReader.get("admin.base.url"));
        String port = uri.getPort() > 0 ? ":" + uri.getPort() : "";
        return uri.getScheme() + "://" + uri.getHost() + port;
    }
}
