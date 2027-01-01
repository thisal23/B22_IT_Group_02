package group02.m02.steps;

import group02.m02.api.CategoryApi;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ApiSteps {
    private final M02Context ctx;
    private String sentName;

    public ApiSteps(M02Context ctx) {
        this.ctx = ctx;
    }

    private static Map<String, Object> query(int size, String sortBy, String sortDir) {
        return new HashMap<>(Map.of("page", 1, "size", size, "sortBy", sortBy, "sortDir", sortDir));
    }

    private void create(String name, Integer parentId) {
        sentName = name;
        ctx.response = ctx.api.create(ctx.token, name, parentId);
        ctx.track(ctx.response);
    }

    @Given("the admin is authenticated")
    public void adminAuth() {
        ctx.token = ctx.admin();
    }

    @Given("a client is authenticated")
    public void clientAuth() {
        ctx.token = ctx.api.clientToken();
    }

    @Given("no token is used")
    public void noToken() {
        ctx.token = null;
    }

    @When("the category list is requested")
    public void list() {
        ctx.response = ctx.api.list(ctx.token, query(10, "id", "asc"));
    }

    @When("a main category with a new name is created")
    public void createMain() {
        create(M02Context.unique(7), null);
    }

    @When("a sub-category with a new name is created under {word}")
    public void createSub(String parent) {
        create(M02Context.unique(7), ctx.cat(parent).id());
    }

    @When("a category with a new {int} character name is created")
    public void createLength(int length) {
        create(M02Context.unique(length), null);
    }

    @When("a category named {string} is created")
    public void createExact(String name) {
        create(name.equals("[empty]") ? "" : name.equals("[spaces]") ? "   " : name, null);
    }

    @When("a category with a new name surrounded by spaces is created")
    public void createPadded() {
        String name = M02Context.unique(6);
        create("  " + name + "  ", null);
        sentName = name;
    }

    @When("the name of {word} is created again in different letter case under {word}")
    public void duplicate(String alias, String parent) {
        create(ctx.cat(alias).name().toUpperCase(), ctx.cat(parent).id());
    }

    @When("a category is created with parent id {int}")
    public void createBadParent(int parentId) {
        create(M02Context.unique(8), parentId);
    }

    @When("the list is searched for part of the name of {word} in {word} case")
    public void search(String alias, String letterCase) {
        String term = ctx.cat(alias).name().substring(1);
        term = letterCase.equals("upper") ? term.toUpperCase() : term.toLowerCase();
        Map<String, Object> q = query(100, "id", "asc");
        q.put("search", term);
        ctx.response = ctx.api.list(ctx.token, q);
    }

    @When("the list is filtered by parent {word}")
    public void filter(String parent) {
        Map<String, Object> q = query(100, "id", "asc");
        q.put("parentId", ctx.cat(parent).id());
        ctx.response = ctx.api.list(ctx.token, q);
    }

    @When("the list is sorted by {word} {word}")
    public void sort(String field, String direction) {
        ctx.response = ctx.api.list(ctx.token, query(100, field, direction));
    }

    @When("{word} is renamed to a new name")
    public void rename(String alias) {
        ctx.response = ctx.api.update(ctx.token, ctx.cat(alias).id(), M02Context.unique(9), null);
    }

    @When("{word} is moved under {word}")
    public void move(String alias, String parent) {
        M02Context.Cat c = ctx.cat(alias);
        ctx.response = ctx.api.update(ctx.token, c.id(), c.name(), ctx.cat(parent).id());
    }

    @When("{word} is changed into a main category")
    public void makeMain(String alias) {
        M02Context.Cat c = ctx.cat(alias);
        ctx.response = ctx.api.update(ctx.token, c.id(), c.name(), null);
    }

    @When("{word} is deleted through the API")
    public void delete(String alias) {
        ctx.response = ctx.api.delete(ctx.token, ctx.cat(alias).id());
        if (ctx.response.statusCode() == 200) ctx.createdCategories.remove(ctx.cat(alias).id());
    }

    @Then("the response status is {int}")
    public void status(int expected) {
        assertEquals(expected, ctx.response.statusCode(), ctx.response.asString());
    }

    @Then("the response success flag is {word}")
    public void success(String expected) {
        assertEquals(Boolean.valueOf(expected), ctx.response.<Boolean>path("success"), ctx.response.asString());
    }

    @Then("the response message is {string}")
    public void message(String expected) {
        assertEquals(expected, ctx.response.path("message"), ctx.response.asString());
    }

    @Then("the name error is {string}")
    public void nameError(String expected) {
        assertEquals(expected, ctx.response.path("errors.name"), ctx.response.asString());
    }

    @Then("the response reports {string}")
    public void reports(String expected) {
        Map<String, String> errors = ctx.response.path("errors");
        boolean found = expected.equals(ctx.response.path("message"))
                || (errors != null && errors.containsValue(expected));
        assertTrue(found, ctx.response.asString());
    }

    @Then("at most {int} categories are returned in ascending ID order with page information")
    public void pageOfTen(int max) {
        List<Integer> ids = CategoryApi.rows(ctx.response).stream().map(r -> (Integer) r.get("id")).toList();
        assertFalse(ids.isEmpty());
        assertTrue(ids.size() <= max);
        assertEquals(ids.stream().sorted().toList(), ids);
        Object data = ctx.response.path("data");
        assertTrue(data instanceof Map<?, ?> m && m.size() > 1, "No pagination information");
    }

    @Then("the created category has the sent name and no parent")
    public void createdMain() {
        assertNotNull(ctx.response.path("data.id"));
        assertEquals(sentName, ctx.response.path("data.name"));
        assertNull(ctx.response.path("data.parentId"));
    }

    @Then("the created category has the sent name and parent {word}")
    public void createdSub(String parent) {
        assertNotNull(ctx.response.path("data.id"));
        assertEquals(sentName, ctx.response.path("data.name"));
        assertEquals(ctx.cat(parent).id(), ctx.response.<Integer>path("data.parentId"));
    }

    @Then("the saved name has no surrounding spaces")
    public void trimmed() {
        assertEquals(sentName, ctx.response.path("data.name"));
    }

    @Then("the results include {word} and every name contains its search text")
    public void searchResults(String alias) {
        String term = ctx.cat(alias).name().substring(1).toLowerCase();
        List<String> names = CategoryApi.rows(ctx.response).stream().map(r -> (String) r.get("name")).toList();
        assertTrue(names.contains(ctx.cat(alias).name()), names.toString());
        names.forEach(n -> assertTrue(n.toLowerCase().contains(term), n));
    }

    @Then("only sub-categories of {word} are returned")
    public void onlyChildren(String parent) {
        List<Map<String, Object>> rows = CategoryApi.rows(ctx.response);
        assertFalse(rows.isEmpty());
        rows.forEach(r -> assertEquals(ctx.cat(parent).id(), r.get("parentId")));
    }

    @Then("the categories are ordered by {word} {word}")
    public void ordered(String field, String direction) {
        Map<Object, String> names = new HashMap<>();
        ctx.api.all(ctx.admin()).forEach(r -> names.put(r.get("id"), (String) r.get("name")));
        List<String> actual = new ArrayList<>();
        for (Map<String, Object> r : CategoryApi.rows(ctx.response)) {
            actual.add(switch (field) {
                case "id" -> String.format("%010d", (Integer) r.get("id"));
                case "name" -> ((String) r.get("name")).toLowerCase();
                default -> r.get("parentId") == null ? "" : names.get(r.get("parentId")).toLowerCase();
            });
        }
        List<String> expected = new ArrayList<>(actual);
        expected.sort(direction.equals("asc") ? Comparator.naturalOrder() : Comparator.reverseOrder());
        assertEquals(expected, actual);
    }

    @Then("{word} still has parent {word}")
    public void stillHasParent(String alias, String parent) {
        Map<String, Object> row = ctx.api.all(ctx.admin()).stream()
                .filter(r -> r.get("id").equals(ctx.cat(alias).id())).findFirst().orElseThrow();
        assertEquals(parent.equals("none") ? null : ctx.cat(parent).id(), row.get("parentId"));
    }
}
