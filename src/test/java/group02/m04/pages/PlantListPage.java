package group02.m04.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class PlantListPage extends BasePage {

    private final By searchBox = By.cssSelector("[data-testid='plant-search']");
    private final By searchButton = By.cssSelector("[data-testid='plant-search-button']");
    private final By plantRows = By.cssSelector("[data-testid='plants-table'] tbody tr[data-id]");
    private final By plantName = By.cssSelector("[data-testid='plants-table'] .plant-name");
    private final By quantity = By.cssSelector("[data-testid='plants-table'] .quantity-value");
    private final By lowBadge = By.cssSelector("[data-testid='plants-table'] .badge-low");

    public PlantListPage(WebDriver driver) {
        super(driver);
    }

    public void findPlant(String name) {
        goTo("/admin/plants");
        fillIn(searchBox, name);
        clickOn(searchButton);
        wait.until(ExpectedConditions.numberOfElementsToBe(plantRows, 1));
        wait.until(ExpectedConditions.textToBe(plantName, name));
    }

    public String getQuantity() {
        return readText(quantity);
    }

    public boolean hasLowBadge() {
        return isShown(lowBadge);
    }
}
