package group02.m03.pages;

import group02.m03.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(8));
    }

    public void open() {
        driver.get(Config.baseUrl() + "/admin/login");
    }

    public void login(String username, String password) {
        control("username", "Username").sendKeys(username);
        control("password", "Password").sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Login']"))).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
    }

    private WebElement control(String name, String label) {
        List<WebElement> byName = driver.findElements(By.name(name));
        if (!byName.isEmpty() && byName.get(0).isDisplayed()) {
            return byName.get(0);
        }
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//label[contains(.,'" + label + "')]/following::input[1]")));
    }
}
