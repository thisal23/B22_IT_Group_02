package group02.m01.pages;

import group02.m01.support.Config;
import org.openqa.selenium.*;
import group02.m01.support.UiActions;

public class AdminPlantsPage {
    private final WebDriver driver;
    public AdminPlantsPage(WebDriver driver) { this.driver = driver; }

    public void add(String name, String price, int quantity, String subCategory) {
        driver.get(Config.ADMIN_URL + "/plants/add");
        UiActions.type(driver,
                By.xpath("//label[contains(normalize-space(),'Plant Name')]/following::input[1]"), name);
        UiActions.selectByText(driver,
                By.xpath("//label[starts-with(normalize-space(),'Category')]/following::select[1]"), subCategory);
        UiActions.type(driver,
                By.xpath("//label[starts-with(normalize-space(),'Price')]/following::input[1]"), price);
        UiActions.type(driver,
                By.xpath("//label[starts-with(normalize-space(),'Quantity')]/following::input[1]"), String.valueOf(quantity));
        UiActions.click(driver, By.xpath("//form//button[normalize-space()='Save']"));
        UiActions.waitUntilSaved(driver, "plant " + name);
    }
}