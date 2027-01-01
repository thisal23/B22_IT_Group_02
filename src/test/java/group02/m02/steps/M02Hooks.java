package group02.m02.steps;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class M02Hooks {
    private final M02Context ctx;

    public M02Hooks(M02Context ctx) {
        this.ctx = ctx;
    }

    @After
    public void finish(Scenario scenario) {
        if (ctx.driverIfOpen() != null) {
            if (scenario.isFailed()) {
                byte[] shot = ((TakesScreenshot) ctx.driverIfOpen()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(shot, "image/png", "screenshot");
            }
            ctx.driverIfOpen().quit();
        }
        // Delete only what THIS scenario created: plants first, then newest categories first
        while (!ctx.createdPlants.isEmpty()) ctx.api.deletePlant(ctx.admin(), ctx.createdPlants.pop());
        while (!ctx.createdCategories.isEmpty()) ctx.api.delete(ctx.admin(), ctx.createdCategories.pop());
    }
}
