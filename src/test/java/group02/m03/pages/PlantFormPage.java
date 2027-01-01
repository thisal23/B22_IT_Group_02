package group02.m03.pages;

import group02.m03.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class PlantFormPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PlantFormPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(8));
    }

    public void openAdd() {
        driver.get(TestConfig.baseUrl() + "/admin/plants/add");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Add Plant')]")));
    }

    public void openEdit(String id) {
        driver.get(TestConfig.baseUrl() + "/admin/plants/edit/" + id);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Plant not found')]")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//label[contains(.,'Plant Name')]"))));
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1|//h2"))).getText().trim();
    }

    public List<String> labels() {
        List<String> labels = new ArrayList<>();
        for (WebElement label : driver.findElements(By.tagName("label"))) {
            labels.add(label.getText().trim());
        }
        return labels;
    }

    public String fieldType(String label) {
        return control(label).getAttribute("type");
    }

    public String fieldValue(String label) {
        return control(label).getAttribute("value");
    }

    public List<String> categoryOptions() {
        List<String> options = new ArrayList<>();
        for (WebElement option : categorySelect().getOptions()) {
            options.add(option.getText().trim());
        }
        return options;
    }

    public List<String> categoryGroups() {
        List<String> groups = new ArrayList<>();
        for (WebElement group : driver.findElements(By.cssSelector("select optgroup"))) {
            groups.add(group.getAttribute("label") == null ? "" : group.getAttribute("label").trim());
        }
        return groups;
    }

    public void fill(String name, String category, String price, String quantity) {
        setField("Plant Name", name);
        if (category != null && !category.isBlank()) {
            categorySelect().selectByVisibleText(category);
        }
        setField("Price", price);
        setField("Quantity", quantity);
    }

    public void setPrice(String price) {
        setField("Price", price);
    }

    public void setQuantity(String quantity) {
        setField("Quantity", quantity);
    }

    public void save() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Save']"))).click();
    }

    public void cancel() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[normalize-space()='Cancel'] | //button[normalize-space()='Cancel']"))).click();
    }

    public void clickBreadcrumb() {
        List<WebElement> crumbs = driver.findElements(By.xpath(
                "//*[contains(@class,'breadcrumb') or @aria-label='Breadcrumb']//a[normalize-space()='Plants']"));
        if (!crumbs.isEmpty()) {
            crumbs.get(0).click();
            return;
        }
        driver.findElement(By.xpath("(//a[normalize-space()='Plants'])[1]")).click();
    }

    public void clickCategoriesLink() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(.,'Categories')]"))).click();
    }

    public void clickBackToPlants() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[normalize-space()='Back to Plants'] | //button[normalize-space()='Back to Plants']"))).click();
    }

    public boolean formVisible() {
        return driver.findElements(By.xpath("//label[contains(.,'Plant Name')]")).stream()
                .anyMatch(org.openqa.selenium.WebElement::isDisplayed);
    }

    public String pageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public String url() {
        return driver.getCurrentUrl();
    }

    /** Waits for the text to appear, then returns the page text; the caller's assertion reports a missing text. */
    public String waitForText(String expected) {
        try {
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), expected));
        } catch (org.openqa.selenium.TimeoutException ignored) {
            // the caller asserts on the returned text, so a missing message is a failed check, not a crash
        }
        return pageText();
    }

    private void setField(String label, String value) {
        WebElement field = control(label);
        field.clear();
        if (value != null && !value.isEmpty()) {
            field.sendKeys(value);
        }
    }

    private Select categorySelect() {
        WebElement select = control("Category");
        return new Select(select);
    }

    private WebElement control(String label) {
        List<WebElement> labels = driver.findElements(By.xpath("//label[contains(normalize-space(),'" + label + "')]"));
        if (!labels.isEmpty()) {
            String id = labels.get(0).getAttribute("for");
            if (id != null && !id.isBlank()) {
                return driver.findElement(By.id(id));
            }
            List<WebElement> nested = labels.get(0).findElements(By.xpath(".//input | .//select | .//textarea"));
            if (!nested.isEmpty()) {
                return nested.get(0);
            }
            return labels.get(0).findElement(By.xpath("following::input[1] | following::select[1]"));
        }
        throw new IllegalStateException("Field not found: " + label);
    }
}
