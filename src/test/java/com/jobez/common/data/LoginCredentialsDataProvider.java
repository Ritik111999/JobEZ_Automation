package com.jobez.common.data;

import com.jobez.common.ConfigConstants;
import com.jobez.common.enums.PlatformType;
import com.jobez.common.enums.UserRole;
import org.testng.annotations.DataProvider;

public final class LoginCredentialsDataProvider {

    private LoginCredentialsDataProvider() {
    }

    @DataProvider(name = "adminLoginCredentials")
    public static Object[][] adminLoginCredentials() {
        ConfigConstants.Credentials credentials = ConfigConstants.Admin.credentials();
        return new Object[][]{
                {UserRole.ADMIN, credentials.username(), credentials.password(), PlatformType.WEB}
        };
    }

    @DataProvider(name = "mobileLoginCredentials")
    public static Object[][] mobileLoginCredentials() {
        ConfigConstants.Credentials customer = ConfigConstants.Customer.credentials();
        ConfigConstants.Credentials vendor = ConfigConstants.Vendor.credentials();
        return new Object[][]{
                {UserRole.CUSTOMER, customer.username(), customer.password(), PlatformType.ANDROID},
                {UserRole.VENDOR, vendor.username(), vendor.password(), PlatformType.ANDROID}
        };
    }

    @DataProvider(name = "allLoginCredentials")
    public static Object[][] allLoginCredentials() {
        ConfigConstants.Credentials admin = ConfigConstants.Admin.credentials();
        ConfigConstants.Credentials customer = ConfigConstants.Customer.credentials();
        ConfigConstants.Credentials vendor = ConfigConstants.Vendor.credentials();
        return new Object[][]{
                {UserRole.ADMIN, admin.username(), admin.password(), PlatformType.WEB},
                {UserRole.CUSTOMER, customer.username(), customer.password(), PlatformType.ANDROID},
                {UserRole.VENDOR, vendor.username(), vendor.password(), PlatformType.ANDROID}
        };
    }
}
