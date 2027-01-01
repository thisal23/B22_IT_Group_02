package group02.m04.pages;

import group02.m04.api.Config;
import java.util.Map;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class DriverFactory {

    public static WebDriver createDriver() {
        if (Config.browser().equals("firefox")) {
            FirefoxOptions options = new FirefoxOptions();
            if (Config.headless()) {
                options.addArguments("-headless");
            }
            return new FirefoxDriver(options);
        }
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1280,900");
        options.setExperimentalOption("prefs", Map.of("profile.password_manager_leak_detection", false));
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        return new ChromeDriver(options);
    }
}
