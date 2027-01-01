package group02.m01.pages;

import group02.m01.support.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import group02.m01.support.UiActions;

import java.time.Duration;

public class ClientLoginPage {
    private final WebDriver driver;
    public ClientLoginPage(WebDriver driver) { this.driver = driver; }

    private WebDriverWait waitFor(){
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open() { driver.get(Config.CLIENT_URL + "/login"); }

    public void login(String username, String password) {
        WebElement u = driver.findElement(By.cssSelector("input[type='text'], input[name='username']"));
        WebElement p = driver.findElement(By.cssSelector("input[type='password']"));
        u.clear();
        u.sendKeys(username);
        p.clear();
        p.sendKeys(password);
        By btn = By.xpath("//button[normalize-space()='Login']");
        waitFor().until(ExpectedConditions.elementToBeClickable(btn)).click();
    }

    public boolean waitUntilLoggedIn() {
        try{
            return  waitFor().until(ExpectedConditions.not(ExpectedConditions.urlContains("/client/login")));
        } catch (TimeoutException e){
            return false;
        }
    }

    public void logout() {
        UiActions.click(driver, By.xpath("//*[self::a or self::button][normalize-space()='Logout']"));
        waitFor().until(ExpectedConditions.urlContains("/client/plants"));
    }


}
