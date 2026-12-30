package plant;

import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;

// One of these is created for each scenario. Steps share it.
public class TestContext {
    public String token;
    public Response response;
    public WebDriver driver;
}
