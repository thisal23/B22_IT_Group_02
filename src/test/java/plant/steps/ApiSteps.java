package plant.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import plant.TestContext;
import plant.api.PlantApi;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ApiSteps {

    private final TestContext context;
    private final PlantApi api = new PlantApi();

    public ApiSteps(TestContext context) {
        this.context = context;
    }

    @Given("an admin token")
    public void adminToken() {
        context.token = api.login();
        api.ensureCategories(context.token);
    }

    @Given("the sample plants are in place:")
    public void samplePlants(DataTable table) {
        requireToken();
        api.keepOnly(context.token, table.asMaps());
    }

    @Given("there are no plants")
    public void noPlants() {
        requireToken();
        api.deleteAllPlants(context.token);
    }

    @Given("no plant named {string} exists")
    public void noPlantNamed(String name) {
        requireToken();
        api.deleteByName(context.token, name);
    }

    @Given("the plant {string} has a sale")
    public void plantHasASale(String name) {
        requireToken();
        api.giveSale(context.token, name);
    }

    @Given("a plant named {string} exists in {string} with price {string} and quantity {int}")
    public void plantExists(String name, String category, String price, int quantity) {
        requireToken();
        api.deleteByName(context.token, name);
        api.add(context.token, name, category, price, Integer.toString(quantity)).then().statusCode(201);
    }

    @When("the admin requests the plant list")
    public void requestList() {
        context.response = api.list(context.token, null, null, null, null);
    }

    @When("the admin requests the plant list sorted by price descending")
    public void requestSorted() {
        context.response = api.list(context.token, null, null, "price", "desc");
    }

    @When("the admin searches plants for {string}")
    public void search(String text) {
        context.response = api.list(context.token, text, null, null, null);
    }

    @When("the admin filters plants by the category {string}")
    public void filter(String category) {
        int categoryId = api.categoryIdByName(context.token, category);
        context.response = api.list(context.token, null, categoryId, null, null);
    }

    @When("the admin adds a plant named {string} in {string} at price {string} with quantity {string}")
    public void add(String name, String category, String price, String quantity) {
        context.response = api.add(context.token, name, category, price, quantity);
    }

    @When("the admin updates {string} to quantity {int}")
    public void update(String name, int quantity) {
        context.response = api.updateQuantity(context.token, name, quantity);
    }

    @When("the admin deletes {string}")
    public void delete(String name) {
        context.response = api.delete(context.token, name);
    }

    @When("the admin requests plant id {int}")
    public void getMissing(int id) {
        context.response = api.getById(context.token, id);
    }

    @Then("the response status is {int}")
    public void status(int code) {
        context.response.then().statusCode(code);
    }

    @Then("the response message is {string}")
    public void message(String expected) {
        assertEquals(expected, context.response.path("message"));
    }

    @Then("the plant names in order are:")
    public void namesInOrder(DataTable table) {
        List<String> actual = context.response.path("data.content.name");
        assertEquals(table.asList(), actual);
    }

    @Then("the field {string} has the error {string}")
    public void fieldError(String field, String expected) {
        Map<String, String> errors = context.response.path("errors");
        assertEquals("Validation failed", context.response.path("message"));
        assertEquals(expected, errors.get(field));
    }

    @Then("the saved plant is low stock with price {string} and quantity {int}")
    public void savedLowStock(String price, int quantity) {
        Number actualPrice = context.response.path("data.price");
        Number actualQuantity = context.response.path("data.quantity");
        assertEquals(0, new BigDecimal(price).compareTo(new BigDecimal(actualPrice.toString())));
        assertEquals(quantity, actualQuantity.intValue());
        assertEquals(true, context.response.path("data.lowStock"));
    }

    @Then("the saved plant name is {string}")
    public void savedName(String name) {
        assertEquals(name, context.response.path("data.name"));
    }

    private void requireToken() {
        if (context.token == null) {
            adminToken();
        }
    }
}
