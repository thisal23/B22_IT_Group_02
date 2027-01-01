package group02.m04.steps;

import group02.m04.api.AuthApi;
import group02.m04.api.Config;
import io.restassured.response.Response;
import java.util.List;
import org.openqa.selenium.WebDriver;

public class TestContext {

    public WebDriver driver;
    public Response response;
    public List<Response> responses;
    public int salesBefore;

    private String adminToken;

    public String adminToken() {
        if (adminToken == null) {
            adminToken = AuthApi.loginAsAdmin();
        }
        return adminToken;
    }

    public String clientToken() {
        return AuthApi.loginAsClient(Config.get("client.username"), Config.get("client.password"));
    }

    public String adminLikeClientToken() {
        return AuthApi.loginAsClient(
                Config.get("m04.admin.like.client.username"), Config.get("m04.admin.like.client.password"));
    }

    public String idleClientToken() {
        return AuthApi.loginAsClient(Config.get("m04.idle.client.username"), Config.get("m04.idle.client.password"));
    }
}
