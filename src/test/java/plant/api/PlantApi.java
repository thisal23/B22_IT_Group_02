package plant.api;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import plant.Config;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

// Small client for the admin plant and category APIs.
public class PlantApi {

    private final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(Config.baseUrl())
            .setContentType(ContentType.JSON)
            .build();

    private RequestSpecification withToken(String token) {
        return given().spec(spec).header("Authorization", "Bearer " + token);
    }

    public String login() {
        return given().spec(spec)
                .body(Map.of(
                        "username", Config.adminUsername(),
                        "password", Config.adminPassword()))
                .when().post("/api/admin/auth/login")
                .then().statusCode(200)
                .extract().path("data.token");
    }

    public void ensureCategories(String token) {
        int indoor = categoryId(token, "Indoor", null);
        int outdoor = categoryId(token, "Outdoor", null);
        categoryId(token, "Succulents", indoor);
        categoryId(token, "Herbs", indoor);
        categoryId(token, "Trees", outdoor);
    }

    public void keepOnly(String token, List<Map<String, String>> plants) {
        deleteAllSales(token);
        List<String> names = plants.stream().map(row -> row.get("name")).toList();
        for (Map<String, Object> plant : allPlants(token)) {
            if (!names.contains(String.valueOf(plant.get("name")))) {
                deletePlant(token, ((Number) plant.get("id")).intValue());
            }
        }
        for (Map<String, String> row : plants) {
            savePlant(token, row.get("name"), row.get("category"), row.get("price"), Integer.parseInt(row.get("quantity")));
        }
    }

    public void deleteAllPlants(String token) {
        deleteAllSales(token);
        for (Map<String, Object> plant : allPlants(token)) {
            deletePlant(token, ((Number) plant.get("id")).intValue());
        }
    }

    public void deleteByName(String token, String name) {
        Map<String, Object> plant = findPlant(token, name);
        if (plant == null) {
            return;
        }
        deleteSalesFor(token, name);
        deletePlant(token, ((Number) plant.get("id")).intValue());
    }

    public void giveSale(String token, String name) {
        Map<String, Object> plant = findPlant(token, name);
        if (plant == null) {
            throw new IllegalStateException("Plant was not found: " + name);
        }
        int quantity = ((Number) plant.get("quantity")).intValue();
        if (quantity < 1) {
            savePlant(token, name, String.valueOf(plant.get("categoryName")), plant.get("price").toString(), 5);
            plant = findPlant(token, name);
        }
        withToken(token)
                .body(Map.of("plantId", ((Number) plant.get("id")).intValue(), "quantity", 1))
                .when().post("/api/admin/sales")
                .then().statusCode(201);
    }

    public Response list(String token, String search, Integer categoryId, String sortBy, String sortDir) {
        var request = withToken(token).queryParam("size", 100);
        if (search != null) {
            request.queryParam("search", search);
        }
        if (categoryId != null) {
            request.queryParam("categoryId", categoryId);
        }
        if (sortBy != null) {
            request.queryParam("sortBy", sortBy).queryParam("sortDir", sortDir);
        }
        return request.when().get("/api/admin/plants");
    }

    public Response add(String token, String name, String category, String price, String quantity) {
        Map<String, Object> body = body(name, categoryIdByName(token, category), price, 0);
        body.put("quantity", quantity.contains(".") ? new BigDecimal(quantity) : Integer.valueOf(quantity));
        return withToken(token)
                .body(body)
                .when().post("/api/admin/plants");
    }

    public Response updateQuantity(String token, String name, int quantity) {
        Map<String, Object> plant = findPlant(token, name);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", plant.get("name"));
        body.put("categoryId", ((Number) plant.get("categoryId")).intValue());
        body.put("price", plant.get("price"));
        body.put("quantity", quantity);
        return withToken(token)
                .body(body)
                .when().put("/api/admin/plants/" + ((Number) plant.get("id")).intValue());
    }

    public Response delete(String token, String name) {
        Map<String, Object> plant = findPlant(token, name);
        return withToken(token)
                .when().delete("/api/admin/plants/" + ((Number) plant.get("id")).intValue());
    }

    public Response getById(String token, int id) {
        return withToken(token)
                .when().get("/api/admin/plants/" + id);
    }

    public int categoryIdByName(String token, String name) {
        Integer id = findCategoryId(token, name);
        if (id == null) {
            throw new IllegalStateException("Category was not found: " + name);
        }
        return id;
    }

    private void savePlant(String token, String name, String category, String price, int quantity) {
        Map<String, Object> existing = findPlant(token, name);
        Map<String, Object> body = body(name, categoryIdByName(token, category), price, quantity);
        if (existing == null) {
            withToken(token).body(body)
                    .when().post("/api/admin/plants")
                    .then().statusCode(201);
            return;
        }
        withToken(token).body(body)
                .when().put("/api/admin/plants/" + ((Number) existing.get("id")).intValue())
                .then().statusCode(200);
    }

    private Map<String, Object> body(String name, int categoryId, String price, int quantity) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryId);
        body.put("price", new BigDecimal(price));
        body.put("quantity", quantity);
        return body;
    }

    private int categoryId(String token, String name, Integer parentId) {
        Integer existing = findCategoryId(token, name);
        if (existing != null) {
            return existing;
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        Integer id = withToken(token).body(body)
                .when().post("/api/admin/categories")
                .then().statusCode(201)
                .extract().path("data.id");
        return id;
    }

    private Integer findCategoryId(String token, String name) {
        List<Map<String, Object>> rows = withToken(token)
                .queryParam("search", name)
                .queryParam("size", 100)
                .when().get("/api/admin/categories")
                .then().statusCode(200)
                .extract().path("data.content");
        for (Map<String, Object> row : rows) {
            if (name.equals(row.get("name"))) {
                return ((Number) row.get("id")).intValue();
            }
        }
        return null;
    }

    private Map<String, Object> findPlant(String token, String name) {
        for (Map<String, Object> plant : allPlants(token)) {
            if (name.equals(plant.get("name"))) {
                return plant;
            }
        }
        return null;
    }

    private List<Map<String, Object>> allPlants(String token) {
        return withToken(token)
                .queryParam("size", 100)
                .when().get("/api/admin/plants")
                .then().statusCode(200)
                .extract().path("data.content");
    }

    private void deleteAllSales(String token) {
        List<Map<String, Object>> sales = withToken(token)
                .queryParam("size", 100)
                .when().get("/api/admin/sales")
                .then().statusCode(200)
                .extract().path("data.content");
        for (Map<String, Object> sale : sales) {
            withToken(token)
                    .when().delete("/api/admin/sales/" + ((Number) sale.get("id")).intValue())
                    .then().statusCode(200);
        }
    }

    private void deleteSalesFor(String token, String plantName) {
        List<Map<String, Object>> sales = withToken(token)
                .queryParam("size", 100)
                .when().get("/api/admin/sales")
                .then().statusCode(200)
                .extract().path("data.content");
        for (Map<String, Object> sale : sales) {
            if (plantName.equals(sale.get("plantName"))) {
                withToken(token)
                        .when().delete("/api/admin/sales/" + ((Number) sale.get("id")).intValue())
                        .then().statusCode(200);
            }
        }
    }

    private void deletePlant(String token, int id) {
        withToken(token)
                .when().delete("/api/admin/plants/" + id)
                .then().statusCode(200);
    }
}
