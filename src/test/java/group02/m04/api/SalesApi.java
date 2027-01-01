package group02.m04.api;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;

public class SalesApi {

    private static final String SALES = "/api/admin/sales";

    public static Response sell(RequestSpecification spec, Map<String, ?> sale) {
        return given()
                .spec(spec)
                .body(sale)
            .when()
                .post(SALES);
    }

    public static Response sell(String token, long plantId, Object quantity) {
        return sell(ApiSpec.withToken(token), Map.of("plantId", plantId, "quantity", quantity));
    }

    public static Response list(RequestSpecification spec, Map<String, ?> filters) {
        return given()
                .spec(spec)
                .queryParams(filters)
            .when()
                .get(SALES);
    }

    public static Response list(String token, Map<String, ?> filters) {
        return list(ApiSpec.withToken(token), filters);
    }

    public static Response delete(RequestSpecification spec, long saleId) {
        return given()
                .spec(spec)
            .when()
                .delete(SALES + "/{id}", saleId);
    }

    public static Response delete(String token, long saleId) {
        return delete(ApiSpec.withToken(token), saleId);
    }

    public static int countAll(String token) {
        return list(token, Map.of())
            .then()
                .statusCode(200)
                .extract().path("data.totalElements");
    }

    public static List<Long> findIds(String token, String search) {
        return list(token, Map.of("search", search, "size", 100))
            .then()
                .statusCode(200)
                .extract().jsonPath().getList("data.content.id", Long.class);
    }
}
