package group02.m02.pages;

import group02.m02.M02Config;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Long.parseLong(M02Config.get("timeout.seconds"))));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    /** Waits, scrolls the element to the middle, then clicks. Retries while something covers it. */
    protected void click(By by) {
        WebDriverWait retry = new WebDriverWait(driver, Duration.ofSeconds(Long.parseLong(M02Config.get("timeout.seconds"))));
        retry.ignoring(ElementClickInterceptedException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(d -> {
                    WebElement e = d.findElement(by);
                    if (!e.isDisplayed() || !e.isEnabled()) return false;
                    scrollAndClick(e);
                    return true;
                });
    }

    /** The app scrolls smoothly, so ask for an instant scroll before clicking. */
    protected void scrollAndClick(WebElement e) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', behavior:'instant'});", e);
        e.click();
    }

    protected static By button(String text) {
        return By.xpath("//*[self::button or self::a][normalize-space()='" + text + "']");
    }

    protected void type(By by, String text) {
        WebElement e = visible(by);
        e.clear();
        e.sendKeys(text);
    }

    public void open(String path) {
        driver.get(M02Config.get("base.url") + path);
    }

    public String url() {
        return driver.getCurrentUrl();
    }

    public String text() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public boolean isShown(By by) {
        return driver.findElements(by).stream().anyMatch(WebElement::isDisplayed);
    }

    public void back() {
        driver.navigate().back();
    }

    public void forward() {
        driver.navigate().forward();
    }

    public void refresh() {
        driver.navigate().refresh();
    }
}
