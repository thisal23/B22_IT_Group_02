package group02.m05.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import group02.m05.TestConfig;

import java.util.Map;

import static io.restassured.RestAssured.given;

public final class ApiSupport {
    private ApiSupport() {
    }

    public static Response request(String method, String path, String token, Map<String, ?> query,
                                   Object body) {
        var request = given().accept(ContentType.JSON);
        if (token != null && !token.isBlank()) {
            request.header("Authorization", "Bearer " + token);
        }
        if (query != null && !query.isEmpty()) {
            request.queryParams(query);
        }
        if (body != null) {
            request.contentType(ContentType.JSON).body(body);
        }
        return request.request(method, TestConfig.baseUrl() + path);
    }

    public static Response login(String path, String username, String password) {
        return request("POST", path, null, null,
                Map.of("username", username, "password", password));
    }

    public static String adminToken() {
        Response response = login("/api/admin/auth/login",
                TestConfig.adminUsername(), TestConfig.adminPassword());
        if (response.statusCode() != 200 || !response.jsonPath().getBoolean("success")) {
            throw new IllegalStateException("Admin login failed with HTTP " + response.statusCode());
        }
        return response.jsonPath().getString("data.token");
    }

    public static String clientToken(String username, String password) {
        Response response = login("/api/client/public/auth/login", username, password);
        if (response.statusCode() != 200 || !response.jsonPath().getBoolean("success")) {
            throw new IllegalStateException("Client login failed with HTTP " + response.statusCode());
        }
        return response.jsonPath().getString("data.token");
    }
}
