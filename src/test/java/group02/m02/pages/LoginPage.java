package group02.m02.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {
    private final By username = By.cssSelector("#username, input[name='username']");
    private final By password = By.cssSelector("input[type='password']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void loginAs(String user, String pass) {
        open("/admin/login");
        type(username, user);
        type(password, pass);
        click(button("Login"));
        wait.until(ExpectedConditions.urlContains("/admin/dashboard"));
    }
}
