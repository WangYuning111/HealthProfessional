package com.health.app.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {

    private static final Properties properties = new Properties();
    private static final String CONFIG_FILE = "app.properties";

    static {
        try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                properties.load(is);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load " + CONFIG_FILE + ". Using defaults.");
        }
    }

    private AppConfig() {}

    public static String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = properties.getProperty(key, String.valueOf(defaultValue));
        return Boolean.parseBoolean(value);
    }

    public static String getDataDir() {
        return get("app.data.dir", System.getProperty("user.dir") + "/data");
    }

    public static boolean isAutoBackupEnabled() {
        return getBoolean("app.backup.auto", false);
    }

    public static int getBackupRetentionDays() {
        return getInt("app.backup.retention.days", 30);
    }

    public static boolean isSampleDataEnabled() {
        return getBoolean("app.sample.data.enabled", true);
    }
}
