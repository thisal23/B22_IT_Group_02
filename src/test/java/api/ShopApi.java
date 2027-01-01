package api;

import group02.m01.support.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class ShopApi {

    // ===== CONFIRM THESE IN SWAGGER (paths are relative to /api) =====
    static final String ADMIN_LOGIN    = "/admin/login";
    static final String CATEGORIES     = "/admin/categories";        // body: name, parentId
    static final String PLANTS         = "/admin/plants";            // body: name, price, quantity, categoryId
    static final String CLIENT_REGISTER = "/client/register"; // body: fullName, email, username, password, confirmPassword
    static final String CLIENT_LOGIN   = "/client/login";     // body: username, password
    static final String BUY            = "/client/purchases";        // body: plantId, quantity
    // Token is read from "data.token" and ids from "data.id" in the response.

    private static Response post(String path, String token, Map<String, Object> body, String what) {
        RequestSpecification spec = given().contentType(ContentType.JSON).body(body);
        if (token != null) spec = spec.auth().oauth2(token);
        Response r = spec.post(Config.BASE_URL + path);
        if (r.statusCode() >= 300) {
            throw new AssertionError("Setup failed (" + what + "): HTTP " + r.statusCode()
                    + " from POST " + Config.BASE_URL + path + "\n" + r.asString());
        }
        return r;
    }

    private static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    public static String adminToken() {
        return post(ADMIN_LOGIN, null, map("username", "admin", "password", "Admin@123"), "admin login")
                .jsonPath().getString("data.token");
    }

    public static int createMainCategory(String adminToken, String name) {
        return post(CATEGORIES, adminToken, map("name", name), "create main category")
                .jsonPath().getInt("data.id");
    }

    public static int createSubCategory(String adminToken, String name, int parentId) {
        return post(CATEGORIES, adminToken, map("name", name, "parentId", parentId), "create sub-category")
                .jsonPath().getInt("data.id");
    }

    public static int createPlant(String adminToken, String name, double price, int quantity, int categoryId) {
        return post(PLANTS, adminToken,
                map("name", name, "price", price, "quantity", quantity, "categoryId", categoryId), "create plant")
                .jsonPath().getInt("data.id");
    }

    public static void registerClient(String fullName, String email, String username, String password) {
        post(CLIENT_REGISTER, null, map("fullName", fullName, "email", email, "username", username,
                "password", password, "confirmPassword", password), "register client");
    }

    public static String clientToken(String username, String password) {
        return post(CLIENT_LOGIN, null, map("username", username, "password", password), "client login")
                .jsonPath().getString("data.token");
    }

    public static void buy(String clientToken, int plantId, int quantity) {
        post(BUY, clientToken, map("plantId", plantId, "quantity", quantity), "buy plant");
    }
}