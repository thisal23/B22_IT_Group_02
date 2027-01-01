package group02.m04.api;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import java.util.Map;

public class AuthApi {

    private static final String ADMIN_LOGIN = "/api/admin/auth/login";
    private static final String CLIENT_LOGIN = "/api/client/public/auth/login";
    private static final String REGISTER = "/api/client/public/auth/register";

    public static String loginAsAdmin() {
        return tokenFrom(login(ADMIN_LOGIN, Config.get("admin.username"), Config.get("admin.password")));
    }

    public static String loginAsClient(String username, String password) {
        Response response = login(CLIENT_LOGIN, username, password);
        if (response.statusCode() == 401) {
            register(username, password);
            response = login(CLIENT_LOGIN, username, password);
        }
        return tokenFrom(response);
    }

    private static Response login(String path, String username, String password) {
        return given()
                .spec(ApiSpec.withoutToken())
                .body(Map.of("username", username, "password", password))
            .when()
                .post(path);
    }

    private static void register(String username, String password) {
        given()
                .spec(ApiSpec.withoutToken())
                .header("X-Requested-With", "XMLHttpRequest")
                .body(Map.of(
                        "fullName", "Sales Test Client",
                        "email", username + "@example.com",
                        "username", username,
                        "password", password,
                        "confirmPassword", password))
            .when()
                .post(REGISTER)
            .then()
                .statusCode(201);
    }

    private static String tokenFrom(Response response) {
        return response.then().statusCode(200).extract().path("data.token");
    }
}
