package group02.m03.steps;

import group02.m03.Numbers;
import group02.m03.TestContext;
import group02.m03.api.PlantApi;
import group02.m03.api.PlantData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ApiSteps {

    private final TestContext context;
    private final PlantData data;
    private final PlantApi api = new PlantApi();

    public ApiSteps(TestContext context) {
        this.context = context;
        this.data = new PlantData(context);
    }

    @Given("an admin token")
    public void anAdminToken() {
        data.login();
    }

    @Given("the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist")
    public void standardCategories() {
        data.standardCategories();
    }

    @Given("only the main categories Indoor and Outdoor exist for this scenario")
    public void mainCategoriesOnly() {
        data.mainCategoriesOnly();
    }

    @Given("a plant {string} in {string} with price {string} and quantity {int}")
    public void aPlant(String name, String category, String price, int quantity) {
        data.addPlant(name, price, quantity, category);
    }

    @Given("{int} plants exist, including {string} priced at {string} with quantity {int}")
    public void manyPlants(int count, String named, String price, int quantity) {
        for (int i = 1; i < count; i++) {
            data.addPlant(String.format("Plant %02d", i), String.valueOf(10 + i), i, "Ferns");
        }
        data.addPlant(named, price, quantity, "Ferns");
    }

    @Given("{int} plants with different names, prices and quantities exist")
    public void differentPlants(int count) {
        String[] categories = {"Ferns", "Palms", "Desert"};
        for (int i = 1; i <= count; i++) {
            data.addPlant("Sort " + i, String.valueOf(i * 10), i, categories[i % categories.length]);
        }
    }

    @Given("the plant {string} has a sale")
    public void plantHasASale(String name) {
        data.addSale(name, 1);
    }

    @Given("the original values of {string} are remembered")
    public void rememberOriginal(String name) {
        data.rememberSnapshot(name);
    }

    @When("the admin creates a plant named {string} in {string} with price {string} and quantity {string}")
    public void createPlant(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin creates a plant with an empty name in {string} with price {string} and quantity {string}")
    public void createEmptyName(String category, String price, String quantity) {
        sendCreate("", data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin creates a plant named {string} in a different letter case in {string} with price {string} and quantity {string}")
    public void createDifferentCase(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name).toUpperCase(), data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin creates a plant named {string} with surrounding spaces in {string} with price {string} and quantity {string}")
    public void createTrimmed(String name, String category, String price, String quantity) {
        sendCreate("  " + data.plant(name) + "  ", data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin creates a plant named {string} in {string} with the price sent as text {string} and quantity {string}")
    public void createPriceAsText(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), price, Numbers.jsonValue(quantity));
    }

    @When("the admin creates a plant named {string} in {string} with price {string} and the quantity sent as text {string}")
    public void createQuantityAsText(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), Numbers.jsonValue(price), quantity);
    }

    @When("the admin creates a plant named {string} in {string} with no price and quantity {string}")
    public void createWithoutPrice(String name, String category, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), null, Numbers.jsonValue(quantity));
    }

    @When("the admin creates a plant named {string} in {string} with price {string} and no quantity")
    public void createWithoutQuantity(String name, String category, String price) {
        sendCreate(data.plant(name), data.categoryId(category), Numbers.jsonValue(price), null);
    }

    @When("the admin creates a plant named {string} with no category, price {string} and quantity {string}")
    public void createWithoutCategory(String name, String price, String quantity) {
        sendCreate(data.plant(name), null, Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin creates a plant named {string} with category id {string}, price {string} and quantity {string}")
    public void createWithCategoryId(String name, String categoryId, String price, String quantity) {
        sendCreate(data.plant(name), Numbers.jsonValue(categoryId), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin creates a plant named {string} in the main category {string} with price {string} and quantity {string}")
    public void createInMainCategory(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin creates a plant with a name of {int} characters in {string} with price {string} and quantity {string}")
    public void createNameOfLength(int length, String category, String price, String quantity) {
        context.lastName = letters(length);
        sendCreate(context.lastName, data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin lists plants")
    public void listPlants() {
        context.response = api.list(context.token, null, null, null, null);
    }

    @When("the admin lists plants with search {string}")
    public void listSearch(String search) {
        String keyword = "zzz".equals(search) ? context.prefix + "zzz" : search;
        context.response = api.list(context.token, keyword, null, null, null);
    }

    @When("the admin lists plants in category {string}")
    public void listCategory(String category) {
        context.response = api.list(context.token, null, data.categoryId(category), null, null);
    }

    @When("the admin lists plants sorted by {string} {string}")
    public void listSorted(String sortBy, String sortDir) {
        context.response = api.list(context.token, null, null, sortBy, sortDir);
    }

    @When("the admin requests the plant list with query {string}")
    public void listRaw(String query) {
        context.response = api.listRaw(context.token, query);
    }

    @When("the admin reads the plant {string}")
    public void readPlant(String name) {
        context.response = api.getPlant(context.token, data.plantId(name));
    }

    @When("the admin reads plant id {int}")
    public void readPlantId(int id) {
        context.response = api.getPlant(context.token, id);
    }

    @When("the admin updates {string} to name {string} price {string} quantity {string} in {string}")
    public void updatePlant(String currentName, String newName, String price, String quantity, String category) {
        sendUpdate(data.plantId(currentName), data.plant(newName), data.categoryId(category),
                Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin updates {string} using the lower-case name of {string} with price {string} quantity {string} in {string}")
    public void updateToOtherName(String currentName, String otherName, String price, String quantity, String category) {
        sendUpdate(data.plantId(currentName), data.plant(otherName).toLowerCase(), data.categoryId(category),
                Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin updates {string} with price {string} quantity {string} in the main category {string}")
    public void updateMainCategory(String currentName, String price, String quantity, String category) {
        sendUpdate(data.plantId(currentName), data.plant(currentName), data.categoryId(category),
                Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin updates plant id {int} with name {string} price {string} quantity {string} in {string}")
    public void updateMissing(int id, String name, String price, String quantity, String category) {
        sendUpdate(id, data.plant(name), data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    @When("the admin deletes the plant {string}")
    public void deletePlant(String name) {
        context.response = api.deletePlant(context.token, data.plantId(name));
    }

    @Then("the response status is {int}")
    public void responseStatus(int status) {
        assertEquals(status, context.response.statusCode(), context.response.asString());
    }

    @Then("the message is {string}")
    public void messageIs(String message) {
        assertEquals(message, context.response.path("message"));
    }

    @Then("the error on {string} is {string}")
    public void fieldError(String field, String expected) {
        assertEquals(expected, context.response.path("errors." + field));
    }

    @Then("the saved price is {string}")
    public void savedPrice(String expected) {
        assertEquals(expected, Numbers.money(context.response.path("data.price")));
    }

    @Then("the saved name has no extra spaces")
    public void savedNameTrimmed() {
        assertEquals(context.lastName, context.response.path("data.name"));
    }

    @Then("the saved name is the name just sent")
    public void savedNameJustSent() {
        assertEquals(context.lastName, context.response.path("data.name"));
    }

    @Then("the plant can be read back with price {string} and quantity {int}")
    public void readBack(String price, int quantity) {
        int id = ((Number) context.response.path("data.id")).intValue();
        String name = context.response.path("data.name");
        Response again = api.getPlant(context.token, id);
        assertEquals(200, again.statusCode());
        assertEquals(name, again.path("data.name"));
        assertEquals(price, Numbers.money(again.path("data.price")));
        assertEquals(quantity, ((Number) again.path("data.quantity")).intValue());
    }

    @Then("the list page has {int} plants")
    public void listSize(int size) {
        assertEquals(size, rows().size());
    }

    @Then("the list is sorted by name ascending")
    public void sortedByName() {
        assertSorted("name", "asc");
    }

    @Then("the list is sorted by {string} {string}")
    public void sortedBy(String field, String direction) {
        assertSorted(field, direction);
    }

    @Then("the list prices have two decimal places")
    public void twoDecimals() {
        for (Map<String, Object> row : rows()) {
            String money = Numbers.money(row.get("price"));
            assertTrue(money.matches("\\d+\\.\\d{2}"), money);
        }
    }

    @Then("each listed plant has a name, category, price and quantity")
    public void listFields() {
        for (Map<String, Object> row : rows()) {
            assertTrue(row.get("name") != null);
            assertTrue(row.get("categoryName") != null);
            assertTrue(row.get("price") != null);
            assertTrue(row.get("quantity") != null);
        }
    }

    @Then("the list contains {string}")
    public void listContains(String name) {
        assertTrue(names().contains(data.plant(name)), names().toString());
    }

    @Then("the list contains only {string}")
    public void listContainsOnly(String name) {
        assertEquals(List.of(data.plant(name)), names());
    }

    @Then("every listed plant is in {string}")
    public void everyPlantInCategory(String category) {
        for (Map<String, Object> row : rows()) {
            assertEquals(data.category(category), String.valueOf(row.get("categoryName")));
        }
    }

    @Then("every listed plant is under {string}")
    public void everyPlantUnderMain(String category) {
        for (Map<String, Object> row : rows()) {
            assertEquals(data.category(category), String.valueOf(row.get("parentCategoryName")));
        }
    }

    @Then("the list is empty")
    public void listEmpty() {
        assertTrue(rows().isEmpty(), context.response.asString());
    }

    @Then("the plant record has a name, category, price and quantity")
    public void onePlantFields() {
        assertTrue(context.response.path("data.name") != null);
        assertTrue(context.response.path("data.categoryName") != null);
        assertTrue(context.response.path("data.price") != null);
        assertTrue(context.response.path("data.quantity") != null);
    }

    @Then("the plant {string} is unchanged")
    public void plantUnchanged(String name) {
        Response again = api.getPlant(context.token, data.plantId(name));
        assertEquals(context.snapshot.get("name"), again.path("data.name"));
        assertEquals(context.snapshot.get("price"), Numbers.money(again.path("data.price")));
        assertEquals(context.snapshot.get("quantity"), ((Number) again.path("data.quantity")).intValue());
        assertEquals(context.snapshot.get("categoryId"), ((Number) again.path("data.categoryId")).intValue());
    }

    private void sendCreate(String name, Object categoryId, Object price, Object quantity) {
        context.lastName = name == null ? null : name.trim();
        keep(api.postPlant(context.token, body(name, categoryId, price, quantity)));
    }

    private void sendUpdate(int id, String name, Object categoryId, Object price, Object quantity) {
        context.lastName = name.trim();
        keep(api.putPlant(context.token, id, body(name, categoryId, price, quantity)));
    }

    private Map<String, Object> body(String name, Object categoryId, Object price, Object quantity) {
        Map<String, Object> body = new LinkedHashMap<>();
        if (name != null) {
            body.put("name", name);
        }
        if (categoryId != null) {
            body.put("categoryId", categoryId);
        }
        if (price != null) {
            body.put("price", price);
        }
        if (quantity != null) {
            body.put("quantity", quantity);
        }
        return body;
    }

    private void keep(Response response) {
        context.response = response;
        int status = response.statusCode();
        if (status != 200 && status != 201) {
            return;
        }
        if (!(response.path("data.id") instanceof Number id) || response.path("data.name") == null) {
            return;
        }
        int plantId = id.intValue();
        String name = response.path("data.name");
        context.plants.entrySet().removeIf(entry -> entry.getValue() == plantId);
        context.trackPlant(plantId, name);
    }

    private List<Map<String, Object>> rows() {
        List<Map<String, Object>> rows = context.response.path("data.content");
        if (rows == null) {
            return List.of();
        }
        return rows;
    }

    private List<String> names() {
        return rows().stream().map(row -> String.valueOf(row.get("name"))).toList();
    }

    private void assertSorted(String field, String direction) {
        List<Map<String, Object>> rows = rows();
        for (int i = 1; i < rows.size(); i++) {
            int compared = compare(rows.get(i - 1), rows.get(i), field);
            if ("desc".equals(direction)) {
                compared = -compared;
            }
            if (compared > 0) {
                throw new AssertionError("List is not sorted by " + field + " " + direction);
            }
            if (compared == 0 && idOf(rows.get(i - 1)) > idOf(rows.get(i))) {
                throw new AssertionError("Equal " + field + " values are not ordered by id");
            }
        }
    }

    private int compare(Map<String, Object> left, Map<String, Object> right, String field) {
        if ("name".equals(field)) {
            return String.valueOf(left.get("name")).compareToIgnoreCase(String.valueOf(right.get("name")));
        }
        if ("price".equals(field)) {
            return Double.compare(Double.parseDouble(left.get("price").toString()), Double.parseDouble(right.get("price").toString()));
        }
        return Integer.compare(((Number) left.get("quantity")).intValue(), ((Number) right.get("quantity")).intValue());
    }

    private int idOf(Map<String, Object> row) {
        return ((Number) row.get("id")).intValue();
    }

    private String letters(int length) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < length; i++) {
            name.append((char) ('a' + random.nextInt(26)));
        }
        return name.toString();
    }
}
