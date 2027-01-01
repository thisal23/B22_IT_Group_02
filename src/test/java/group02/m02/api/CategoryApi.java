package group02.m02.api;

import group02.m02.M02Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** Every HTTP request lives here. No assertions about test results. */
public class CategoryApi {

    private RequestSpecification request(String token) {
        RequestSpecification r = given().baseUri(M02Config.get("base.url")).contentType(ContentType.JSON);
        return token == null ? r : r.header("Authorization", "Bearer " + token);
    }

    private String login(String pathKey, String user, String password) {
        Response res = request(null).body(Map.of("username", user, "password", password))
                .post(M02Config.get(pathKey));
        if (res.statusCode() != 200) {
            throw new IllegalStateException("Login failed (" + res.statusCode() + ") at "
                    + M02Config.get(pathKey) + " : " + res.asString());
        }
        String token = res.path("data.token");
        if (token == null) token = res.path("data.accessToken");
        if (token == null) throw new IllegalStateException("No token in login response: " + res.asString());
        return token;
    }

    public String adminToken() {
        return login("api.admin.login", M02Config.get("admin.username"), M02Config.get("admin.password"));
    }

    public String clientToken() {
        return login("api.client.login", M02Config.get("client.username"), M02Config.get("client.password"));
    }

    public Response list(String token, Map<String, ?> query) {
        return request(token).queryParams(query).get(M02Config.get("api.categories"));
    }

    public Response create(String token, String name, Integer parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return request(token).body(body).post(M02Config.get("api.categories"));
    }

    public Response update(String token, int id, String name, Integer parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return request(token).body(body).put(M02Config.get("api.categories") + "/" + id);
    }

    public Response delete(String token, int id) {
        return request(token).delete(M02Config.get("api.categories") + "/" + id);
    }

    public Response createPlant(String token, String name, int categoryId) {
        return request(token).body(Map.of("name", name, "categoryId", categoryId, "price", 10.50, "quantity", 5))
                .post(M02Config.get("api.plants"));
    }

    public Response deletePlant(String token, int id) {
        return request(token).delete(M02Config.get("api.plants") + "/" + id);
    }

    /** The list may be "data" itself or a list inside "data". */
    public static List<Map<String, Object>> rows(Response res) {
        Object data = res.path("data");
        if (data instanceof List<?>) return cast(data);
        if (data instanceof Map<?, ?> map) {
            for (Object value : map.values()) {
                if (value instanceof List<?>) return cast(value);
            }
        }
        throw new IllegalStateException("No list found in: " + res.asString());
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> cast(Object o) {
        return (List<Map<String, Object>>) o;
    }

    public List<Map<String, Object>> all(String token) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (int page = 1; ; page++) {
            List<Map<String, Object>> part = rows(list(token,
                    Map.of("page", page, "size", 100, "sortBy", "id", "sortDir", "asc")));
            result.addAll(part);
            if (part.size() < 100) return result;
        }
    }
}
