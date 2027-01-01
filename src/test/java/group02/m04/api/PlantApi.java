package group02.m04.api;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class PlantApi {

    private static final String PLANTS = "/api/admin/plants";
    private static final String CATEGORIES = "/api/admin/categories";

    public static long createCategory(String token, String name, Long parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return given()
                .spec(ApiSpec.withToken(token))
                .body(body)
            .when()
                .post(CATEGORIES)
            .then()
                .statusCode(201)
                .extract().jsonPath().getLong("data.id");
    }

    public static void deleteCategory(String token, long id) {
        given()
                .spec(ApiSpec.withToken(token))
            .when()
                .delete(CATEGORIES + "/{id}", id);
    }

    public static long createPlant(String token, String name, long categoryId, BigDecimal price, int quantity) {
        return given()
                .spec(ApiSpec.withToken(token))
                .body(Map.of("name", name, "categoryId", categoryId, "price", price, "quantity", quantity))
            .when()
                .post(PLANTS)
            .then()
                .statusCode(201)
                .extract().jsonPath().getLong("data.id");
    }

    public static void updatePlant(String token, long id, String name, long categoryId, BigDecimal price, int quantity) {
        given()
                .spec(ApiSpec.withToken(token))
                .body(Map.of("name", name, "categoryId", categoryId, "price", price, "quantity", quantity))
            .when()
                .put(PLANTS + "/{id}", id)
            .then()
                .statusCode(200);
    }

    public static void deletePlant(String token, long id) {
        given()
                .spec(ApiSpec.withToken(token))
            .when()
                .delete(PLANTS + "/{id}", id);
    }

    public static int getStock(String token, long id) {
        return given()
                .spec(ApiSpec.withToken(token))
            .when()
                .get(PLANTS + "/{id}", id)
            .then()
                .statusCode(200)
                .extract().path("data.quantity");
    }

    public static Response getPlantsInStock(String token) {
        return given()
                .spec(ApiSpec.withToken(token))
            .when()
                .get(PLANTS + "/in-stock");
    }
}
