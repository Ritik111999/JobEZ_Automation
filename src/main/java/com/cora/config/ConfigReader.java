package com.cora.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        loadProperties();
    }

    private ConfigReader() {
    }

    private static void loadProperties() {
        String configPath = System.getProperty("config.file", "config/config.properties");
        Path path = Path.of(configPath);

        try (InputStream inputStream = Files.exists(path)
                ? Files.newInputStream(path)
                : ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {

            if (inputStream == null) {
                throw new IllegalStateException("Unable to locate config file: " + configPath);
            }
            PROPERTIES.load(inputStream);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load config file: " + configPath, exception);
        }

        Path localOverride = path.getParent() != null
                ? path.getParent().resolve("config.local.properties")
                : Path.of("config/config.local.properties");

        if (Files.exists(localOverride)) {
            try (InputStream localStream = Files.newInputStream(localOverride)) {
                PROPERTIES.load(localStream);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to load local config override", exception);
            }
        }
    }

    public static String get(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing or empty config key: " + key);
        }
        return value.trim();
    }

    public static String get(String key, String defaultValue) {
        String value = PROPERTIES.getProperty(key);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static int getInt(String key, int defaultValue) {
        String value = PROPERTIES.getProperty(key);
        return value == null || value.isBlank() ? defaultValue : Integer.parseInt(value.trim());
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = PROPERTIES.getProperty(key);
        return value == null || value.isBlank() ? defaultValue : Boolean.parseBoolean(value.trim());
    }
}
