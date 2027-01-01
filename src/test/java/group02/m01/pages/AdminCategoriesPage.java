package group02.m01.pages;

import group02.m01.support.Config;
import org.openqa.selenium.*;
import group02.m01.support.UiActions;

public class AdminCategoriesPage {
    private final WebDriver driver;
    public AdminCategoriesPage(WebDriver driver) { this.driver = driver; }

    public void add(String name, String parentName) {      // parentName = null for a main category
        driver.get(Config.ADMIN_URL + "/categories/add");
        UiActions.type(driver,
                By.xpath("//label[contains(normalize-space(),'Category Name')]/following::input[1]"), name);
        if (parentName != null) {
            UiActions.selectByText(driver,
                    By.xpath("//label[contains(normalize-space(),'Parent Category')]/following::select[1]"), parentName);
        }
        UiActions.click(driver, By.xpath("//form//button[normalize-space()='Save']"));
        UiActions.waitUntilSaved(driver, "category " + name);
    }
}