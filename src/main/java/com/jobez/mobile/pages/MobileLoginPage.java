package com.jobez.mobile.pages;

import com.jobez.mobile.base.MobileBasePage;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

/**
 * Sample login screen demonstrating the single-script, dual-locator pattern.
 * Android and iOS share one class; Appium resolves the correct annotation at runtime.
 *
 * <p>Locators derived from JobEZ Ionic login screen (Appium Inspector).
 * Refine xpath/class-chain values after re-inspecting if the app UI changes.
 */
public class MobileLoginPage extends MobileBasePage {

    @AndroidFindBy(xpath = "//android.widget.EditText[contains(@resource-id,'ion-input-0')]")
    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeTextField[`name == \"ion-input-0\"`]")
    private WebElement usernameInput;

    @AndroidFindBy(xpath = "//android.widget.EditText[contains(@resource-id,'ion-input-1')]")
    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeSecureTextField[`name == \"ion-input-1\"`]")
    private WebElement passwordInput;

    @AndroidFindBy(xpath = "//*[@text='SIGN IN' or @content-desc='SIGN IN']")
    @iOSXCUITFindBy(accessibility = "SIGN IN")
    private WebElement loginButton;

    public MobileLoginPage() {
        super();
    }

    public void performLogin(String username, String password) {
        sendKeysWhenVisible(usernameInput, username);
        sendKeysWhenVisible(passwordInput, password);
        clickWhenVisible(loginButton);
    }
}
