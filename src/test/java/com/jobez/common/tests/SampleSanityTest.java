package com.jobez.common.tests;

import com.jobez.mobile.config.MobileConfigReader;
import com.jobez.web.config.WebConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SampleSanityTest {

    @Test(description = "Validates mobile configuration loads successfully")
    public void verifyMobileConfigurationLoads() {
        String platform = MobileConfigReader.get("mobile.platform", "ANDROID");
        int explicitWait = MobileConfigReader.getInt("mobile.explicit.wait.seconds", 15);

        Assert.assertFalse(platform.isBlank(), "Mobile platform should be configured");
        Assert.assertTrue(explicitWait > 0, "Mobile explicit wait should be greater than zero");
    }

    @Test(description = "Validates web configuration loads successfully")
    public void verifyWebConfigurationLoads() {
        String adminUrl = WebConfigReader.get("admin.base.url");
        int explicitWait = WebConfigReader.getInt("web.explicit.wait.seconds", 15);

        Assert.assertFalse(adminUrl.isBlank(), "Admin base URL should be configured");
        Assert.assertTrue(explicitWait > 0, "Web explicit wait should be greater than zero");
    }
}
