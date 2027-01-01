package group02.m03;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class TestConfig {

    private static final Properties FILE = new Properties();

    static {
        try (InputStream input = TestConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                FILE.load(input);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read config.properties", ex);
        }
    }

    private TestConfig() {
    }

    public static String baseUrl() {
        return requiredSetting("app.baseUrl", "QA_BASE_URL", "base.url");
    }

    public static String adminUsername() {
        return setting("qa.admin.username", "QA_ADMIN_USERNAME", file("admin.username", "admin"));
    }

    public static String adminPassword() {
        return requiredSetting("qa.admin.password", "QA_ADMIN_PASSWORD", "admin.password");
    }

    public static String setting(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(environment);
        }
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String requiredSetting(String property, String environment, String fileKey) {
        String value = setting(property, environment, file(fileKey, ""));
        if (value.isBlank()) {
            throw new IllegalStateException("Set " + environment + " or -D" + property);
        }
        return value;
    }

    private static String file(String key, String fallback) {
        String value = FILE.getProperty(key);
        return value == null || value.isBlank() ? fallback : value;
    }
}
