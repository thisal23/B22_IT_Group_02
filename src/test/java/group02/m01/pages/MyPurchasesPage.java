package group02.m01.pages;

import group02.m01.support.Config;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MyPurchasesPage {
    private final WebDriver driver;
    private static final By ROWS = By.cssSelector("table tbody tr");
    private static final By HEADERS = By.cssSelector("table thead th");

    public MyPurchasesPage(WebDriver driver) { this.driver = driver; }

    private WebDriverWait waitFor() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String bodyText() { return driver.findElement(By.tagName("body")).getText(); }

    public void open() { driver.get(Config.CLIENT_URL + "/purchases"); }

    /** Waits until the table has rows, or the empty message is shown. */
    public void waitUntilLoaded() {
        waitFor().until(d -> !d.findElements(ROWS).isEmpty()
                || bodyText().contains("You have not made any purchases yet."));
    }

    /** Header texts without sort arrows or other symbols. */
    public List<String> headers() {
        List<String> result = new ArrayList<>();
        for (WebElement th : driver.findElements(HEADERS)) {
            result.add(th.getText().replaceAll("[^A-Za-z ]", "").trim());
        }
        return result;
    }

    /** All rows on the current page; each row is a list of cell texts. Retries if the table re-renders. */
    public List<List<String>> rows() {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                List<List<String>> result = new ArrayList<>();
                for (WebElement tr : driver.findElements(ROWS)) {
                    List<String> cells = new ArrayList<>();
                    for (WebElement td : tr.findElements(By.tagName("td"))) cells.add(td.getText().trim());
                    result.add(cells);
                }
                return result;
            } catch (StaleElementReferenceException e) {
                // table was replaced while reading; try again
            }
        }
        return new ArrayList<>();
    }

    public void waitForRowsToChange(List<List<String>> before) {
        try {
            waitFor().until(d -> {
                List<List<String>> now = rows();
                return !now.isEmpty() && !now.equals(before);
            });
        } catch (TimeoutException e) {
            // the calling assertion will report what is actually shown
        }
    }

    public void clickHeader(String header) {
        By th = By.xpath("//table//th[starts-with(normalize-space(.),'" + header + "')]");
        waitFor().until(ExpectedConditions.elementToBeClickable(th)).click();
    }

    public void clickNext() {
        List<List<String>> before = rows();
        By next = By.xpath("//*[self::button or self::a][normalize-space()='Next']");
        waitFor().until(ExpectedConditions.elementToBeClickable(next)).click();
        waitForRowsToChange(before);
    }

    /** The "Showing x–y of z purchases" line, with the en dash replaced by a hyphen. */
    public String summary() {
        Matcher m = Pattern.compile("Showing[^\\n]*purchases").matcher(bodyText());
        return m.find() ? m.group().replace('\u2013', '-').trim() : "";
    }

    public boolean waitForBodyText(String text) {
        try {
            return waitFor().until(
                    ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), text));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean hasButton(String text) {
        return !driver.findElements(
                By.xpath("//*[self::button or self::a][normalize-space()='" + text + "']")).isEmpty();
    }

    public void clickButton(String text) {
        By b = By.xpath("//*[self::button or self::a][normalize-space()='" + text + "']");
        try {
            waitFor().until(ExpectedConditions.elementToBeClickable(b)).click();
        } catch (TimeoutException e) {
            // a missing button is a failed check of the page, not a crash of the test
            String page = bodyText();
            throw new AssertionError("The \"" + text + "\" button is not shown. Page starts with: "
                    + page.substring(0, Math.min(300, page.length())), e);
        }
    }
}