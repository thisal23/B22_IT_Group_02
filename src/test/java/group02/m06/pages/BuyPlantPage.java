package group02.m06.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/** Client App Buy Plant, /client/plants/{id}/buy (SRS 7.5). */
public class BuyPlantPage extends BasePage {

    private final By pageTitle = By.cssSelector("[data-testid='page-title']");
    private final By buyCard = By.id("buy-card");
    private final By notFound = By.id("plant-not-found");
    private final By plantName = By.id("plant-name");
    private final By unitPrice = By.id("unit-price");
    private final By availableStock = By.id("available-stock");
    private final By outOfStockBanner = By.id("out-of-stock");
    private final By quantity = By.id("quantity");
    private final By quantityError = By.id("quantity-error");
    private final By totalPrice = By.id("total-price");
    private final By confirmButton = By.id("confirm-purchase");
    private final By cancelLink = By.id("cancel-purchase");
    private final By backToCatalog = By.cssSelector("#plant-not-found [data-testid='back-to-catalog']");

    public BuyPlantPage(WebDriver driver) {
        super(driver);
    }

    public BuyPlantPage open(String id) {
        openPath("/client/plants/" + id + "/buy");
        return waitUntilLoaded();
    }

    public BuyPlantPage waitUntilLoaded() {
        wait.until(d -> isShown(buyCard) || isShown(notFound));
        return this;
    }

    // ---------- user actions ----------

    public void enterQuantity(String value) {
        WebElement box = visible(quantity);
        box.clear();
        if (!value.isEmpty()) {
            box.sendKeys(value);
        }
    }

    public void clickConfirm() {
        click(confirmButton);
    }

    public void doubleClickConfirm() {
        new Actions(driver).doubleClick(clickable(confirmButton)).perform();
    }

    public void clickCancel() {
        click(cancelLink);
    }

    /** After a rejected purchase the page reloads the plant: wait until the stock shown is this value. */
    public void waitForAvailableStock(String expected) {
        wait.until(d -> expected.equals(d.findElement(availableStock).getText().trim()));
    }

    public void waitForQuantityError() {
        wait.until(d -> !d.findElement(quantityError).getText().isBlank());
    }

    // ---------- what the user reads ----------

    public String heading() {
        return text(pageTitle);
    }

    public String plantName() {
        return text(plantName);
    }

    public String unitPrice() {
        return text(unitPrice);
    }

    public String availableStock() {
        return text(availableStock);
    }

    public String quantityValue() {
        return visible(quantity).getAttribute("value");
    }

    public String totalPrice() {
        return text(totalPrice);
    }

    public String quantityError() {
        return driver.findElement(quantityError).getText().trim();
    }

    public boolean outOfStockBannerShown() {
        return isShown(outOfStockBanner);
    }

    public String outOfStockBannerText() {
        return text(outOfStockBanner);
    }

    public String outOfStockBannerClass() {
        return driver.findElement(outOfStockBanner).getAttribute("class");
    }

    public boolean confirmEnabled() {
        return driver.findElement(confirmButton).isEnabled();
    }

    public boolean notFoundShown() {
        return isShown(notFound);
    }

    public String notFoundMessage() {
        return text(By.cssSelector("#plant-not-found [data-testid='not-found-message']"));
    }

    public boolean backToCatalogShown() {
        return isShown(backToCatalog);
    }
}
