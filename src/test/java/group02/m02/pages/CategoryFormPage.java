package group02.m02.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Add and Edit Category page. */
public class CategoryFormPage extends BasePage {
    private final By name = By.cssSelector("#name, input[name='name'], form input[type='text']");
    private final By parent = By.cssSelector("#parentId, select[name='parentId'], form select");
    private final By breadcrumb = By.cssSelector(".breadcrumb a");

    public CategoryFormPage(WebDriver driver) {
        super(driver);
    }

    public void openAdd() {
        open("/admin/categories/add");
        visible(name);
    }

    public void openEdit(int id) {
        open("/admin/categories/edit/" + id);
        // wait until the saved name has loaded, or it would overwrite what we type
        wait.until(d -> !visible(name).getAttribute("value").isEmpty());
    }

    public void enterName(String value) {
        type(name, value);
    }

    public void chooseParent(String text) {
        wait.until(d -> parentOptions().contains(text));
        new Select(driver.findElement(parent)).selectByVisibleText(text);
    }

    public List<String> parentOptions() {
        return new Select(visible(parent)).getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    public String nameMaxLength() {
        return visible(name).getAttribute("maxlength");
    }

    public boolean hasNameAndParent() {
        return isShown(name) && isShown(parent);
    }

    public boolean hasButton(String text) {
        return isShown(button(text));
    }

    public boolean breadcrumbToCategories() {
        return driver.findElements(breadcrumb).stream().anyMatch(a -> a.getText().trim().equals("Categories"));
    }

    public void save() {
        click(button("Save"));
    }

    public void cancel() {
        click(button("Cancel"));
    }

    public void backToCategories() {
        click(button("Back to Categories"));
    }
}
