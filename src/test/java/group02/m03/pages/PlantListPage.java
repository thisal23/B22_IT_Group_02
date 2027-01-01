package group02.m03.pages;

import group02.m03.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class PlantListPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PlantListPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(8));
    }

    public void open() {
        driver.get(TestConfig.baseUrl() + "/admin/plants");
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Add Plant')]")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'No plants found')]"))));
    }

    public void searchAndClick(String keyword) {
        WebElement box = searchBox();
        box.clear();
        box.sendKeys(keyword);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Search']"))).click();
        wait.until(ExpectedConditions.attributeToBe(searchBox(), "value", keyword));
    }

    public void searchAndEnter(String keyword) {
        WebElement box = searchBox();
        box.clear();
        box.sendKeys(keyword);
        box.sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.attributeToBe(searchBox(), "value", keyword));
    }

    public String searchValue() {
        return searchBox().getAttribute("value");
    }

    public void reset() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Reset']"))).click();
        wait.until(ExpectedConditions.attributeToBe(searchBox(), "value", ""));
    }

    public void filter(String optionText) {
        new Select(categoryFilter()).selectByVisibleText(optionText);
        wait.until(d -> new Select(categoryFilter()).getFirstSelectedOption().getText().equals(optionText));
    }

    public List<String> filterOptions() {
        List<String> options = new ArrayList<>();
        for (WebElement option : new Select(categoryFilter()).getOptions()) {
            options.add(option.getText().trim());
        }
        return options;
    }

    public String selectedFilter() {
        return new Select(categoryFilter()).getFirstSelectedOption().getText().trim();
    }

    public List<String> headers() {
        List<String> headers = new ArrayList<>();
        for (WebElement header : driver.findElements(By.cssSelector("table thead th"))) {
            headers.add(header.getText().trim());
        }
        return headers;
    }

    public int rowCount() {
        return driver.findElements(By.cssSelector("table tbody tr")).size();
    }

    public List<String> column(String header) {
        int index = columnIndex(header);
        List<String> values = new ArrayList<>();
        for (WebElement row : driver.findElements(By.cssSelector("table tbody tr"))) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() > index) {
                values.add(cells.get(index).getText().trim());
            }
        }
        return values;
    }

    public String rowText(String plantName) {
        return row(plantName).getText();
    }

    public String categoryCell(String plantName) {
        return row(plantName).findElements(By.tagName("td")).get(columnIndex("Category")).getText();
    }

    public String secondaryCategoryColor(String plantName) {
        WebElement cell = row(plantName).findElements(By.tagName("td")).get(columnIndex("Category"));
        List<WebElement> nested = cell.findElements(By.xpath(".//*"));
        if (nested.isEmpty()) {
            return "";
        }
        return nested.get(nested.size() - 1).getCssValue("color");
    }

    public boolean hasAction(String plantName, String action) {
        return !row(plantName).findElements(By.xpath(
                ".//a[normalize-space()='" + action + "'] | .//button[normalize-space()='" + action + "']")).isEmpty();
    }

    public boolean hasAddPlant() {
        return !driver.findElements(By.xpath(
                "//a[contains(normalize-space(),'Add Plant')] | //button[contains(normalize-space(),'Add Plant')]")).isEmpty();
    }

    public void clickHeader(String name) {
        header(name).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table")));
    }

    public String headerState(String name) {
        WebElement header = header(name);
        String aria = header.getAttribute("aria-sort");
        String css = header.getAttribute("class");
        return (aria == null ? "" : aria) + " " + (css == null ? "" : css) + " " + header.getText();
    }

    public void openPage(String pageNumber) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[normalize-space()='" + pageNumber + "'] | //button[normalize-space()='" + pageNumber + "']"))).click();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("page=" + pageNumber),
                ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "Showing " + startOf(pageNumber))));
    }

    public String summary() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("(//*[contains(text(),'Showing')])[1]"))).getText();
    }

    public String pageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public void startDelete(String plantName) {
        row(plantName).findElement(By.xpath(
                ".//a[normalize-space()='Delete'] | .//button[normalize-space()='Delete']")).click();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[role='dialog'], [role='alertdialog']")),
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(),'Are you sure you want to delete the plant')]"))));
    }

    public String confirmationText() {
        List<WebElement> dialogs = driver.findElements(By.cssSelector("[role='dialog'], [role='alertdialog']"));
        for (WebElement dialog : dialogs) {
            if (dialog.isDisplayed()) {
                return dialog.getText();
            }
        }
        return driver.findElement(By.xpath("//*[contains(text(),'Are you sure you want to delete the plant')]")).getText();
    }

    public void cancelDialog() {
        clickDialogButton("Cancel");
    }

    public void confirmDialog() {
        clickDialogButton("Delete");
    }

    public String url() {
        return driver.getCurrentUrl();
    }

    public void refresh() {
        driver.navigate().refresh();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table, body")));
    }

    public void back() {
        driver.navigate().back();
    }

    public void forward() {
        driver.navigate().forward();
    }

    private void clickDialogButton(String label) {
        List<WebElement> dialogs = driver.findElements(By.cssSelector("[role='dialog'], [role='alertdialog']"));
        for (WebElement dialog : dialogs) {
            if (dialog.isDisplayed()) {
                dialog.findElement(By.xpath(".//button[normalize-space()='" + label + "']")).click();
                return;
            }
        }
        List<WebElement> buttons = driver.findElements(By.xpath("//button[normalize-space()='" + label + "']"));
        WebElement last = null;
        for (WebElement button : buttons) {
            if (button.isDisplayed()) {
                last = button;
            }
        }
        if (last == null) {
            throw new IllegalStateException("Could not find the " + label + " button");
        }
        last.click();
    }

    private WebElement row(String plantName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tr[td[contains(.,'" + plantName + "')]]")));
    }

    private WebElement header(String name) {
        return wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//th[starts-with(normalize-space(),'" + name + "')]")));
    }

    private int columnIndex(String header) {
        List<WebElement> heads = driver.findElements(By.cssSelector("table thead th"));
        for (int i = 0; i < heads.size(); i++) {
            if (heads.get(i).getText().trim().startsWith(header)) {
                return i;
            }
        }
        throw new IllegalStateException("Column not found: " + header);
    }

    private WebElement searchBox() {
        if (!driver.findElements(By.id("search")).isEmpty()) {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("search")));
        }
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search' or @name='search' or contains(@placeholder,'Search') or contains(@aria-label,'Search')]")));
    }

    private WebElement categoryFilter() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("select")));
    }

    private String startOf(String pageNumber) {
        int page = Integer.parseInt(pageNumber);
        return String.valueOf(((page - 1) * 10) + 1);
    }
}
