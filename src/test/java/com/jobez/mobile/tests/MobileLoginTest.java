package com.jobez.mobile.tests;

import com.jobez.common.data.LoginCredentialsDataProvider;
import com.jobez.common.enums.PlatformType;
import com.jobez.common.enums.UserRole;
import com.jobez.mobile.base.MobileBaseTest;
import com.jobez.mobile.pages.MobileDashboardPage;
import com.jobez.mobile.pages.MobileLoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class MobileLoginTest extends MobileBaseTest {

    @Test(
            dataProvider = "mobileLoginCredentials",
            dataProviderClass = LoginCredentialsDataProvider.class,
            description = "Customer and Vendor mobile login using dual-locator POM"
    )
    public void mobileLogin(UserRole role, String username, String password, PlatformType expectedPlatform) {
        assertMobilePlatform(expectedPlatform, PlatformType.ANDROID);

        MobileLoginPage loginPage = new MobileLoginPage();
        loginPage.performLogin(username, password);

        MobileDashboardPage dashboardPage = new MobileDashboardPage();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should appear after login for " + role);
    }

    private void assertMobilePlatform(PlatformType dataPlatform, PlatformType requiredRuntimePlatform) {
        if (dataPlatform != requiredRuntimePlatform) {
            throw new IllegalStateException("Data provider platform mismatch: " + dataPlatform);
        }
        if (currentMobilePlatform() != requiredRuntimePlatform) {
            throw new IllegalStateException(
                    "Set mobile.platform=" + requiredRuntimePlatform + " in mobile-config.properties"
            );
        }
    }
}
