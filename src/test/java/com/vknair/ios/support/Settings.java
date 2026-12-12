package com.vknair.ios.support;

/** Reads run settings from JVM system properties, then environment variables (UPPER_SNAKE_CASE). */
public final class Settings {

    public static final String BUNDLE_ID = "dev.vknair.PocketStore";

    private Settings() {
    }

    public static String get(String key, String fallback) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase());
        }
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public static String require(String key) {
        String value = get(key, null);
        if (value == null) {
            throw new IllegalStateException("Missing setting '" + key + "'. Pass -P" + key + "=... to Gradle.");
        }
        return value;
    }
}
