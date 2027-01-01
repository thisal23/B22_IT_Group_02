package group02.m06.api;

import io.restassured.response.Response;

import java.util.Map;

/** Client Protected APIs for buying. SRS 7.5. */
public class PurchaseApi {

    public Response buyInfo(String token, Object plantId) {
        return ApiSpec.withToken(token).get("/api/client/plants/{id}/buy-info", plantId);
    }

    public Response purchase(String token, Map<String, ?> body) {
        return ApiSpec.withToken(token).body(body).post("/api/client/purchases");
    }

    public int availableStock(String token, int plantId) {
        return buyInfo(token, plantId).then().statusCode(200)
                .extract().jsonPath().getInt("data.availableStock");
    }
}
