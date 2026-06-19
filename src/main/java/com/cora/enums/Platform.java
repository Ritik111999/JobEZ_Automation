package com.cora.enums;

public enum Platform {
    WEB,
    ANDROID,
    IOS;

    public static Platform from(String value) {
        return Platform.valueOf(value.trim().toUpperCase());
    }
}
