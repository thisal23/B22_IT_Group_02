package group02.m01.pages;

import group02.m01.support.Config;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import group02.m01.support.UiActions;

import java.time.Duration;

public class BuyPlantPage {
    private final WebDriver driver;
    public BuyPlantPage(WebDriver driver) { this.driver = driver; }

    /** Finds the plant in the catalog, opens its Buy page, buys the quantity and waits for My Purchases. */
    public void buy(String plantName, int quantity) {
        driver.get(Config.CLIENT_URL + "/plants");

        By search = By.cssSelector("input[placeholder*='earch' i], input[type='search']");
        WebElement box = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(search));
        box.clear();
        box.sendKeys(plantName);
        box.sendKeys(Keys.ENTER);

        // the Buy button inside the card that contains this plant's name
        By buyButton = By.xpath("//*[normalize-space()='" + plantName + "']"
                + "/ancestor::*[.//*[self::button or self::a][normalize-space()='Buy']][1]"
                + "//*[self::button or self::a][normalize-space()='Buy']");
        UiActions.click(driver, buyButton);

        UiActions.type(driver,
                By.xpath("//label[contains(normalize-space(),'Quantity')]/following::input[1]"),
                String.valueOf(quantity));
        UiActions.click(driver, By.xpath("//button[normalize-space()='Confirm Purchase']"));

        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                    ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"),
                            "Purchase completed successfully."));
        } catch (TimeoutException e) {
            throw new AssertionError("Setup: purchase of " + plantName + " failed. Page text:\n"
                    + UiActions.bodyText(driver));
        }
    }
}