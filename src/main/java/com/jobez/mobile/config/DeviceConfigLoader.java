package com.jobez.mobile.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads {@code config/devices.json} and merges optional {@code config/devices.local.json} by UDID.
 */
public final class DeviceConfigLoader {

    private static final String CONFIG_PROPERTY = "devices.config.file";
    private static final String DEFAULT_PATH = "config/devices.json";
    private static final String LOCAL_OVERRIDE = "devices.local.json";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final List<DeviceDefinition> DEVICES = loadDevices();

    private DeviceConfigLoader() {
    }

    public static List<DeviceDefinition> getDevices() {
        return DEVICES;
    }

    public static List<DeviceDefinition> getEnabledDevices() {
        return DEVICES.stream().filter(DeviceDefinition::enabled).toList();
    }

    private static List<DeviceDefinition> loadDevices() {
        Path path = Path.of(System.getProperty(CONFIG_PROPERTY, DEFAULT_PATH));
        DevicePoolConfig base = readJson(path);
        Path localOverride = path.getParent() != null
                ? path.getParent().resolve(LOCAL_OVERRIDE)
                : Path.of(LOCAL_OVERRIDE);

        if (!Files.exists(localOverride)) {
            return List.copyOf(base.devices());
        }

        DevicePoolConfig local = readJson(localOverride);
        return mergeByUdid(base.devices(), local.devices());
    }

    private static List<DeviceDefinition> mergeByUdid(
            List<DeviceDefinition> baseDevices,
            List<DeviceDefinition> overrideDevices
    ) {
        Map<String, DeviceDefinition> merged = new LinkedHashMap<>();
        for (DeviceDefinition device : baseDevices) {
            merged.put(device.udid(), device);
        }
        for (DeviceDefinition device : overrideDevices) {
            merged.put(device.udid(), device);
        }
        return List.copyOf(new ArrayList<>(merged.values()));
    }

    private static DevicePoolConfig readJson(Path path) {
        try (InputStream inputStream = openConfigStream(path)) {
            if (inputStream == null) {
                throw new IllegalStateException("Unable to locate devices config file: " + path);
            }
            DevicePoolConfig config = OBJECT_MAPPER.readValue(inputStream, DevicePoolConfig.class);
            return config == null ? DevicePoolConfig.empty() : config;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load devices config file: " + path, exception);
        }
    }

    private static InputStream openConfigStream(Path path) throws IOException {
        if (Files.exists(path)) {
            return Files.newInputStream(path);
        }
        String classpathResource = path.getFileName() != null ? path.getFileName().toString() : path.toString();
        return DeviceConfigLoader.class.getClassLoader().getResourceAsStream(classpathResource);
    }
}
