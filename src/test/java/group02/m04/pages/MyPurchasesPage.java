package group02.m04.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class MyPurchasesPage extends BasePage {

    private final By plants = By.cssSelector("[data-testid='purchases-table'] .purchase-plant");
    private final By emptyMessage = By.cssSelector("[data-testid='purchases-empty']");

    public MyPurchasesPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        goTo("/client/purchases");
        wait.until(d -> isShown(plants) || isShown(emptyMessage));
    }

    public List<String> getPlants() {
        return driver.findElements(plants).stream().map(WebElement::getText).toList();
    }
}
