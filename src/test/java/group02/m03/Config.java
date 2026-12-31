package group02.m03;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties is missing");
            }
            PROPERTIES.load(input);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read config.properties", ex);
        }
    }

    private Config() {
    }

    public static String baseUrl() {
        return PROPERTIES.getProperty("base.url");
    }

    public static String adminUsername() {
        return PROPERTIES.getProperty("admin.username");
    }

    public static String adminPassword() {
        return PROPERTIES.getProperty("admin.password");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(PROPERTIES.getProperty("headless", "true"));
    }
}
