package group02.m05.pages;

import group02.m05.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public final class AdminLoginPage {
    private final WebDriver driver;

    public AdminLoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void loginAsAdmin() {
        driver.get(TestConfig.baseUrl() + "/admin/login");
        driver.findElement(By.id("username")).sendKeys(TestConfig.adminUsername());
        driver.findElement(By.id("password")).sendKeys(TestConfig.adminPassword());
        driver.findElement(By.xpath("//button[normalize-space(.)='Login']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(d -> d.getCurrentUrl().contains("/admin/dashboard"));
    }
}
