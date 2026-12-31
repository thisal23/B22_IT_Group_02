package group02.m06.api;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/** Admin endpoints M06 needs to prepare data and to check results (sales list, stock). */
public class AdminApi {

    private final String token;

    public AdminApi(String token) {
        this.token = token;
    }

    public Response createCategory(String name, Integer parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return ApiSpec.withToken(token).body(body).post("/api/admin/categories");
    }

    public Response createPlant(String name, int categoryId, String price, int quantity) {
        return ApiSpec.withToken(token)
                .body(Map.of("name", name, "categoryId", categoryId, "price", price, "quantity", quantity))
                .post("/api/admin/plants");
    }

    public Response plant(int id) {
        return ApiSpec.withToken(token).get("/api/admin/plants/{id}", id);
    }

    public Response sell(int plantId, int quantity) {
        return ApiSpec.withToken(token)
                .body(Map.of("plantId", plantId, "quantity", quantity))
                .post("/api/admin/sales");
    }

    public Response salesFor(String plantName) {
        return ApiSpec.withToken(token)
                .queryParam("search", plantName)
                .queryParam("size", 100)
                .get("/api/admin/sales");
    }
}
