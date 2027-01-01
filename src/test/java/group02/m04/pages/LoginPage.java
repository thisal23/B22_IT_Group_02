package group02.m04.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final String ADMIN_LOGIN = "/admin/login";
    private static final String CLIENT_LOGIN = "/client/login";

    private final By usernameInput = By.cssSelector("[data-testid='login-username']");
    private final By passwordInput = By.cssSelector("[data-testid='login-password']");
    private final By loginButton = By.cssSelector("[data-testid='login-submit']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void openAdminLogin() {
        goTo(ADMIN_LOGIN);
        waitForVisible(loginButton);
    }

    public void loginAsAdmin(String username, String password) {
        openAdminLogin();
        login(username, password);
        wait.until(d -> !isAt(ADMIN_LOGIN));
    }

    public void loginAsClient(String username, String password) {
        goTo(CLIENT_LOGIN);
        login(username, password);
        wait.until(d -> !isAt(CLIENT_LOGIN));
    }

    public boolean isAdminLoginShown() {
        waitForVisible(loginButton);
        return isAt(ADMIN_LOGIN);
    }

    private void login(String username, String password) {
        fillIn(usernameInput, username);
        fillIn(passwordInput, password);
        clickOn(loginButton);
    }
}
