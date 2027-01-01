package group02.m01.support;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class UiActions {

    private static WebDriverWait waitFor(WebDriver d) {
        return new WebDriverWait(d, Duration.ofSeconds(10));
    }

    public static void click(WebDriver d, By by) {
        WebElement e = waitFor(d).until(ExpectedConditions.visibilityOfElementLocated(by));
        ((JavascriptExecutor) d).executeScript("arguments[0].scrollIntoView({block: 'center'});", e);
        try {
            waitFor(d).until(ExpectedConditions.elementToBeClickable(by)).click();
        } catch (ElementClickInterceptedException ex) {
            ((JavascriptExecutor) d).executeScript("arguments[0].click();", e);
        }
    }

    public static void type(WebDriver d, By by, String text) {
        WebElement e = waitFor(d).until(ExpectedConditions.visibilityOfElementLocated(by));
        e.clear();
        e.sendKeys(text);
    }

    /** Selects the option whose text equals the given text (spaces ignored); falls back to "contains". */
    public static void selectByText(WebDriver d, By by, String text) {
        WebElement el = waitFor(d).until(ExpectedConditions.visibilityOfElementLocated(by));
        Select select = new Select(el);
        for (WebElement o : select.getOptions()) {
            if (o.getText().trim().equals(text)) { select.selectByVisibleText(o.getText()); return; }
        }
        for (WebElement o : select.getOptions()) {
            if (o.getText().contains(text)) { select.selectByVisibleText(o.getText()); return; }
        }
        throw new AssertionError("Option '" + text + "' not found. Options: "
                + select.getOptions().stream().map(o -> o.getText().trim()).toList());
    }

    /** Waits until the page has left the "add" form; if it does not, reports what the page says. */
    public static void waitUntilSaved(WebDriver d, String what) {
        try {
            waitFor(d).until(x -> !x.getCurrentUrl().contains("/add"));
        } catch (TimeoutException e) {
            String text = d.findElement(By.tagName("body")).getText();
            throw new AssertionError("Setup: could not save " + what + ". Page text:\n" + text);
        }
    }

    public static String bodyText(WebDriver d) {
        return d.findElement(By.tagName("body")).getText();
    }
}