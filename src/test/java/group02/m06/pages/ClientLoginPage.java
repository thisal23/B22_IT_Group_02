package group02.m06.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Client App login. Used only as setup in M06 (login is another member's scope). */
public class ClientLoginPage extends BasePage {

    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By submit = By.id("login-submit");
    private final By logout = By.cssSelector("[data-testid='header-logout']");

    public ClientLoginPage(WebDriver driver) {
        super(driver);
    }

    public ClientLoginPage open() {
        openPath("/client/login");
        return this;
    }

    public void logInAs(String user, String pass) {
        visible(username).clear();
        driver.findElement(username).sendKeys(user);
        driver.findElement(password).clear();
        driver.findElement(password).sendKeys(pass);
        click(submit);
        wait.until(d -> !currentPath().startsWith("/client/login"));
    }

    public void logOut() {
        click(logout);
        wait.until(d -> !d.findElements(By.cssSelector("[data-testid='header-login']")).isEmpty());
    }
}
