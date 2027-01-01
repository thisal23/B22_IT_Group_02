package group02.m06.api;

import group02.common.Config;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.JsonConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/** One reusable request specification for every M06 API client (practical session, "Reuse"). */
public final class ApiSpec {

    static {
        // Print the request and response only when a RestAssured check fails.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    // Prices are read as BigDecimal, so 12.50 stays "12.50" and is not turned into 12.5.
    private static final RestAssuredConfig CONFIG = RestAssuredConfig.config()
            .jsonConfig(JsonConfig.jsonConfig().numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL));

    private static final RequestSpecification BASE = new RequestSpecBuilder()
            .setBaseUri(Config.baseUrl())
            .setContentType(ContentType.JSON)
            .setConfig(CONFIG)
            .build();

    private ApiSpec() {
    }

    public static RequestSpecification guest() {
        return given().spec(BASE);
    }

    public static RequestSpecification withToken(String token) {
        return given().spec(BASE).header("Authorization", "Bearer " + token);
    }
}
