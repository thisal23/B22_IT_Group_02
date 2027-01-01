package group02.m06.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Client App My Purchases. M06 only reads the message shown after a purchase. */
public class MyPurchasesPage extends BasePage {

    private final By alert = By.cssSelector("#page-alert .alert");

    public MyPurchasesPage(WebDriver driver) {
        super(driver);
    }

    public String messageAfterPurchase() {
        waitForPath("/client/purchases");
        return text(alert);
    }
}
