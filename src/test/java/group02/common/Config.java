package group02.common;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads config.properties once. A system property with the same key wins over the file,
 * so one person can change a value for one run without editing the shared file
 * (Week 11: "mvn test -Dbase.url=http://localhost:9090").
 */
public final class Config {

    private static final Properties FILE = new Properties();

    static {
        try (InputStream input = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties is missing from src/test/resources");
            }
            FILE.load(input);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read config.properties", ex);
        }
    }

    private Config() {
    }

    public static String get(String key) {
        String value = System.getProperty(key, FILE.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing setting '" + key + "' in config.properties");
        }
        return value.trim();
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static String adminUsername() {
        return get("admin.username");
    }

    public static String adminPassword() {
        return get("admin.password");
    }

    public static String clientUsername() {
        return get("client.username");
    }

    public static String clientPassword() {
        return get("client.password");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(System.getProperty("headless", FILE.getProperty("headless", "true")));
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(System.getProperty("timeout.seconds", FILE.getProperty("timeout.seconds", "10")));
    }
}
