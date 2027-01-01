package group02.m04.api;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

public class Config {

    private static final Properties SETTINGS = load();

    public static String get(String key) {
        String value = System.getProperty(key, SETTINGS.getProperty(key));
        if (value == null) {
            throw new IllegalStateException(key + " is missing in config.properties");
        }
        return value;
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static String browser() {
        return System.getProperty("browser", "chrome");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static Duration timeout() {
        return Duration.ofSeconds(10);
    }

    private static Properties load() {
        Properties settings = new Properties();
        try (InputStream file = Config.class.getResourceAsStream("/config.properties")) {
            settings.load(file);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
        return settings;
    }
}
