package group02.m04.steps;

import group02.m04.pages.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    private final TestContext ctx;
    private final TestData data;

    public Hooks(TestContext ctx, TestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    @Before("@ui")
    public void openBrowser() {
        ctx.driver = DriverFactory.createDriver();
    }

    @After(value = "@ui", order = 2)
    public void closeBrowser(Scenario scenario) {
        if (ctx.driver == null) {
            return;
        }
        if (scenario.isFailed()) {
            byte[] screenshot = ((TakesScreenshot) ctx.driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", scenario.getName());
        }
        ctx.driver.quit();
    }

    @After(order = 1)
    public void deleteTestData() {
        data.deleteAll();
    }
}
