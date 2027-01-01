package group02.m04.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class SalesListPage extends BasePage {

    private static final String PATH = "/admin/sales";

    private final By message = By.cssSelector("[data-testid='page-alert']");
    private final By sellPlantButton = By.cssSelector("[data-testid='sell-plant']");
    private final By searchBox = By.cssSelector("[data-testid='sale-search']");
    private final By searchButton = By.cssSelector("[data-testid='sale-search-button']");
    private final By resetButton = By.cssSelector("[data-testid='sale-reset-button']");
    private final By customerTypeList = By.cssSelector("[data-testid='sale-customer-type']");
    private final By soldFromInput = By.cssSelector("[data-testid='sale-sold-from']");
    private final By soldToInput = By.cssSelector("[data-testid='sale-sold-to']");
    private final By soldToError = By.cssSelector("[data-testid='sale-sold-to-error']");
    private final By headings = By.cssSelector("[data-testid='sales-table'] thead th");
    private final By rows = By.cssSelector("[data-testid='sales-table'] tbody tr");
    private final By saleRows = By.cssSelector("[data-testid='sales-table'] tbody tr[data-id]");
    private final By plantCells = By.cssSelector("[data-testid='sales-table'] .sale-plant");
    private final By quantityCells = By.cssSelector("[data-testid='sales-table'] .sale-quantity");
    private final By totalCells = By.cssSelector("[data-testid='sales-table'] .sale-total");
    private final By dateCells = By.cssSelector("[data-testid='sales-table'] .sale-date");
    private final By customerCells = By.cssSelector("[data-testid='sales-table'] .sale-customer");
    private final By adminBadge = By.cssSelector("[data-testid='sales-table'] tr:first-child .sale-customer .badge");
    private final By deleteButtons = By.cssSelector("[data-testid='sales-table'] .btn-delete");
    private final By emptyMessage = By.cssSelector("[data-testid='sales-empty']");
    private final By summary = By.cssSelector("[data-testid='list-summary']");
    private final By pageButtons = By.cssSelector("[data-testid='pagination'] button");
    private final By deleteDialog = By.cssSelector("[data-testid='confirm-dialog']");
    private final By deleteQuestion = By.cssSelector("[data-testid='confirm-message']");
    private final By confirmButton = By.cssSelector("[data-testid='confirm-ok']");
    private final By cancelButton = By.cssSelector("[data-testid='confirm-cancel']");

    public SalesListPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        goTo(PATH);
        waitUntilLoaded();
    }

    public void waitUntilLoaded() {
        wait.until(d -> isAt(PATH) && (isShown(saleRows) || isShown(emptyMessage)));
    }

    public void goToSellPlant() {
        clickOn(sellPlantButton);
    }

    public void search(String text) {
        fillIn(searchBox, text);
        WebElement oldRow = driver.findElement(rows);
        clickOn(searchButton);
        waitForNewRows(oldRow);
    }

    public void searchWithEnterKey(String text) {
        fillIn(searchBox, text);
        WebElement oldRow = driver.findElement(rows);
        waitForVisible(searchBox).sendKeys(Keys.ENTER);
        waitForNewRows(oldRow);
    }

    public void filterByCustomerType(String type) {
        WebElement oldRow = driver.findElement(rows);
        new Select(waitForVisible(customerTypeList)).selectByVisibleText(type);
        waitForNewRows(oldRow);
    }

    public void filterByDates(String from, String to) {
        WebElement oldRow = driver.findElement(rows);
        tryToFilterByDates(from, to);
        waitForNewRows(oldRow);
    }

    public void tryToFilterByDates(String from, String to) {
        chooseDate(soldFromInput, from);
        chooseDate(soldToInput, to);
        clickOn(searchButton);
    }

    public void sortBy(String column) {
        WebElement oldRow = driver.findElement(rows);
        clickOn(findHeading(column).findElement(By.tagName("button")));
        waitForNewRows(oldRow);
    }

    public void goToPage(int number) {
        WebElement oldRow = driver.findElement(rows);
        clickOn(driver.findElements(pageButtons).get(number));
        waitForNewRows(oldRow);
    }

    public void reset() {
        WebElement oldRow = driver.findElement(rows);
        clickOn(resetButton);
        waitForNewRows(oldRow);
    }

    public void startDelete(String plantName) {
        clickOn(driver.findElements(deleteButtons).get(getPlants().indexOf(plantName)));
        wait.until(ExpectedConditions.elementToBeClickable(confirmButton));
    }

    public void confirmDelete() {
        WebElement oldRow = driver.findElement(rows);
        clickOn(confirmButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(deleteDialog));
        waitForNewRows(oldRow);
    }

    public void cancelDelete() {
        clickOn(cancelButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(deleteDialog));
    }

    public String getMessage() {
        return readText(message);
    }

    public String getDeleteQuestion() {
        return readText(deleteQuestion);
    }

    public String getSoldToError() {
        return readText(soldToError);
    }

    public String getEmptyMessage() {
        return readText(emptyMessage);
    }

    public String getSummary() {
        return driver.findElement(summary).getText();
    }

    public List<String> getColumns() {
        return getTexts(headings);
    }

    public List<String> getPageButtons() {
        return getTexts(pageButtons);
    }

    public List<String> getPlants() {
        return getTexts(plantCells);
    }

    public List<String> getCustomers() {
        return getTexts(customerCells);
    }

    public List<String> getSoldDates() {
        return getTexts(dateCells);
    }

    public String getFirstSale(String column) {
        return switch (column) {
            case "Plant" -> getPlants().get(0);
            case "Quantity" -> getTexts(quantityCells).get(0);
            case "Total price" -> getTexts(totalCells).get(0);
            case "Sold date" -> getSoldDates().get(0);
            case "Customer" -> getCustomers().get(0);
            default -> throw new IllegalArgumentException("Unknown column: " + column);
        };
    }

    public boolean firstSaleHasAdminBadge() {
        return isShown(adminBadge);
    }

    public int countDeleteButtons() {
        return driver.findElements(deleteButtons).size();
    }

    public boolean isSellPlantButtonShown() {
        return isShown(sellPlantButton);
    }

    public String getSortDirection(String column) {
        return findHeading(column).getDomAttribute("aria-sort");
    }

    public String getCustomerType() {
        return new Select(waitForVisible(customerTypeList)).getFirstSelectedOption().getText();
    }

    public String getSearchHint() {
        return waitForVisible(searchBox).getDomAttribute("placeholder");
    }

    public boolean areFiltersEmpty() {
        return getValue(searchBox).isEmpty() && getValue(soldFromInput).isEmpty() && getValue(soldToInput).isEmpty();
    }

    private void waitForNewRows(WebElement oldRow) {
        wait.until(ExpectedConditions.stalenessOf(oldRow));
        waitUntilLoaded();
    }

    private void chooseDate(By input, String date) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                waitForVisible(input), date);
    }

    private WebElement findHeading(String column) {
        return driver.findElements(headings).get(getColumns().indexOf(column));
    }

    private String getValue(By input) {
        return waitForVisible(input).getDomProperty("value");
    }

    private List<String> getTexts(By locator) {
        return driver.findElements(locator).stream().map(element -> element.getText().trim()).toList();
    }
}
