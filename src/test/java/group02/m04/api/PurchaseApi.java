package group02.m04.api;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import java.util.Map;

public class PurchaseApi {

    private static final String PURCHASES = "/api/client/purchases";

    public static Response buy(String token, long plantId, int quantity) {
        return given()
                .spec(ApiSpec.withToken(token))
                .body(Map.of("plantId", plantId, "quantity", quantity))
            .when()
                .post(PURCHASES);
    }

    public static Response getMyPurchases(String token) {
        return given()
                .spec(ApiSpec.withToken(token))
                .queryParam("size", 100)
            .when()
                .get(PURCHASES);
    }
}
