package group02.m01.pages;

import group02.m01.support.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ClientHeaderPage {
    private final WebDriver driver;
    private static final By HEADER = By.cssSelector("nav, header");

    public ClientHeaderPage(WebDriver driver) {
        this.driver = driver;
    }

    private WebDriverWait waitFor() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String path){
        driver.get(Config.CLIENT_URL.replace("/client", "") + path);
        waitFor().until(ExpectedConditions.visibilityOfElementLocated(HEADER));
    }

    public String headerText() {
        return driver.findElement(HEADER).getText().toLowerCase();
    }

    public boolean waitForHeaderToContain(String text) {
        try {
            return waitFor().until(d -> headerText().contains(text.toLowerCase()));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean waitForUrlContaining(String part) {
        try{
            return waitFor().until(ExpectedConditions.urlContains(part));
        } catch (TimeoutException e){
            return false;
        }
    }

    public String currentUrl() {return driver.getCurrentUrl(); }

    public boolean waitForBodyText(String text) {
        try{
            return waitFor().until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), text));
        }
        catch (TimeoutException e){
            return false;
        }
    }


}
