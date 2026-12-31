package group02.m03.api;

import group02.m03.Numbers;
import group02.m03.TestContext;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlantData {

    private final TestContext context;
    private final PlantApi api = new PlantApi();

    public PlantData(TestContext context) {
        this.context = context;
    }

    public void login() {
        if (context.token == null) {
            context.token = api.login();
        }
    }

    public String plant(String name) {
        return context.prefix + " " + name;
    }

    public String category(String name) {
        return context.prefix + name;
    }

    public int categoryId(String shortName) {
        Integer id = context.categories.get(category(shortName));
        if (id == null) {
            throw new IllegalStateException("Category was not created: " + shortName);
        }
        return id;
    }

    public int plantId(String shortName) {
        Integer id = context.plants.get(plant(shortName));
        if (id == null) {
            throw new IllegalStateException("Plant was not created: " + shortName);
        }
        return id;
    }

    public void standardCategories() {
        login();
        int indoor = api.createCategory(context, category("Indoor"), null);
        int outdoor = api.createCategory(context, category("Outdoor"), null);
        api.createCategory(context, category("Ferns"), indoor);
        api.createCategory(context, category("Palms"), indoor);
        api.createCategory(context, category("Desert"), outdoor);
    }

    public void mainCategoriesOnly() {
        login();
        api.createCategory(context, category("Indoor"), null);
        api.createCategory(context, category("Outdoor"), null);
    }

    public void addPlant(String shortName, String price, int quantity, String categoryShortName) {
        login();
        String name = plant(shortName);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryId(categoryShortName));
        body.put("price", Numbers.jsonValue(price));
        body.put("quantity", quantity);
        Response response = api.postPlant(context.token, body);
        if (response.statusCode() != 201) {
            throw new IllegalStateException("Could not create " + name + ": "
                    + response.statusCode() + " " + response.asString());
        }
        context.trackPlant(((Number) response.path("data.id")).intValue(), name);
    }

    public void addSale(String shortName, int quantity) {
        login();
        api.createSale(context, plantId(shortName), quantity);
    }

    public void rememberIfExists(String name) {
        login();
        Response response = api.list(context.token, name, null, null, null);
        List<Map<String, Object>> rows = response.path("data.content");
        if (rows == null) {
            return;
        }
        for (Map<String, Object> row : rows) {
            if (name.equals(String.valueOf(row.get("name"))) && row.get("id") instanceof Number id) {
                context.trackPlant(id.intValue(), name);
            }
        }
    }

    public void rememberSnapshot(String shortName) {
        login();
        Response response = api.getPlant(context.token, plantId(shortName));
        context.snapshot = new LinkedHashMap<>();
        context.snapshot.put("name", response.path("data.name"));
        context.snapshot.put("price", Numbers.money(response.path("data.price")));
        context.snapshot.put("quantity", ((Number) response.path("data.quantity")).intValue());
        context.snapshot.put("categoryId", ((Number) response.path("data.categoryId")).intValue());
    }
}
