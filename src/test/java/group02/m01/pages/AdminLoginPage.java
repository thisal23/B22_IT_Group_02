package group02.m01.pages;

import group02.m01.support.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;


public class AdminLoginPage {
    private final WebDriver driver;
    public AdminLoginPage(WebDriver d) { this.driver = d; }

    public void open() { driver.get(Config.ADMIN_URL + "/login"); }
    public void login(String u, String p){
        driver.findElement(By.cssSelector("input[type='text'], input[name='username']")).sendKeys(u);
        driver.findElement(By.cssSelector("input[type='password']")).sendKeys(p);
        By btn = By.xpath("//button[normalize-space()='Login']");
        waitFor().until(ExpectedConditions.elementToBeClickable(btn)).click();
    }
    public String bodyText() { return driver.findElement(By.tagName("body")).getText(); }
    public String currentUrl() { return driver.getCurrentUrl(); }

    private WebDriverWait waitFor() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public boolean waitForUrlContaining(String part) {
        try {
            return waitFor().until(ExpectedConditions.urlContains(part));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String waitForText(String text) {
        try {
            waitFor().until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), text));
        } catch (TimeoutException e) {
            // fall through; the assertion will show the real page text
        }
        return bodyText();
    }
}
