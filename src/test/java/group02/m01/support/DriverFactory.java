package group02.m01.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

public class DriverFactory {
    public static WebDriver create() {
        ChromeOptions o = new ChromeOptions();
        if (Boolean.getBoolean("headless")) o.addArguments("--headless=new");
        o.addArguments("--window-size=1366,900");
        WebDriver d = new ChromeDriver(o);
        d.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        return d;

    }
}
