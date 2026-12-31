package group02.m06.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Admin App Sales list, /admin/sales. M06 checks how a Client purchase is shown there. */
public class AdminSalesPage extends BasePage {

    private final By search = By.cssSelector("[data-testid='sale-search']");
    private final By searchButton = By.cssSelector("[data-testid='sale-search-button']");
    private final By rows = By.cssSelector("#sales-body tr");

    public AdminSalesPage(WebDriver driver) {
        super(driver);
    }

    public record SaleRow(String plant, String quantity, String total, String customer, boolean clientCustomer) {
    }

    public AdminSalesPage open() {
        openPath("/admin/sales");
        visible(search);
        return this;
    }

    public void searchFor(String text) {
        visible(search).clear();
        driver.findElement(search).sendKeys(text);
        click(searchButton);
        wait.until(d -> d.findElements(rows).stream().allMatch(r -> plantCell(r).contains(text)));
    }

    public List<SaleRow> saleRows() {
        return driver.findElements(rows).stream()
                .filter(r -> !r.findElements(By.cssSelector(".sale-plant")).isEmpty())
                .map(r -> new SaleRow(
                        r.findElement(By.cssSelector(".sale-plant")).getText().trim(),
                        r.findElement(By.cssSelector(".sale-quantity")).getText().trim(),
                        r.findElement(By.cssSelector(".sale-total")).getText().trim(),
                        r.findElement(By.cssSelector(".sale-customer")).getText().trim(),
                        !r.findElements(By.cssSelector(".customer-client")).isEmpty()))
                .toList();
    }

    private static String plantCell(WebElement row) {
        List<WebElement> cell = row.findElements(By.cssSelector(".sale-plant"));
        return cell.isEmpty() ? "" : cell.get(0).getText();
    }
}
