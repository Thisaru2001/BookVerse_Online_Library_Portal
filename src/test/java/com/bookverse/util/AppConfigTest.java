package com.bookverse.util;

import com.bookverse.exception.ConfigurationException;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {

    private static AppConfig configOf(String key, String value) {
        Properties properties = new Properties();
        properties.setProperty(key, value);
        return new AppConfig(properties);
    }

    @Test
    void loadsPackagedFileWithVersionFilledInByMaven() {
        AppConfig config = AppConfig.load();

        assertEquals("BookVerse Online Library Portal", config.get("app.name"));
        assertFalse(config.get("app.version").contains("@"));
    }

    @Test
    void resolvesSystemPropertyPlaceholders() {
        assertEquals(System.getProperty("user.home") + "/db",
                configOf("path", "${user.home}/db").get("path"));
    }

    @Test
    void systemPropertyOverridesFile() {
        System.setProperty("bookverse.test.key", "override");
        try {
            assertEquals("override", configOf("test.key", "file").get("test.key"));
        } finally {
            System.clearProperty("bookverse.test.key");
        }
    }

    @Test
    void rejectsMissingAndInvalidValues() {
        AppConfig config = configOf("size", "ten");

        assertThrows(ConfigurationException.class, () -> config.get("absent"));
        assertThrows(ConfigurationException.class, () -> config.getInt("size"));
        assertThrows(ConfigurationException.class, () -> config.getBoolean("size"));
        assertThrows(ConfigurationException.class,
                () -> configOf("path", "${no.such.property}").get("path"));
    }
}
