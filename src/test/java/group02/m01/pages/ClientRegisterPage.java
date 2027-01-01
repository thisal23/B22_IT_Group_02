package group02.m01.pages;

import group02.m01.support.Config;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.ElementClickInterceptedException;
import java.time.Duration;

public class ClientRegisterPage {
    private final WebDriver driver;
    public ClientRegisterPage(WebDriver driver) { this.driver = driver; }

    private WebDriverWait waitFor() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Finds the input that follows a label, e.g. the label "Full Name". Adjust after Inspect if needed.
    private By field(String label) {
        return By.xpath("//label[contains(normalize-space(),'" + label + "')]/following::input[1]");
    }

    public void open() {
        driver.get(Config.CLIENT_URL + "/register");
        waitFor().until(ExpectedConditions.visibilityOfElementLocated(field("Full Name")));
    }

    public void fillForm(String fullName, String email, String username, String password, String confirm) {
        driver.findElement(field("Full Name")).sendKeys(fullName);
        driver.findElement(field("Email")).sendKeys(email);
        driver.findElement(field("Username")).sendKeys(username);
        // "Password" also matches "Confirm Password", so use exact label text for the first one
        driver.findElement(By.xpath("//label[normalize-space()='Password' or normalize-space()='Password *']/following::input[1]"))
                .sendKeys(password);
        driver.findElement(field("Confirm Password")).sendKeys(confirm);
    }

    public void submit() {
        By btn = By.xpath("//form//button[normalize-space()='Register']");
        WebElement button = waitFor().until(ExpectedConditions.visibilityOfElementLocated(btn));

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", button);

        try {
            waitFor().until(ExpectedConditions.elementToBeClickable(btn)).click();
        } catch (ElementClickInterceptedException e) {
            // something still covers the button; click through the browser instead
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        }
    }

    private By fieldContainer(String label) {
        return By.xpath("//label[starts-with(normalize-space(),'" + label + "')]/parent::div");
    }

    public boolean waitForMessageBelow(String label, String message) {
        try {
            return waitFor().until(
                    ExpectedConditions.textToBePresentInElementLocated(fieldContainer(label), message));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String textOfField(String label) {
        return driver.findElement(fieldContainer(label)).getText();
    }

    public String currentUrl() { return driver.getCurrentUrl(); }

    public boolean isLoginLinkDisplayed(String fullText) {
        boolean textShown = driver.findElement(By.tagName("body")).getText().contains(fullText);
        boolean linkShown = !driver.findElements(By.xpath("//a[normalize-space()='Log in']")).isEmpty();
        return textShown && linkShown;
    }

    private By inputOf(String label) {
        String cond = label.equals("Password")
                ? "(normalize-space()='Password' or normalize-space()='Password *')"
                : "contains(normalize-space(),'" + label + "')";
        return By.xpath("//label[" + cond + "]/following::input[1]");
    }

    public String inputType(String label) {
        return driver.findElement(inputOf(label)).getDomProperty("type");
    }

    public String inputValue(String label) {
        return driver.findElement(inputOf(label)).getDomProperty("value");
    }
}