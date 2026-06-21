package com.jobez.mobile.config;

import com.jobez.common.enums.PlatformType;

public record DeviceLease(
        String udid,
        PlatformType platform,
        long threadId,
        String threadName,
        long acquiredAtMs
) {
}
