package com.jobez.mobile.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DevicePoolConfig(List<DeviceDefinition> devices) {

    public DevicePoolConfig {
        devices = devices == null ? List.of() : List.copyOf(devices);
    }

    public static DevicePoolConfig empty() {
        return new DevicePoolConfig(Collections.emptyList());
    }
}
