package com.jobez.e2e.flows;

import com.jobez.common.ConfigConstants;
import com.jobez.e2e.base.CrossPlatformBaseTest;
import com.jobez.e2e.support.DualDriverSupport;
import com.jobez.mobile.pages.MobileLoginPage;
import com.jobez.web.pages.AdminApprovalPage;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * E2E flow: mobile action → Admin PWA approval → mobile verify.
 */
public class E2EApprovalFlowTest extends CrossPlatformBaseTest {

    @Test(description = "E2E: Customer submits on mobile, Admin approves on PWA, Customer verifies on mobile")
    public void customerSubmitAdminApproveMobileVerify() {
        DualDriverSupport.assertBothDriversReady();

        ConfigConstants.Credentials customer = ConfigConstants.Customer.credentials();

        // Phase 1 — Mobile submit
        MobileLoginPage mobileLogin = new MobileLoginPage();
        mobileLogin.performLogin(customer.username(), customer.password());
        // featurePage.submitActionRequiringApproval();

        // Phase 2 — Admin PWA approval
        webDriver.get(ConfigConstants.Admin.baseUrl());
        // AdminLoginPage adminLogin = new AdminLoginPage();
        // adminLogin.performLogin(ConfigConstants.Admin.credentials());
        AdminApprovalPage approvalPage = new AdminApprovalPage();
        approvalPage.openPendingApprovals();
        // approvalPage.approvePendingRequest();

        // Phase 3 — Mobile verify
        // mobileFeaturePage.verifyApprovedState();

        throw new SkipException("Wire feature POMs and approval locators, then remove this skip.");
    }
}
