package com.jobez.mobile.pages;

import com.jobez.mobile.base.MobileBasePage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

/**
 * Post-login dashboard skeleton — refine locators via Appium Inspector when building flows.
 */
public class MobileDashboardPage extends MobileBasePage {

    @AndroidFindBy(xpath = "//*[contains(@content-desc,'Dashboard') or contains(@text,'Dashboard')]")
    @iOSXCUITFindBy(accessibility = "Dashboard")
    private WebElement dashboardHeader;

    public MobileDashboardPage() {
        super();
    }

    public boolean isDashboardDisplayed() {
        return isVisible(dashboardHeader);
    }
}
