package com.swaglabs.utils;

import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader - loads config.properties once (static block) and exposes
 * values via get(key). Centralizes environment configuration.
 */
public final class ConfigReader {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            PROPS.load(is);
        } catch (Exception e) {
            throw new RuntimeException("Unable to load config.properties", e);
        }
    }

    private ConfigReader() { }

    /** Returns a property value; system property (-Dkey=value) overrides file value. */
    public static String get(String key) {
        return System.getProperty(key, PROPS.getProperty(key));
    }
}
