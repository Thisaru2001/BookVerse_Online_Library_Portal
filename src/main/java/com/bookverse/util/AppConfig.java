package com.bookverse.util;

import com.bookverse.exception.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Read-only access to {@code application.properties}.
 *
 * <p>A JVM system property named {@code bookverse.<key>} overrides the file, and
 * <code>${name}</code> inside a value is replaced by the system property {@code name}.
 */
public final class AppConfig {

    private static final String RESOURCE = "application.properties";
    private static final String OVERRIDE_PREFIX = "bookverse.";
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)}");

    private final Properties properties;

    AppConfig(Properties properties) {
        this.properties = properties;
    }

    /** Loads the configuration file from the classpath. */
    public static AppConfig load() {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new ConfigurationException(RESOURCE + " was not found on the classpath");
            }
            Properties loaded = new Properties();
            loaded.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return new AppConfig(loaded);
        } catch (IOException e) {
            throw new ConfigurationException("Could not read " + RESOURCE, e);
        }
    }

    /** Returns the value of a mandatory key. */
    public String get(String key) {
        String value = System.getProperty(OVERRIDE_PREFIX + key, properties.getProperty(key));
        if (value == null) {
            throw new ConfigurationException("Missing configuration key: " + key);
        }
        return resolvePlaceholders(key, value.trim());
    }

    /** Returns the value of a mandatory integer key. */
    public int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Key " + key + " is not an integer: " + value, e);
        }
    }

    /** Returns the value of a mandatory key that must be true or false. */
    public boolean getBoolean(String key) {
        String value = get(key);
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new ConfigurationException(
                    "Key " + key + " is not true or false: " + value);
        };
    }

    /** Returns the value of a mandatory decimal key, exactly as written. */
    public BigDecimal getDecimal(String key) {
        String value = get(key);
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Key " + key + " is not a number: " + value, e);
        }
    }

    private static String resolvePlaceholders(String key, String value) {
        return PLACEHOLDER.matcher(value).replaceAll(match -> {
            String replacement = System.getProperty(match.group(1));
            if (replacement == null) {
                throw new ConfigurationException(
                        "Unknown placeholder " + match.group() + " in key " + key);
            }
            // Windows paths contain backslashes, which are special in replacements
            return Matcher.quoteReplacement(replacement);
        });
    }
}
