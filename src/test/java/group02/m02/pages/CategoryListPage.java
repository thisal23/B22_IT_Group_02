package group02.m02.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** All locators for the category list. If the app's HTML differs, fix them HERE only. */
public class CategoryListPage extends BasePage {
    private final By table = By.cssSelector("table");
    private final By rows = By.cssSelector("table tbody tr");
    private final By headers = By.cssSelector("table thead th");
    private final By searchBox = By.cssSelector("input[type='search'], input[name='search'], #search, input[type='text']");
    private final By parentFilter = By.cssSelector("select");
    private final By dialog = By.cssSelector(".modal.show, dialog[open]");
    private final By summary = By.xpath("//*[starts-with(normalize-space(text()),'Showing')]");

    public CategoryListPage(WebDriver driver) {
        super(driver);
    }

    public void openList(String query) {
        open("/admin/categories" + query);
        visible(button("Add Category"));
    }

    /** Text of one column: 0 = ID, 1 = Name, 2 = Parent. */
    public List<String> column(int index) {
        return driver.findElements(rows).stream()
                .map(r -> r.findElements(By.tagName("td")))
                .filter(cells -> cells.size() > index)
                .map(cells -> cells.get(index).getText().trim())
                .toList();
    }

    public List<String> headings() {
        return driver.findElements(headers).stream().map(h -> h.getText().replaceAll("[^A-Za-z]", "")).toList();
    }

    public void clickHeading(String name) {
        visible(table);
        for (WebElement h : driver.findElements(headers)) {
            if (h.getText().startsWith(name)) {
                List<WebElement> inner = h.findElements(By.cssSelector("a, button"));
                scrollAndClick(inner.isEmpty() ? h : inner.get(0));
                return;
            }
        }
        throw new NoSuchElementException("No column heading " + name);
    }

    public void search(String term) {
        type(searchBox, term);
        click(button("Search"));
    }

    public void searchWithEnter(String term) {
        type(searchBox, term);
        visible(searchBox).sendKeys(Keys.ENTER);
    }

    public String searchValue() {
        return visible(searchBox).getAttribute("value");
    }

    public void filterByParent(String name) {
        wait.until(d -> new Select(d.findElement(parentFilter)).getOptions().stream()
                .anyMatch(o -> o.getText().trim().equals(name)));
        new Select(driver.findElement(parentFilter)).selectByVisibleText(name);
    }

    public String selectedFilter() {
        return new Select(visible(parentFilter)).getFirstSelectedOption().getText().trim();
    }

    public List<String> filterOptions() {
        return new Select(visible(parentFilter)).getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    public void reset() {
        click(button("Reset"));
    }

    public void next() {
        click(button("Next"));
    }

    public boolean pagingShown() {
        return isShown(button("Next"));
    }

    public String summary() {
        return visible(summary).getText().trim();
    }

    private By inRow(String name, String action) {
        return By.xpath("//table/tbody/tr[td[2][normalize-space()='" + name + "']]"
                + "//*[self::a or self::button][normalize-space()='" + action + "' or @title='" + action
                + "' or @aria-label='" + action + "']");
    }

    public void edit(String name) {
        click(inRow(name, "Edit"));
    }

    public void delete(String name) {
        click(inRow(name, "Delete"));
        visible(dialog);
    }

    public String dialogText() {
        return visible(dialog).getText();
    }

    public void answerDialog(String button) {
        // Only inside the dialog. (The page body gets class "modal-open", so never match "modal" loosely.)
        click(By.xpath("//*[@data-testid='confirm-dialog' or self::dialog]//button[normalize-space()='" + button + "']"));
        wait.until(d -> !isShown(dialog));
    }
}
