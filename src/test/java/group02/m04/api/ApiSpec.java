package group02.m04.api;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class ApiSpec {

    public static RequestSpecification withoutToken() {
        return builder().build();
    }

    public static RequestSpecification withToken(String token) {
        return builder().addHeader("Authorization", "Bearer " + token).build();
    }

    private static RequestSpecBuilder builder() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .setContentType(ContentType.JSON);
    }
}
