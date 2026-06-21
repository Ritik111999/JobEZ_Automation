package com.jobez.mobile.config;

import com.jobez.common.config.DomainConfigLoader;
import com.jobez.common.enums.PlatformType;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Reads {@code mobile-config.properties} (and optional {@code mobile-config.local.properties} override).
 * Provides typed access to the target platform and Appium capability values.
 */
public final class MobileConfigReader {

    private static final String CONFIG_PROPERTY = "mobile.config.file";
    private static final String DEFAULT_PATH = "config/mobile-config.properties";
    private static final String LOCAL_OVERRIDE = "mobile-config.local.properties";

    private static final Properties PROPERTIES = DomainConfigLoader.load(
            CONFIG_PROPERTY,
            DEFAULT_PATH,
            LOCAL_OVERRIDE
    );

    private MobileConfigReader() {
    }

    public static String get(String key, String defaultValue) {
        String systemOverride = System.getProperty(key);
        if (systemOverride != null && !systemOverride.isBlank()) {
            return systemOverride.trim();
        }
        String value = PROPERTIES.getProperty(key);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    public static String get(String key) {
        String value = get(key, null);
        if (value == null) {
            throw new IllegalArgumentException("Missing or empty mobile config key: " + key);
        }
        return value;
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static int getInt(String key, int defaultValue) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value.trim());
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = PROPERTIES.getProperty(key);
        return value == null || value.isBlank() ? defaultValue : Boolean.parseBoolean(value.trim());
    }

    /** Returns {@link PlatformType#ANDROID} or {@link PlatformType#IOS} from {@code mobile.platform}. */
    public static PlatformType getTargetPlatform() {
        String platform = get("mobile.platform", "ANDROID");
        PlatformType resolved = PlatformType.from(platform);
        if (resolved == PlatformType.WEB) {
            throw new IllegalStateException(
                    "mobile.platform must be ANDROID or IOS. WEB belongs in web-config.properties."
            );
        }
        return resolved;
    }

    public static String getAppiumServerUrl() {
        return get("appium.server.url");
    }

    public static boolean isDeviceRoutingEnabled() {
        return getBoolean("device.routing.enabled", true);
    }

    public static boolean isDeviceRoutingPreferConfigUdid() {
        return getBoolean("device.routing.prefer.config.udid", false);
    }

    public static int getDeviceAllocationWaitSeconds() {
        return getInt("device.allocation.wait.seconds", 30);
    }

    public static int getDeviceLeaseStaleMinutes() {
        return getInt("device.lease.stale.minutes", 120);
    }

    public static boolean isDeviceAdbVerifyEnabled() {
        return getBoolean("device.adb.verify", true);
    }

    public static AndroidCapabilities getAndroidCapabilities() {
        return new AndroidCapabilities(
                get("android.platform.name"),
                get("android.automation.name"),
                get("android.device.name"),
                get("android.app.package"),
                get("android.app.activity"),
                get("android.udid", ""),
                get("android.app.path", ""),
                getBoolean("android.no.reset", true),
                getBoolean("android.full.reset", false),
                getBoolean("android.auto.grant.permissions", false),
                getBoolean("android.ignore.hidden.api.policy.error", true)
        );
    }

    public static IosCapabilities getIosCapabilities() {
        return new IosCapabilities(
                get("ios.platform.name"),
                get("ios.automation.name"),
                get("ios.device.name"),
                get("ios.bundle.id"),
                get("ios.udid", ""),
                get("ios.app.path", ""),
                getBoolean("ios.no.reset", true),
                getBoolean("ios.full.reset", false)
        );
    }

    /** Builds W3C Appium capability map for the configured target platform. */
    public static Map<String, Object> getCapabilitiesForTargetPlatform() {
        return switch (getTargetPlatform()) {
            case ANDROID -> getAndroidCapabilities().toCapabilityMap();
            case IOS -> getIosCapabilities().toCapabilityMap();
            case WEB -> throw new IllegalStateException("WEB is not a mobile platform");
        };
    }

    public record AndroidCapabilities(
            String platformName,
            String automationName,
            String deviceName,
            String appPackage,
            String appActivity,
            String udid,
            String appPath,
            boolean noReset,
            boolean fullReset,
            boolean autoGrantPermissions,
            boolean ignoreHiddenApiPolicyError
    ) {
        public AndroidCapabilities withUdid(String resolvedUdid) {
            return new AndroidCapabilities(
                    platformName,
                    automationName,
                    deviceName,
                    appPackage,
                    appActivity,
                    resolvedUdid,
                    appPath,
                    noReset,
                    fullReset,
                    autoGrantPermissions,
                    ignoreHiddenApiPolicyError
            );
        }

        public Map<String, Object> toCapabilityMap() {
            Map<String, Object> capabilities = new HashMap<>();
            capabilities.put("platformName", platformName);
            capabilities.put("appium:automationName", automationName);
            capabilities.put("appium:deviceName", deviceName);
            capabilities.put("appium:appPackage", appPackage);
            capabilities.put("appium:appActivity", appActivity);
            capabilities.put("appium:noReset", noReset);
            capabilities.put("appium:fullReset", fullReset);
            capabilities.put("appium:autoGrantPermissions", autoGrantPermissions);
            capabilities.put("appium:ignoreHiddenApiPolicyError", ignoreHiddenApiPolicyError);
            capabilities.put("appium:newCommandTimeout", 300);

            if (udid != null && !udid.isBlank()) {
                capabilities.put("appium:udid", udid);
            }
            if (appPath != null && !appPath.isBlank()) {
                capabilities.put("appium:app", appPath);
            }
            return capabilities;
        }
    }

    public record IosCapabilities(
            String platformName,
            String automationName,
            String deviceName,
            String bundleId,
            String udid,
            String appPath,
            boolean noReset,
            boolean fullReset
    ) {
        public IosCapabilities withUdid(String resolvedUdid) {
            return new IosCapabilities(
                    platformName,
                    automationName,
                    deviceName,
                    bundleId,
                    resolvedUdid,
                    appPath,
                    noReset,
                    fullReset
            );
        }

        public Map<String, Object> toCapabilityMap() {
            Map<String, Object> capabilities = new HashMap<>();
            capabilities.put("platformName", platformName);
            capabilities.put("appium:automationName", automationName);
            capabilities.put("appium:deviceName", deviceName);
            capabilities.put("appium:bundleId", bundleId);
            capabilities.put("appium:noReset", noReset);
            capabilities.put("appium:fullReset", fullReset);
            capabilities.put("appium:newCommandTimeout", 300);

            if (udid != null && !udid.isBlank()) {
                capabilities.put("appium:udid", udid);
            }
            if (appPath != null && !appPath.isBlank()) {
                capabilities.put("appium:app", appPath);
            }
            return capabilities;
        }
    }
}
