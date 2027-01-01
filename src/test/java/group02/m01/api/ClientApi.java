package group02.m01.api;

import group02.m01.support.Config;
import group02.m01.support.TestData;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class ClientApi {

    // Paths relative to /api.  From your test case sheet:
    static final String REGISTER   = "/client/public/auth/register";
    static final String ME         = "/client/me";
    static final String PURCHASES  = "/client/purchases";
    static final String CATEGORIES = "/admin/categories";
    static final String PLANTS     = "/admin/plants";
    static final String HEALTH     = "/health";
    // Not in the sheet, CONFIRM in Swagger:
    static final String LOGIN       = "/client/public/auth/login";
    static final String ADMIN_LOGIN = "/admin/auth/login";

    // ------------------------------------------------------------ Registration and login

    /** A valid request body with values that are unique on every run. */
    public static Map<String, Object> validBody() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("fullName", "Api Tester");
        m.put("email", TestData.uniqueEmail());
        m.put("username", "api_" + TestData.digits(8));
        m.put("password", "Abcd1234");
        m.put("confirmPassword", "Abcd1234");
        return m;
    }

    public static Response register(Map<String, Object> body) {
        return given().contentType(ContentType.JSON).body(body).post(Config.API_URL + REGISTER);
    }

    /** Sends the body exactly as given, with the given Content-Type. */
    public static Response registerRaw(String contentType, String rawBody) {
        return given().contentType(contentType).body(rawBody).post(Config.API_URL + REGISTER);
    }

    /** Any HTTP method on the register endpoint; body may be null (no body). */
    public static Response registerWithMethod(String method, Map<String, Object> body) {
        RequestSpecification spec = given();
        if (body != null) spec = spec.contentType(ContentType.JSON).body(body);
        return spec.request(method, Config.API_URL + REGISTER);
    }

    public static Response login(String username, String password) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", username);
        body.put("password", password);
        return given().contentType(ContentType.JSON).body(body).post(Config.API_URL + LOGIN);
    }

    public static Response me(String token) {
        return given().auth().oauth2(token).get(Config.API_URL + ME);
    }

    public static Response health() {
        return given().get(Config.API_URL + HEALTH);
    }

    public static Response purchases(String token, String query) {
        String url = Config.API_URL + PURCHASES + (query == null || query.isEmpty() ? "" : "?" + query);
        return given().auth().oauth2(token).get(url);
    }

    // ------------------------------------------------------------ Setup helpers (fail with status and body)

    private static void expect(Response r, int status, String what) {
        if (r.statusCode() != status) {
            throw new AssertionError("Setup failed (" + what + "): expected HTTP " + status
                    + " but got " + r.statusCode() + "\n" + r.asString());
        }
    }

    public static String adminToken() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", "admin");
        body.put("password", "Admin@123");
        Response r = given().contentType(ContentType.JSON).body(body).post(Config.API_URL + ADMIN_LOGIN);
        expect(r, 200, "admin login at " + ADMIN_LOGIN);
        return r.jsonPath().getString("data.token");
    }

    public static int createCategory(String adminToken, String name, Integer parentId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        Response r = given().auth().oauth2(adminToken).contentType(ContentType.JSON).body(body)
                .post(Config.API_URL + CATEGORIES);
        expect(r, 201, "create category " + name);
        return r.jsonPath().getInt("data.id");
    }

    public static int createPlant(String adminToken, String name, double price, int quantity, int categoryId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("price", price);
        body.put("quantity", quantity);
        body.put("categoryId", categoryId);
        Response r = given().auth().oauth2(adminToken).contentType(ContentType.JSON).body(body)
                .post(Config.API_URL + PLANTS);
        expect(r, 201, "create plant " + name);
        return r.jsonPath().getInt("data.id");
    }

    /** Registers a new Client and returns a login token for it. */
    public static String registerAndLogin() {
        Map<String, Object> body = validBody();
        expect(register(body), 201, "register client");
        Response login = login((String) body.get("username"), (String) body.get("password"));
        expect(login, 200, "client login at " + LOGIN);
        return login.jsonPath().getString("data.token");
    }

    public static void buy(String clientToken, int plantId, int quantity) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("plantId", plantId);
        body.put("quantity", quantity);
        Response r = given().auth().oauth2(clientToken).contentType(ContentType.JSON).body(body)
                .post(Config.API_URL + PURCHASES);
        expect(r, 201, "buy plant " + plantId);
    }
}