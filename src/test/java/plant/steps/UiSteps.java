package plant.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import plant.Config;
import plant.TestContext;
import plant.pages.LoginPage;
import plant.pages.PlantFormPage;
import plant.pages.PlantListPage;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UiSteps {

    private final TestContext context;

    public UiSteps(TestContext context) {
        this.context = context;
    }

    @When("the admin logs in to the Admin App")
    public void login() {
        LoginPage loginPage = new LoginPage(context.driver);
        loginPage.open();
        loginPage.login(Config.adminUsername(), Config.adminPassword());
    }

    @When("the admin opens the plant list")
    public void openList() {
        new PlantListPage(context.driver).open();
    }

    @When("the admin searches the list for {string}")
    public void search(String text) {
        new PlantListPage(context.driver).search(text);
    }

    @When("the admin filters the list by {string}")
    public void filter(String category) {
        new PlantListPage(context.driver).filterByCategory(category);
    }

    @When("the admin opens the add plant page")
    public void openAdd() {
        new PlantFormPage(context.driver).openAdd();
    }

    @When("the admin saves a plant named {string} in {string} at price {string} with quantity {string}")
    public void savePlant(String name, String category, String price, String quantity) {
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill(name, category, price, quantity);
        form.save();
    }

    @When("the admin saves the add form without entering anything")
    public void saveEmpty() {
        PlantFormPage form = new PlantFormPage(context.driver);
        form.clearAll();
        form.save();
    }

    @When("the admin changes the price of {string} to {string}")
    public void changePrice(String name, String price) {
        PlantListPage list = new PlantListPage(context.driver);
        list.edit(name);
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill(name, "Succulents", price, "10");
        form.save();
    }

    @When("the admin deletes {string} from the list")
    public void deleteFromList(String name) {
        new PlantListPage(context.driver).delete(name);
    }

    @Then("the prices are shown with two decimals")
    public void twoDecimals() {
        String text = new PlantListPage(context.driver).pageText();
        assertTrue(text.contains("12.50"), "Expected 12.50 on the list");
        assertTrue(text.contains("5.00"), "Expected 5.00 on the list");
        assertTrue(text.contains("20.00"), "Expected 20.00 on the list");
    }

    @Then("the list shows the plants in this order:")
    public void order(DataTable table) {
        assertEquals(table.asList(), new PlantListPage(context.driver).plantNames());
    }

    @Then("the page shows {string}")
    public void pageShows(String message) {
        WebDriverWait wait = new WebDriverWait(context.driver, Duration.ofSeconds(8));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), message));
    }

    @Then("the list includes {string}")
    public void includes(String name) {
        assertTrue(new PlantListPage(context.driver).plantNames().contains(name));
    }

    @Then("the list does not include {string}")
    public void excludes(String name) {
        assertFalse(new PlantListPage(context.driver).plantNames().contains(name));
    }

    @Then("{string} shows a Low badge")
    public void lowBadge(String name) {
        assertTrue(new PlantListPage(context.driver).rowText(name).contains("Low"));
    }

    @Then("{string} does not show a Low badge")
    public void noLowBadge(String name) {
        assertFalse(new PlantListPage(context.driver).rowText(name).contains("Low"));
    }

    @Then("the category dropdown lists sub-categories only")
    public void dropdown() {
        List<String> options = new PlantFormPage(context.driver).categoryOptions();
        assertTrue(options.contains("Succulents"));
        assertTrue(options.contains("Herbs"));
        assertFalse(options.contains("Indoor"));
    }
}
