package com.jobez.mobile.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.jobez.common.enums.PlatformType;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DeviceDefinition(
        String name,
        PlatformType platform,
        String udid,
        String osVersion,
        boolean enabled
) {
    public DeviceDefinition {
        if (udid == null || udid.isBlank()) {
            throw new IllegalArgumentException("Device udid must not be blank");
        }
        if (platform == null) {
            throw new IllegalArgumentException("Device platform must not be null");
        }
    }
}
