package group02.m06.pages;

import group02.common.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Shared page object code. Page objects follow the Week 11 rules: private locators,
 * methods named after user actions, explicit waits inside, and no assertions.
 */
abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds()));
        // Lists are rebuilt after every search, so an element read mid-refresh can go stale: try again.
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected void openPath(String path) {
        driver.get(Config.baseUrl() + path);
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement clickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Scrolls the element to the middle of the window first. "instant" matters: Bootstrap turns on
     * smooth scrolling, and a click during the scroll lands on the wrong spot.
     */
    protected void click(By locator) {
        WebElement element = clickable(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", element);
        clickable(locator).click();
    }

    protected boolean isShown(By locator) {
        return !driver.findElements(locator).isEmpty() && driver.findElement(locator).isDisplayed();
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    public String currentPath() {
        String url = driver.getCurrentUrl();
        return url.substring(Config.baseUrl().length());
    }

    public String title() {
        return driver.getTitle();
    }

    public void waitForPath(String pathStart) {
        wait.until(d -> currentPath().startsWith(pathStart));
    }

    /** Turns a Bootstrap badge class into the colour a tester sees. */
    protected static String colourOf(WebElement badge) {
        String classes = badge.getAttribute("class");
        if (classes.contains("text-bg-danger")) return "red";
        if (classes.contains("badge-orange")) return "orange";
        if (classes.contains("text-bg-success")) return "green";
        return "other (" + classes + ")";
    }
}
