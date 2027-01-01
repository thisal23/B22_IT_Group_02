package group02.m06.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Admin App login. Setup only in M06. */
public class AdminLoginPage extends BasePage {

    private final By username = By.cssSelector("[data-testid='login-username']");
    private final By password = By.cssSelector("[data-testid='login-password']");
    private final By submit = By.cssSelector("[data-testid='login-submit']");

    public AdminLoginPage(WebDriver driver) {
        super(driver);
    }

    public void logInAs(String user, String pass) {
        openPath("/admin/login");
        visible(username).sendKeys(user);
        driver.findElement(password).sendKeys(pass);
        click(submit);
        wait.until(d -> !currentPath().startsWith("/admin/login"));
    }
}
