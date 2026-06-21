package com.jobez.mobile.config;

import com.jobez.common.enums.PlatformType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Thread-safe device allocator for parallel mobile runs.
 * Leases are kept in memory only; {@code devices.json} is never mutated at runtime.
 */
public final class DeviceRouter {

    private static final Logger LOG = LoggerFactory.getLogger(DeviceRouter.class);
    private static final Object ALLOCATION_LOCK = new Object();
    private static final ConcurrentHashMap<String, DeviceLease> ACTIVE_LEASES = new ConcurrentHashMap<>();
    private static final ThreadLocal<DeviceDefinition> CURRENT_DEVICE = new ThreadLocal<>();

    private DeviceRouter() {
    }

    /**
     * Reserves a device for the current thread before {@link com.jobez.mobile.driver.MobileDriverFactory}
     * creates a session. Must be paired with {@link #releaseCurrent()} in {@code @AfterMethod}.
     */
    public static DeviceDefinition acquire(PlatformType platform) {
        if (!MobileConfigReader.isDeviceRoutingEnabled()) {
            DeviceDefinition fallback = fallbackFromConfig(platform);
            CURRENT_DEVICE.set(fallback);
            LOG.info("Device routing disabled; using config UDID {}", fallback.udid());
            return fallback;
        }

        String forcedUdid = resolveForcedUdid(platform);
        if (forcedUdid != null) {
            return acquireForced(platform, forcedUdid);
        }

        return acquireFromPool(platform);
    }

    public static void releaseCurrent() {
        DeviceDefinition device = CURRENT_DEVICE.get();
        if (device == null) {
            return;
        }

        try {
            release(device.udid());
        } finally {
            CURRENT_DEVICE.remove();
        }
    }

    public static Optional<String> getCurrentUdid() {
        DeviceDefinition device = CURRENT_DEVICE.get();
        if (device == null || device.udid().isBlank()) {
            return Optional.empty();
        }
        return Optional.of(device.udid());
    }

    public static Optional<DeviceDefinition> getCurrentDevice() {
        return Optional.ofNullable(CURRENT_DEVICE.get());
    }

    public static Map<String, DeviceLease> getActiveLeasesSnapshot() {
        return Map.copyOf(ACTIVE_LEASES);
    }

    private static DeviceDefinition acquireForced(PlatformType platform, String udid) {
        synchronized (ALLOCATION_LOCK) {
            waitUntilAvailable(
                    platform,
                    () -> findDeviceByUdid(udid, platform).or(() -> Optional.of(new DeviceDefinition(
                            "forced-" + udid,
                            platform,
                            udid,
                            "",
                            true
                    )))
            );
        }

        DeviceDefinition device = CURRENT_DEVICE.get();
        LOG.info(
                "Acquired forced device {} ({}) on thread {}",
                device.udid(),
                device.platform(),
                Thread.currentThread().getName()
        );
        return device;
    }

    private static DeviceDefinition acquireFromPool(PlatformType platform) {
        synchronized (ALLOCATION_LOCK) {
            waitUntilAvailable(platform, () -> findAvailableDevice(platform));
        }

        DeviceDefinition device = CURRENT_DEVICE.get();
        LOG.info(
                "Acquired device {} ({}) on thread {}",
                device.udid(),
                device.name(),
                Thread.currentThread().getName()
        );
        return device;
    }

    private static void waitUntilAvailable(PlatformType platform, DeviceSupplier supplier) {
        long deadlineMs = System.currentTimeMillis()
                + TimeUnit.SECONDS.toMillis(MobileConfigReader.getDeviceAllocationWaitSeconds());

        while (true) {
            purgeStaleLeases();

            Optional<DeviceDefinition> candidate = supplier.get();
            if (candidate.isPresent() && tryRegisterLease(candidate.get())) {
                return;
            }

            if (System.currentTimeMillis() >= deadlineMs) {
                throw new IllegalStateException(buildAllocationFailureMessage(platform));
            }

            long remainingMs = deadlineMs - System.currentTimeMillis();
            try {
                ALLOCATION_LOCK.wait(Math.min(remainingMs, 500L));
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for a free device", exception);
            }
        }
    }

    private static boolean tryRegisterLease(DeviceDefinition device) {
        if (ACTIVE_LEASES.containsKey(device.udid())) {
            return false;
        }

        if (MobileConfigReader.isDeviceAdbVerifyEnabled()
                && device.platform() == PlatformType.ANDROID
                && !connectedAndroidUdids().contains(device.udid())) {
            return false;
        }

        DeviceLease lease = new DeviceLease(
                device.udid(),
                device.platform(),
                Thread.currentThread().threadId(),
                Thread.currentThread().getName(),
                System.currentTimeMillis()
        );
        ACTIVE_LEASES.put(device.udid(), lease);
        CURRENT_DEVICE.set(device);
        return true;
    }

