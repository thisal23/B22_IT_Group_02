package group02.m01.steps;

import io.cucumber.java.*;
import org.openqa.selenium.*;
import group02.m01.support.DriverFactory;

public class Hooks {
    private final TestContext ctx;
    public Hooks(TestContext ctx) {this.ctx = ctx; }

    @Before("@ui")
    public void start() { ctx.driver = DriverFactory.create(); }

    @After("@ui")
    public void stop(Scenario s){
        if(s.isFailed()){
            byte[] png = ((TakesScreenshot) ctx.driver).getScreenshotAs(OutputType.BYTES);
            s.attach(png, "image/png", "failure");
        }
        ctx.driver.quit();
    }
}
