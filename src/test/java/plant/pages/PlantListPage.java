package plant.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import plant.Config;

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
        driver.get(Config.baseUrl() + "/admin/plants");
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table")),
                ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "No plants found")));
    }

    public String pageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public List<String> plantNames() {
        List<String> names = new ArrayList<>();
        for (WebElement row : driver.findElements(By.cssSelector("table tbody tr"))) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (!cells.isEmpty()) {
                names.add(cells.get(0).getText().trim());
            }
        }
        return names;
    }

    public void search(String text) {
        WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("search")));
        box.clear();
        box.sendKeys(text);
        box.sendKeys(Keys.ENTER);
    }

    public void filterByCategory(String category) {
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("categoryId")));
        new Select(dropdown).selectByVisibleText(category);
    }

    public String rowText(String plantName) {
        return row(plantName).getText();
    }

    public void edit(String plantName) {
        row(plantName).findElement(By.linkText("Edit")).click();
    }

    public void delete(String plantName) {
        row(plantName).findElement(By.linkText("Delete")).click();
        driver.switchTo().alert().accept();
    }

    private WebElement row(String plantName) {
        return driver.findElement(By.xpath("//tr[td[normalize-space()='" + plantName + "']]"));
    }
}
