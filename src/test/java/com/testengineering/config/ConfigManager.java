package com.testengineering.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Central configuration loader for API regression tests.
 * Reads defaults from config.properties and allows JVM system property overrides (-Dkey=value).
 */
public final class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Configuration file not found on classpath: " + CONFIG_FILE);
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load " + CONFIG_FILE + ": " + e.getMessage());
        }
    }

    private ConfigManager() {
    }

    public static String getBaseUrl() {
        return get("base.url");
    }

    public static long getMaxResponseTimeMs() {
        return Long.parseLong(get("max.response.time.ms"));
    }

    public static String getAuthUsername() {
        return get("auth.username");
    }

    public static String getAuthPassword() {
        return get("auth.password");
    }

    public static boolean isFullLoggingEnabled() {
        return Boolean.parseBoolean(System.getProperty("log.all", "false"));
    }

    private static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }
        String fileValue = PROPERTIES.getProperty(key);
        if (fileValue == null || fileValue.isBlank()) {
            throw new IllegalStateException("Missing required configuration key: " + key);
        }
        return fileValue.trim();
    }
}
