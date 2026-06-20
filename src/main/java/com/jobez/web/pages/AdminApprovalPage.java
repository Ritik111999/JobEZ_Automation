package com.jobez.web.pages;

import com.jobez.web.base.WebBasePage;
import org.openqa.selenium.By;

/**
 * Admin PWA approval screen skeleton — refine locators via Chrome DevTools when building flows.
 */
public class AdminApprovalPage extends WebBasePage {

    private static final By PENDING_APPROVALS_HEADER = By.cssSelector("h1, h2, [class*='approval'], [class*='pending']");

    public AdminApprovalPage() {
        super();
    }

    public boolean isPendingApprovalsVisible() {
        return utils.isDisplayed(PENDING_APPROVALS_HEADER);
    }

    public void openPendingApprovals() {
        navigateWithRetry("/approvals");
    }
}
