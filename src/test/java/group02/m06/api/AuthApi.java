package group02.m06.api;

import io.restassured.response.Response;

import java.util.Map;

/** Login and registration. Logging in is setup only in M06 (login is another member's scope). */
public class AuthApi {

    public String adminToken(String username, String password) {
        return ApiSpec.guest()
                .body(Map.of("username", username, "password", password))
                .post("/api/admin/auth/login")
                .then().statusCode(200)
                .extract().path("data.token");
    }

    public String clientToken(String username, String password) {
        return ApiSpec.guest()
                .body(Map.of("username", username, "password", password))
                .post("/api/client/public/auth/login")
                .then().statusCode(200)
                .extract().path("data.token");
    }

    /**
     * Registers a Client the same way the Client App register page does.
     * The X-Requested-With header matters: an API call without it saves a changed password,
     * so the new user cannot log in ("User not found"). That is a registration bug in
     * Member 01's area, found while building M06-API-15. This is setup only for M06.
     */
    public Response register(String fullName, String email, String username, String password) {
        return ApiSpec.guest()
                .header("X-Requested-With", "XMLHttpRequest")
                .body(Map.of("fullName", fullName, "email", email, "username", username,
                        "password", password, "confirmPassword", password))
                .post("/api/client/public/auth/register");
    }
}
