package com.jobez.common.enums;

public enum PlatformType {
    WEB,
    ANDROID,
    IOS;

    public static PlatformType from(String value) {
        return PlatformType.valueOf(value.trim().toUpperCase());
    }
}
