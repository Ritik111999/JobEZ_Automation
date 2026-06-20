package com.jobez.web.base;

import com.jobez.web.driver.WebDriverFactory;
import com.jobez.web.driver.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class WebBaseTest {

    protected WebDriver webDriver;

    @BeforeMethod(alwaysRun = true)
    public void setUpWeb() {
        webDriver = WebDriverFactory.createDriver();
        WebDriverManager.setDriver(webDriver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownWeb() {
        WebDriverManager.quitDriver();
        webDriver = null;
    }
}
