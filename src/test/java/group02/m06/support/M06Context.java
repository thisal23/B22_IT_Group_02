package group02.m06.support;

import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;

import java.util.ArrayList;
import java.util.List;

/**
 * One per scenario, created by PicoContainer and handed to every step class.
 * Never static, so nothing leaks between scenarios (practical session, "Sharing state").
 */
public class M06Context {
    public final TestData data = new TestData();
    public String adminToken;
    public String clientToken;
    public Response response;
    public final List<Response> responses = new ArrayList<>();
    public WebDriver driver;
}
