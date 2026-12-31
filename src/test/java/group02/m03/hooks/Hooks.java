package group02.m03.hooks;

import group02.m03.Config;
import group02.m03.TestContext;
import group02.m03.api.PlantApi;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

public class Hooks {

    private final TestContext context;
    private final PlantApi api = new PlantApi();

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before(order = 0)
    public void startScenario() {
        context.prefix = randomPrefix();
    }

    @Before(value = "@ui", order = 10)
    public void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,800");
        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
        context.driver = driver;
    }

    @After(order = 20)
    public void removeCreatedData() {
        api.removeCreated(context);
    }

    @After(value = "@ui", order = 10)
    public void closeBrowser(Scenario scenario) {
        WebDriver driver = context.driver;
        if (driver == null) {
            return;
        }
        if (scenario.isFailed()) {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(png, "image/png", "failure");
        }
        driver.quit();
    }

    private String randomPrefix() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        char[] letters = new char[3];
        for (int i = 0; i < letters.length; i++) {
            letters[i] = (char) ('a' + random.nextInt(26));
        }
        return new String(letters);
    }
}
