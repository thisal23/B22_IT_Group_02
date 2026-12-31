package group02.m06.hooks;

import group02.m06.support.Browser;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/** Opens a fresh browser for every M06 UI scenario and closes it after, with a screenshot on failure. */
public class UiHooks {

    private final Browser browser;

    public UiHooks(Browser browser) {
        this.browser = browser;
    }

    @Before("@m06 and @ui")
    public void openBrowser() {
        browser.start();
    }

    @After("@m06 and @ui")
    public void closeBrowser(Scenario scenario) {
        try {
            if (scenario.isFailed() && browser.driver() != null) {
                byte[] png = ((TakesScreenshot) browser.driver()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(png, "image/png", "Page when the scenario failed");
            }
        } finally {
            browser.quit();
        }
    }
}
