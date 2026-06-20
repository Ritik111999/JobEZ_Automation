package com.jobez.web.tests;

import com.jobez.common.ConfigConstants;
import com.jobez.common.data.LoginCredentialsDataProvider;
import com.jobez.common.enums.PlatformType;
import com.jobez.common.enums.UserRole;
import com.jobez.web.base.WebBaseTest;
import com.jobez.web.pages.AdminApprovalPage;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class AdminApprovalTest extends WebBaseTest {

    @Test(
            dataProvider = "adminLoginCredentials",
            dataProviderClass = LoginCredentialsDataProvider.class,
            description = "Admin PWA login and navigate to pending approvals"
    )
    public void adminApprovalFlow(UserRole role, String username, String password, PlatformType expectedPlatform) {
        assertRoleAndPlatform(role, UserRole.ADMIN, expectedPlatform, PlatformType.WEB);

        webDriver.get(ConfigConstants.Admin.baseUrl());

        // AdminLoginPage adminLoginPage = new AdminLoginPage();
        // adminLoginPage.performLogin(username, password);

        AdminApprovalPage approvalPage = new AdminApprovalPage();
        approvalPage.openPendingApprovals();

        throw new SkipException("Wire AdminLoginPage POM and approval locators, then remove this skip.");
    }

    private void assertRoleAndPlatform(
            UserRole actualRole,
            UserRole expectedRole,
            PlatformType dataPlatform,
            PlatformType requiredRuntimePlatform
    ) {
        if (expectedRole != null && actualRole != expectedRole) {
            throw new IllegalStateException("Unexpected role in data provider: " + actualRole);
        }
        if (dataPlatform != requiredRuntimePlatform) {
            throw new IllegalStateException("Data provider platform mismatch: " + dataPlatform);
        }
    }
}
