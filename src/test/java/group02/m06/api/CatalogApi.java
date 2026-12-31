package group02.m06.api;

import io.restassured.response.Response;

import java.util.Map;

/** Client Public APIs: no token (Guest). SRS 7.3, 7.4 and 4.8. */
public class CatalogApi {

    public Response plants(Map<String, ?> query) {
        return ApiSpec.guest().queryParams(query).get("/api/client/public/plants");
    }

    public Response plant(Object id) {
        return ApiSpec.guest().get("/api/client/public/plants/{id}", id);
    }

    public Response categories() {
        return ApiSpec.guest().get("/api/client/public/categories");
    }
}
