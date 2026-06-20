package com.jobez.web.config;

import com.jobez.common.config.DomainConfigLoader;

import java.util.Properties;

public final class WebConfigReader {

    private static final String CONFIG_PROPERTY = "web.config.file";
    private static final String DEFAULT_PATH = "config/web-config.properties";
    private static final String LOCAL_OVERRIDE = "web-config.local.properties";

    private static final Properties PROPERTIES = DomainConfigLoader.load(
            CONFIG_PROPERTY,
            DEFAULT_PATH,
            LOCAL_OVERRIDE
    );

    private WebConfigReader() {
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
            throw new IllegalArgumentException("Missing or empty web config key: " + key);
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
}
