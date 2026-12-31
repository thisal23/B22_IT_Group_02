package group02.m06.steps;

import group02.m06.support.Apis;
import group02.m06.support.M06Context;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

/** M06-API-01 to M06-API-09: the Guest catalog endpoints. */
public class CatalogApiSteps {

    private final M06Context ctx;
    private final Apis apis;
    private String lastSearch;

    public CatalogApiSteps(M06Context ctx, Apis apis) {
        this.ctx = ctx;
        this.apis = apis;
    }

    // ---------- When (Act) ----------

    @When("a Guest requests the plant list with only this test's search code")
    public void listWithCode() {
        ctx.response = apis.catalog.plants(Map.of("search", ctx.data.code()));
    }

    @When("a Guest searches the plant list for {string}")
    public void search(String text) {
        lastSearch = ctx.data.withCode(text);
        ctx.response = apis.catalog.plants(Map.of("search", lastSearch, "size", 100));
    }

    @When("a Guest filters the plant list by the category {string}")
    public void filter(String categoryPath) {
        ctx.response = apis.catalog.plants(Map.of("categoryId", ctx.data.categoryId(categoryPath), "size", 100));
    }

    @When("a Guest requests this test's plants sorted by {string} {string}")
    public void sorted(String sortBy, String sortDir) {
        ctx.response = apis.catalog.plants(Map.of("search", ctx.data.code(), "sortBy", sortBy, "sortDir", sortDir));
    }

    @When("a Guest requests the plant list with {string}")
    public void listWithQuery(String query) {
        Map<String, String> params = new HashMap<>();
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            params.put(kv[0], kv[1]);
        }
        ctx.response = apis.catalog.plants(params);
    }

    @When("a Guest requests the plant {string} by its ID")
    public void plantById(String name) {
        ctx.response = apis.catalog.plant(ctx.data.plantId(name));
    }

    @When("a Guest requests the plant with ID {int}")
    public void plantByRawId(int id) {
        ctx.response = apis.catalog.plant(id);
    }

    @When("a Guest requests the public category list")
    public void categories() {
        ctx.response = apis.catalog.categories();
    }

    // ---------- Then (Assert) ----------

    @Then("the response has {int} plants sorted by name from A to Z")
    public void sortedByName(int count) {
        List<String> names = names();
        assertThat(names, hasSize(count));
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertThat("order of names", names, equalTo(sorted));
        ctx.response.then().body("data.totalElements", equalTo(14)).body("data.size", equalTo(12));
    }

    @Then("every plant has a name, category path, price and stock label")
    public void everyPlantHasFields() {
        for (String field : List.of("name", "categoryPath", "price", "stockLabel")) {
            assertThat(field, ctx.response.jsonPath().getList("data.content." + field), everyItem(notNullValue()));
        }
    }

    @Then("the plant priced 12.5 is returned with the price {string}")
    public void priceTwoDecimals(String price) {
        BigDecimal returned = (BigDecimal) plant("Echeveria").get("price");
        assertThat(returned.toPlainString(), equalTo(price));
    }

    @Then("the stock shown for each plant is:")
    public void stockShown(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            Map<String, Object> plant = plant(row.get("name"));
            assertThat(row.get("name") + " stockLabel", plant.get("stockLabel"), equalTo(row.get("stockLabel")));
            String expected = row.get("availableQuantity");
            Object actual = plant.get("availableQuantity");
            if (expected == null) {
                assertThat(row.get("name") + " must not reveal its stock", actual, nullValue());
            } else {
                assertThat(row.get("name") + " availableQuantity", String.valueOf(actual), equalTo(expected));
            }
        }
    }

    @Then("the results include {string} but not {string}")
    public void includeButNot(String wanted, String unwanted) {
        List<String> names = ctx.response.jsonPath().getList("data.content.name");
        assertThat(names, hasItem(ctx.data.realPlantName(wanted)));
        assertThat(names, not(hasItem(ctx.data.realPlantName(unwanted))));
        // Other members' plants may also match, so every result must contain the search text.
        assertThat(names, everyItem(containsStringIgnoringCase(lastSearch)));
    }

    @Then("the plant names are exactly {string}")
    public void namesExactly(String expected) {
        assertThat(names(), containsInAnyOrder(split(expected).toArray()));
    }

    @Then("the plant names in order are {string}")
    public void namesInOrder(String expected) {
        assertThat(names(), equalTo(split(expected)));
    }

    @Then("the plant details are name {string}, category path {string}, price {string}, stock label {string} and available quantity {int}")
    public void plantDetails(String name, String path, String price, String label, int quantity) {
        JsonPath json = ctx.response.jsonPath();
        assertThat(json.getString("data.name"), equalTo(ctx.data.realPlantName(name)));
        String[] parts = path.split(">");
        String realPath = ctx.data.realCategoryName(parts[0].trim()) + " > " + ctx.data.realCategoryName(parts[1].trim());
        assertThat(json.getString("data.categoryPath"), equalTo(realPath));
        assertThat(((BigDecimal) json.get("data.price")).toPlainString(), equalTo(price));
        assertThat(json.getString("data.stockLabel"), equalTo(label));
        assertThat(json.getInt("data.availableQuantity"), equalTo(quantity));
    }

    @Then("{string} is listed with the sub-categories {string}")
    public void listedWithSubs(String main, String subs) {
        Map<String, Object> category = mainCategory(ctx.data.realCategoryName(main));
        assertThat("main category " + main, category, notNullValue());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> children = (List<Map<String, Object>>) category.get("subCategories");
        List<String> names = children.stream().map(c -> String.valueOf(c.get("name"))).toList();
        Object[] expected = Arrays.stream(subs.split(",")).map(s -> ctx.data.realCategoryName(s.trim())).toArray();
        assertThat(names, containsInAnyOrder(expected));
    }

    @Then("no sub-category is listed as a main category")
    public void noSubAsMain() {
        List<String> mains = ctx.response.jsonPath().getList("data.name");
        for (String sub : List.of("Ferns", "Palms", "Desert")) {
            assertThat(mains, not(hasItem(ctx.data.realCategoryName(sub))));
        }
    }

    // ---------- helpers ----------

    private static List<String> split(String list) {
        return Arrays.stream(list.split(",")).map(String::trim).toList();
    }

    private List<String> names() {
        List<String> real = ctx.response.jsonPath().getList("data.content.name");
        return real.stream().map(ctx.data::plainName).toList();
    }

    private Map<String, Object> plant(String plainName) {
        List<Map<String, Object>> content = ctx.response.jsonPath().getList("data.content");
        return content.stream()
                .filter(p -> ctx.data.realPlantName(plainName).equals(p.get("name")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Plant '" + plainName + "' is not in the response"));
    }

    private Map<String, Object> mainCategory(String realName) {
        List<Map<String, Object>> all = ctx.response.jsonPath().getList("data");
        return all.stream().filter(c -> realName.equals(c.get("name"))).findFirst().orElse(null);
    }
}
