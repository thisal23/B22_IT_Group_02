package group02.m05;

public final class TestConfig {
    private TestConfig() {
    }

    public static String baseUrl() {
        return setting("app.baseUrl", "QA_BASE_URL", "http://localhost:8080");
    }

    public static String adminUsername() {
        return setting("qa.admin.username", "QA_ADMIN_USERNAME", "admin");
    }

    public static String adminPassword() {
        return setting("qa.admin.password", "QA_ADMIN_PASSWORD", "Admin@123");
    }

    public static String clientUsername() {
        return setting("qa.client.username", "QA_CLIENT_USERNAME", "user");
    }

    public static String clientPassword() {
        return setting("qa.client.password", "QA_CLIENT_PASSWORD", "User@123");
    }

    public static String targetUsername() {
        return setting("qa.test.username", "QA_TEST_USERNAME", "user");
    }

    public static String setting(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(environment);
        }
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String requiredSetting(String property, String environment) {
        String value = setting(property, environment, "");
        if (value.isBlank()) {
            throw new IllegalStateException("Set " + environment + " or -D" + property);
        }
        return value;
    }
}
