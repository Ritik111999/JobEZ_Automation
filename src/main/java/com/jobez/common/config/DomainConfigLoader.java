package com.jobez.common.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class DomainConfigLoader {

    private DomainConfigLoader() {
    }

    public static Properties load(String systemPropertyKey, String defaultPath, String localOverrideFileName) {
        Properties properties = new Properties();
        Path path = Path.of(System.getProperty(systemPropertyKey, defaultPath));

        try (InputStream inputStream = openConfigStream(path)) {
            if (inputStream == null) {
                throw new IllegalStateException("Unable to locate config file: " + path);
            }
            properties.load(inputStream);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load config file: " + path, exception);
        }

        Path localOverride = path.getParent() != null
                ? path.getParent().resolve(localOverrideFileName)
                : Path.of(localOverrideFileName);

        if (Files.exists(localOverride)) {
            try (InputStream localStream = Files.newInputStream(localOverride)) {
                properties.load(localStream);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to load local config override: " + localOverride, exception);
            }
        }

        return properties;
    }

    private static InputStream openConfigStream(Path path) throws IOException {
        if (Files.exists(path)) {
            return Files.newInputStream(path);
        }
        String classpathResource = path.getFileName() != null ? path.getFileName().toString() : path.toString();
        return DomainConfigLoader.class.getClassLoader().getResourceAsStream(classpathResource);
    }
}
