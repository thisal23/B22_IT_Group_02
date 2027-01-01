package group02.m03.steps;

import group02.m03.Numbers;
import group02.m03.TestContext;
import group02.m03.api.PlantApi;
import group02.m03.api.PlantData;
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

    public void anAdminToken() {
        data.login();
    }

    public void standardCategories() {
        data.standardCategories();
    }

    public void mainCategoriesOnly() {
        data.mainCategoriesOnly();
    }

    public void aPlant(String name, String category, String price, int quantity) {
        data.addPlant(name, price, quantity, category);
    }

    public void manyPlants(int count, String named, String price, int quantity) {
        for (int i = 1; i < count; i++) {
            data.addPlant(String.format("Plant %02d", i), String.valueOf(10 + i), i, "Ferns");
        }
        data.addPlant(named, price, quantity, "Ferns");
    }

    public void differentPlants(int count) {
        String[] categories = {"Ferns", "Palms", "Desert"};
        for (int i = 1; i <= count; i++) {
            data.addPlant("Sort " + i, String.valueOf(i * 10), i, categories[i % categories.length]);
        }
    }

    public void plantHasASale(String name) {
        data.addSale(name, 1);
    }

    public void rememberOriginal(String name) {
        data.rememberSnapshot(name);
    }

    public void createPlant(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void createEmptyName(String category, String price, String quantity) {
        sendCreate("", data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void createDifferentCase(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name).toUpperCase(), data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void createTrimmed(String name, String category, String price, String quantity) {
        sendCreate("  " + data.plant(name) + "  ", data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void createPriceAsText(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), price, Numbers.jsonValue(quantity));
    }

    public void createQuantityAsText(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), Numbers.jsonValue(price), quantity);
    }

    public void createWithoutPrice(String name, String category, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), null, Numbers.jsonValue(quantity));
    }

    public void createWithoutQuantity(String name, String category, String price) {
        sendCreate(data.plant(name), data.categoryId(category), Numbers.jsonValue(price), null);
    }

    public void createWithoutCategory(String name, String price, String quantity) {
        sendCreate(data.plant(name), null, Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void createWithCategoryId(String name, String categoryId, String price, String quantity) {
        sendCreate(data.plant(name), Numbers.jsonValue(categoryId), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void createInMainCategory(String name, String category, String price, String quantity) {
        sendCreate(data.plant(name), data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void createNameOfLength(int length, String category, String price, String quantity) {
        context.lastName = letters(length);
        sendCreate(context.lastName, data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void listPlants() {
        context.response = api.list(context.token, null, null, null, null);
    }

    public void listSearch(String search) {
        String keyword = "zzz".equals(search) ? context.prefix + "zzz" : search;
        context.response = api.list(context.token, keyword, null, null, null);
    }

    public void listSearchOwnPlant(String shortName) {
        context.response = api.list(context.token, data.plant(shortName), null, null, null);
    }

    public void listCategory(String category) {
        context.response = api.list(context.token, null, data.categoryId(category), null, null);
    }

    public void listSorted(String sortBy, String sortDir) {
        context.response = api.list(context.token, null, null, sortBy, sortDir);
    }

    public void listRaw(String query) {
        context.response = api.listRaw(context.token, query);
    }

    public void readPlant(String name) {
        context.response = api.getPlant(context.token, data.plantId(name));
    }

    public void readPlantId(int id) {
        context.response = api.getPlant(context.token, id);
    }

    public void updatePlant(String currentName, String newName, String price, String quantity, String category) {
        sendUpdate(data.plantId(currentName), data.plant(newName), data.categoryId(category),
                Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void updateToOtherName(String currentName, String otherName, String price, String quantity, String category) {
        sendUpdate(data.plantId(currentName), data.plant(otherName).toLowerCase(), data.categoryId(category),
                Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void updateMainCategory(String currentName, String price, String quantity, String category) {
        sendUpdate(data.plantId(currentName), data.plant(currentName), data.categoryId(category),
                Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void updateMissing(int id, String name, String price, String quantity, String category) {
        sendUpdate(id, data.plant(name), data.categoryId(category), Numbers.jsonValue(price), Numbers.jsonValue(quantity));
    }

    public void deletePlant(String name) {
        context.response = api.deletePlant(context.token, data.plantId(name));
    }

    public void responseStatus(int status) {
        assertEquals(status, context.response.statusCode(), context.response.asString());
    }

    public void messageIs(String message) {
        assertEquals(message, context.response.path("message"));
    }

    public void fieldError(String field, String expected) {
        assertEquals(expected, context.response.path("errors." + field));
    }

    public void savedPrice(String expected) {
        assertEquals(expected, Numbers.money(context.response.path("data.price")));
    }

    public void savedNameTrimmed() {
        assertEquals(context.lastName, context.response.path("data.name"));
    }

    public void savedNameJustSent() {
        assertEquals(context.lastName, context.response.path("data.name"));
    }

    public void readBack(String price, int quantity) {
        int id = ((Number) context.response.path("data.id")).intValue();
        String name = context.response.path("data.name");
        Response again = api.getPlant(context.token, id);
        assertEquals(200, again.statusCode());
        assertEquals(name, again.path("data.name"));
        assertEquals(price, Numbers.money(again.path("data.price")));
        assertEquals(quantity, ((Number) again.path("data.quantity")).intValue());
    }

    public void listSize(int size) {
        assertEquals(size, rows().size());
    }

    public void sortedByName() {
        assertSorted("name", "asc");
    }

    public void sortedBy(String field, String direction) {
        assertSorted(field, direction);
    }

    public void twoDecimals() {
        for (Map<String, Object> row : rows()) {
            String money = Numbers.money(row.get("price"));
            assertTrue(money.matches("\\d+\\.\\d{2}"), money);
        }
    }

    public void listFields() {
        for (Map<String, Object> row : rows()) {
            assertTrue(row.get("name") != null);
            assertTrue(row.get("categoryName") != null);
            assertTrue(row.get("price") != null);
            assertTrue(row.get("quantity") != null);
        }
    }

    public void listContains(String name) {
        assertTrue(names().contains(data.plant(name)), names().toString());
    }

    public void listContainsOnly(String name) {
        assertEquals(List.of(data.plant(name)), names());
    }

    public void everyPlantInCategory(String category) {
        for (Map<String, Object> row : rows()) {
            assertEquals(data.category(category), String.valueOf(row.get("categoryName")));
        }
    }

    public void everyPlantUnderMain(String category) {
        for (Map<String, Object> row : rows()) {
            assertEquals(data.category(category), String.valueOf(row.get("parentCategoryName")));
        }
    }

    public void listEmpty() {
        assertTrue(rows().isEmpty(), context.response.asString());
    }

    public void onePlantFields() {
        assertTrue(context.response.path("data.name") != null);
        assertTrue(context.response.path("data.categoryName") != null);
        assertTrue(context.response.path("data.price") != null);
        assertTrue(context.response.path("data.quantity") != null);
    }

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