    private static void release(String udid) {
        if (udid == null || udid.isBlank()) {
            return;
        }

        synchronized (ALLOCATION_LOCK) {
            DeviceLease removed = ACTIVE_LEASES.remove(udid);
            if (removed != null) {
                LOG.info(
                        "Released device {} from thread {}",
                        udid,
                        removed.threadName()
                );
            }
            ALLOCATION_LOCK.notifyAll();
        }
    }

    private static Optional<DeviceDefinition> findAvailableDevice(PlatformType platform) {
        Set<String> connectedUdids = connectedAndroidUdids();

        return DeviceConfigLoader.getEnabledDevices().stream()
                .filter(device -> device.platform() == platform)
                .filter(device -> !ACTIVE_LEASES.containsKey(device.udid()))
                .filter(device -> !MobileConfigReader.isDeviceAdbVerifyEnabled()
                        || device.platform() != PlatformType.ANDROID
                        || connectedUdids.contains(device.udid()))
                .findFirst();
    }

    private static Optional<DeviceDefinition> findDeviceByUdid(String udid, PlatformType platform) {
        return DeviceConfigLoader.getEnabledDevices().stream()
                .filter(device -> device.platform() == platform)
                .filter(device -> device.udid().equals(udid))
                .findFirst();
    }

    private static DeviceDefinition fallbackFromConfig(PlatformType platform) {
        String udid = switch (platform) {
            case ANDROID -> MobileConfigReader.get("android.udid", "");
            case IOS -> MobileConfigReader.get("ios.udid", "");
            case WEB -> throw new IllegalStateException("WEB is not a mobile platform");
        };

        if (udid.isBlank()) {
            throw new IllegalStateException(
                    "device.routing.enabled=false but no UDID configured for platform " + platform
            );
        }

        return new DeviceDefinition("config-" + udid, platform, udid, "", true);
    }

    private static String resolveForcedUdid(PlatformType platform) {
        String systemPropertyKey = switch (platform) {
            case ANDROID -> "android.udid";
            case IOS -> "ios.udid";
            case WEB -> null;
        };

        if (systemPropertyKey != null) {
            String systemOverride = System.getProperty(systemPropertyKey);
            if (systemOverride != null && !systemOverride.isBlank()) {
                return systemOverride.trim();
            }
        }

        if (MobileConfigReader.isDeviceRoutingPreferConfigUdid()) {
            return switch (platform) {
                case ANDROID -> MobileConfigReader.get("android.udid", "");
                case IOS -> MobileConfigReader.get("ios.udid", "");
                case WEB -> "";
            };
        }

        return null;
    }

    private static void purgeStaleLeases() {
        long staleAfterMs = TimeUnit.MINUTES.toMillis(MobileConfigReader.getDeviceLeaseStaleMinutes());
        long now = System.currentTimeMillis();

        ACTIVE_LEASES.entrySet().removeIf(entry -> now - entry.getValue().acquiredAtMs() >= staleAfterMs);
    }

    private static Set<String> connectedAndroidUdids() {
        if (!MobileConfigReader.isDeviceAdbVerifyEnabled()) {
            return Set.of();
        }

        Process process;
        try {
            process = new ProcessBuilder("adb", "devices")
                    .redirectErrorStream(true)
                    .start();
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Failed to run adb devices. Disable device.adb.verify or ensure adb is on PATH.",
                    exception
            );
        }

        Set<String> connected = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("List of devices")) {
                    continue;
                }
                if (line.endsWith("\tdevice")) {
                    connected.add(line.substring(0, line.indexOf('\t')).trim());
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read adb devices output", exception);
        }

        try {
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IllegalStateException("adb devices exited with code " + exitCode);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for adb devices", exception);
        }

        return connected;
    }

    private static String buildAllocationFailureMessage(PlatformType platform) {
        List<DeviceDefinition> candidates = DeviceConfigLoader.getEnabledDevices().stream()
                .filter(device -> device.platform() == platform)
                .toList();

        String activeLeases = ACTIVE_LEASES.isEmpty()
                ? "none"
                : ACTIVE_LEASES.values().stream()
                .map(lease -> lease.udid() + "@" + lease.threadName())
                .collect(Collectors.joining(", "));

        return "No free "
                + platform
                + " device available within "
                + MobileConfigReader.getDeviceAllocationWaitSeconds()
                + "s. Enabled devices: "
                + candidates.size()
                + ", active leases: "
                + activeLeases;
    }

    @FunctionalInterface
    private interface DeviceSupplier {
        Optional<DeviceDefinition> get();
    }
}
