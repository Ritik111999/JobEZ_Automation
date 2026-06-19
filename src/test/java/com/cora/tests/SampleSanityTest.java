package com.cora.tests;

import com.cora.config.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SampleSanityTest {

    @Test(description = "Validates project configuration loads successfully")
    public void verifyConfigurationLoads() {
        String platform = ConfigReader.get("platform", "WEB");
        int explicitWait = ConfigReader.getInt("explicit.wait.seconds", 15);

        Assert.assertFalse(platform.isBlank(), "Platform should be configured");
        Assert.assertTrue(explicitWait > 0, "Explicit wait should be greater than zero");
    }
}
