package group02.m04.pages;

import group02.m04.api.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.timeout());
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected void goTo(String path) {
        driver.get(Config.baseUrl() + path);
    }

    protected boolean isAt(String path) {
        return driver.getCurrentUrl().split("\\?")[0].equals(Config.baseUrl() + path);
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void clickOn(By locator) {
        clickOn(wait.until(ExpectedConditions.elementToBeClickable(locator)));
    }

    protected void clickOn(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
        element.click();
    }

    protected void fillIn(By locator, String text) {
        WebElement field = waitForVisible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected boolean isShown(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    protected String readText(By locator) {
        wait.until(d -> !d.findElement(locator).getText().isBlank());
        return driver.findElement(locator).getText().trim();
    }
}
