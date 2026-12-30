package plant.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import plant.Config;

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
        driver.get(Config.baseUrl() + "/admin/plants/add");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
    }

    public void fill(String name, String category, String price, String quantity) {
        type(By.name("name"), name);
        if (category != null && !category.isBlank()) {
            new Select(driver.findElement(By.name("categoryId"))).selectByVisibleText(category);
        }
        type(By.name("price"), price);
        type(By.name("quantity"), quantity);
    }

    public void clearAll() {
        type(By.name("name"), "");
        type(By.name("price"), "");
        type(By.name("quantity"), "");
    }

    public void save() {
        driver.findElement(By.cssSelector("button[type='submit']")).click();
    }

    public List<String> categoryOptions() {
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("categoryId"))));
        List<String> options = new ArrayList<>();
        for (WebElement option : select.getOptions()) {
            options.add(option.getText().trim());
        }
        return options;
    }

    public String pageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    private void type(By locator, String value) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        field.clear();
        if (!value.isEmpty()) {
            field.sendKeys(value);
        }
    }
}
