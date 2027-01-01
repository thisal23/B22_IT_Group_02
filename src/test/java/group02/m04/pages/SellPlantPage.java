package group02.m04.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

public class SellPlantPage extends BasePage {

    private static final String PATH = "/admin/sales/new";

    private final By message = By.cssSelector("[data-testid='page-alert']");
    private final By sellForm = By.cssSelector("[data-testid='sell-form']");
    private final By plantList = By.cssSelector("[data-testid='sell-plant-select']");
    private final By plantError = By.cssSelector("[data-testid='sell-plant-error']");
    private final By quantityInput = By.cssSelector("[data-testid='sell-quantity']");
    private final By quantityError = By.cssSelector("[data-testid='sell-quantity-error']");
    private final By sellButton = By.cssSelector("[data-testid='sell-submit']");
    private final By cancelButton = By.cssSelector("[data-testid='sell-cancel']");

    public SellPlantPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        goTo(PATH);
        waitUntilLoaded();
    }

    public void waitUntilLoaded() {
        waitForVisible(plantList);
    }

    public void fillInSale(String plantName, String quantity) {
        new Select(waitForVisible(plantList)).selectByVisibleText(findOption(plantName));
        fillIn(quantityInput, quantity);
    }

    public void submit() {
        clickOn(sellButton);
    }

    public void sell(String plantName, String quantity) {
        fillInSale(plantName, quantity);
        submit();
    }

    public void sellWithoutPlant(String quantity) {
        fillIn(quantityInput, quantity);
        submit();
    }

    public void cancel() {
        clickOn(cancelButton);
    }

    public String getMessage() {
        return readText(message);
    }

    public String getPlantError() {
        return readText(plantError);
    }

    public String getQuantityError() {
        return readText(quantityError);
    }

    public String getSelectedPlant() {
        return new Select(waitForVisible(plantList)).getFirstSelectedOption().getText();
    }

    public List<String> getPlantOptions() {
        return new Select(waitForVisible(plantList)).getOptions().stream().map(WebElement::getText).toList();
    }

    public boolean isPlantRemoved(String plantName) {
        try {
            return wait.until(d -> getPlantOptions().stream().noneMatch(option -> option.startsWith(plantName)));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isOpen() {
        return isAt(PATH);
    }

    public boolean isFormShown() {
        return isShown(sellForm);
    }

    private String findOption(String plantName) {
        return getPlantOptions().stream()
                .filter(option -> option.startsWith(plantName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(plantName + " is not in the Plant dropdown"));
    }
}
