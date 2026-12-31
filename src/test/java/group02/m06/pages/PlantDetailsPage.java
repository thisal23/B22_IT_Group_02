package group02.m06.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Client App Plant Details, /client/plants/{id} (SRS 7.4). */
public class PlantDetailsPage extends BasePage {

    private final By details = By.id("plant-details");
    private final By notFound = By.id("plant-not-found");
    private final By name = By.id("plant-name");
    private final By category = By.id("plant-category");
    private final By price = By.id("plant-price");
    private final By badge = By.id("stock-badge");
    private final By buyButton = By.id("buy-button");
    private final By backToCatalog = By.id("back-to-catalog");
    private final By notFoundHint = By.cssSelector("#plant-not-found p");

    public PlantDetailsPage(WebDriver driver) {
        super(driver);
    }

    public PlantDetailsPage open(String id) {
        openPath("/client/plants/" + id);
        return waitUntilLoaded();
    }

    public PlantDetailsPage waitUntilLoaded() {
        wait.until(d -> isShown(details) || isShown(notFound));
        return this;
    }

    public void clickBuy() {
        click(buyButton);
    }

    public void clickBackToCatalog() {
        click(backToCatalog);
    }

    public String plantName() {
        return text(name);
    }

    public String categoryPath() {
        return text(category);
    }

    public String price() {
        return text(price);
    }

    public String badgeText() {
        return text(badge);
    }

    public String badgeColour() {
        WebElement element = visible(badge);
        return colourOf(element);
    }

    public boolean buyButtonEnabled() {
        return visible(buyButton).isEnabled();
    }

    public boolean notFoundShown() {
        return isShown(notFound);
    }

    public String notFoundMessage() {
        return text(By.cssSelector("#plant-not-found [data-testid='not-found-message']"));
    }

    public String notFoundHint() {
        return text(notFoundHint);
    }
}
