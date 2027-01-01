package group02.m06.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Client App Plant Catalog, /client/plants (SRS 7.3). */
public class CatalogPage extends BasePage {

    private final By searchBox = By.id("search");
    private final By searchButton = By.cssSelector("[data-testid='catalog-search-button']");
    private final By categoryFilter = By.id("categoryId");
    private final By sortSelect = By.id("sort");
    private final By resetButton = By.id("reset-filters");
    private final By summary = By.id("list-summary");
    private final By grid = By.id("plant-grid");
    private final By gridItems = By.cssSelector("#plant-grid > *");
    private final By cards = By.cssSelector("#plant-grid .plant-card");
    private final By emptyMessage = By.cssSelector("[data-testid='catalog-empty']");
    private final By activePage = By.cssSelector("#pagination .page-item.active .page-link");

    public CatalogPage(WebDriver driver) {
        super(driver);
    }

    /** A plant card as the user sees it. */
    public record PlantCard(String name, String category, String price, String badge, String colour,
                            boolean buyEnabled) {
    }

    // ---------- user actions ----------

    public CatalogPage open() {
        openPath("/client/plants");
        waitUntilLoaded();
        return this;
    }

    public CatalogPage openWithQuery(String query) {
        openPath("/client/plants?" + query);
        waitUntilLoaded();
        return this;
    }

    public CatalogPage openWithSearch(String search) {
        return openWithQuery("search=" + URLEncoder.encode(search, StandardCharsets.UTF_8));
    }

    public void searchWithButton(String text) {
        typeSearch(text);
        reloadAfter(() -> click(searchButton));
    }

    public void searchWithEnter(String text) {
        typeSearch(text);
        reloadAfter(() -> driver.findElement(searchBox).sendKeys(Keys.ENTER));
    }

    public void chooseCategory(String group, String option) {
        WebElement choice = driver.findElement(categoryFilter)
                .findElement(By.xpath("./optgroup[@label='" + group + "']/option[normalize-space()='" + option + "']"));
        reloadAfter(() -> new Select(driver.findElement(categoryFilter)).selectByValue(choice.getAttribute("value")));
    }

    public void sortBy(String visibleText) {
        reloadAfter(() -> new Select(driver.findElement(sortSelect)).selectByVisibleText(visibleText));
    }

    public void reset() {
        reloadAfter(() -> click(resetButton));
    }

    public void goToPage(int page) {
        By button = By.cssSelector("#pagination button[aria-label='Page " + page + "']");
        reloadAfter(() -> click(button));
    }

    public void refresh() {
        driver.navigate().refresh();
        waitUntilLoaded();
    }

    public void pressBrowserBack() {
        driver.navigate().back();
        waitUntilLoaded();
    }

    public void openDetailsOf(String realName) {
        click(By.linkText(realName));
    }

    public void clickBuyOn(String realName) {
        click(By.cssSelector("button.btn-buy[aria-label='Buy " + realName + "']"));
    }

    // ---------- what the user reads ----------

    public List<String> plantNames() {
        return driver.findElements(By.cssSelector("#plant-grid .plant-name")).stream()
                .map(e -> e.getText().trim()).toList();
    }

    public List<PlantCard> plantCards() {
        return driver.findElements(cards).stream().map(CatalogPage::toCard).toList();
    }

    public PlantCard cardOf(String realName) {
        return plantCards().stream().filter(c -> c.name().equals(realName)).findFirst()
                .orElseThrow(() -> new IllegalStateException("No card for " + realName + " on this page"));
    }

    public String summaryText() {
        return driver.findElement(summary).getText().trim();
    }

    public String emptyMessageText() {
        List<WebElement> found = driver.findElements(emptyMessage);
        return found.isEmpty() ? null : found.get(0).getText().trim();
    }

    public String searchBoxText() {
        return driver.findElement(searchBox).getAttribute("value");
    }

    public String selectedCategory() {
        return new Select(driver.findElement(categoryFilter)).getFirstSelectedOption().getText().trim();
    }

    public String selectedSort() {
        return new Select(driver.findElement(sortSelect)).getFirstSelectedOption().getText().trim();
    }

    public String firstCategoryOption() {
        return driver.findElement(categoryFilter).findElement(By.tagName("option")).getText().trim();
    }

    /** Group label to the option texts under it, in the order shown. */
    public Map<String, List<String>> categoryGroups() {
        Map<String, List<String>> groups = new LinkedHashMap<>();
        for (WebElement group : driver.findElement(categoryFilter).findElements(By.tagName("optgroup"))) {
            groups.put(group.getAttribute("label"),
                    group.findElements(By.tagName("option")).stream().map(o -> o.getText().trim()).toList());
        }
        return groups;
    }

    public int currentPageNumber() {
        List<WebElement> active = driver.findElements(activePage);
        return active.isEmpty() ? 1 : Integer.parseInt(active.get(0).getText().trim());
    }

    // ---------- waits ----------

    /** The list has loaded when the summary or the "No plants found" text is there. */
    public void waitUntilLoaded() {
        wait.until(d -> !d.findElement(summary).getText().isBlank() || !d.findElements(emptyMessage).isEmpty()
                || !d.findElements(By.cssSelector("#page-alert .alert")).isEmpty());
    }

    /** Every reload rebuilds the grid, so the old first item going stale means new results are in. */
    private void reloadAfter(Runnable action) {
        WebElement first = driver.findElements(gridItems).isEmpty() ? null : driver.findElement(gridItems);
        action.run();
        if (first != null) {
            wait.until(ExpectedConditions.stalenessOf(first));
        }
        wait.until(ExpectedConditions.presenceOfElementLocated(grid));
        waitUntilLoaded();
    }

    private void typeSearch(String text) {
        WebElement box = clickable(searchBox);
        box.clear();
        box.sendKeys(text);
    }

    private static PlantCard toCard(WebElement card) {
        WebElement badge = card.findElement(By.cssSelector(".stock-badge"));
        return new PlantCard(
                card.findElement(By.cssSelector(".plant-name")).getText().trim(),
                card.findElement(By.cssSelector(".plant-category")).getText().trim(),
                card.findElement(By.cssSelector(".plant-price")).getText().trim(),
                badge.getText().trim(),
                colourOf(badge),
                card.findElement(By.cssSelector(".btn-buy")).isEnabled());
    }
}
