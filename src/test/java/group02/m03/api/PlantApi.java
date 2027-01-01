package group02.m03.api;

import group02.m03.TestConfig;
import group02.m03.TestContext;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class PlantApi {

    private final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(TestConfig.baseUrl())
            .setContentType(ContentType.JSON)
            .build();

    public String login() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("username", TestConfig.adminUsername());
        body.put("password", TestConfig.adminPassword());
        Response response = given().spec(spec).body(body).post("/api/admin/auth/login");
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Login failed: " + response.statusCode() + " " + response.asString());
        }
        return response.path("data.token");
    }

    public int createCategory(TestContext context, String name, Integer parentId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        Response response = authorized(context.token).body(body).post("/api/admin/categories");
        if (response.statusCode() != 201) {
            throw new IllegalStateException("Could not create category " + name + ": "
                    + response.statusCode() + " " + response.asString());
        }
        int id = ((Number) response.path("data.id")).intValue();
        context.trackCategory(id, name);
        return id;
    }

    public Response postPlant(String token, Map<String, Object> body) {
        return authorized(token).body(body).post("/api/admin/plants");
    }

    public Response putPlant(String token, int id, Map<String, Object> body) {
        return authorized(token).body(body).put("/api/admin/plants/" + id);
    }

    public Response getPlant(String token, int id) {
        return authorized(token).get("/api/admin/plants/" + id);
    }

    /** How many sub-categories the whole database has (the list behind the Plant Category dropdown). */
    public int subCategoryCount(String token) {
        Response response = authorized(token).get("/api/admin/categories/sub");
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Could not read sub-categories: " + response.statusCode() + " " + response.asString());
        }
        return response.jsonPath().getList("data").size();
    }

    public Response deletePlant(String token, int id) {
        return authorized(token).delete("/api/admin/plants/" + id);
    }

    public Response list(String token, String search, Integer categoryId, String sortBy, String sortDir) {
        RequestSpecification request = authorized(token);
        if (search != null) {
            request.queryParam("search", search);
        }
        if (categoryId != null) {
            request.queryParam("categoryId", categoryId);
        }
        if (sortBy != null) {
            request.queryParam("sortBy", sortBy);
        }
        if (sortDir != null) {
            request.queryParam("sortDir", sortDir);
        }
        return request.get("/api/admin/plants");
    }

    public Response listRaw(String token, String query) {
        return authorized(token).get("/api/admin/plants?" + query);
    }

    public int createSale(TestContext context, int plantId, int quantity) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("plantId", plantId);
        body.put("quantity", quantity);
        Response response = authorized(context.token).body(body).post("/api/admin/sales");
        if (response.statusCode() != 201) {
            throw new IllegalStateException("Could not create sale: " + response.statusCode() + " " + response.asString());
        }
        int id = ((Number) response.path("data.id")).intValue();
        context.trackSale(id);
        return id;
    }

    public void removeCreated(TestContext context) {
        if (context.token == null) {
            return;
        }
        for (Integer saleId : new ArrayList<>(context.saleIds)) {
            deleteQuiet("/api/admin/sales/" + saleId, context.token);
        }
        for (Integer plantId : new ArrayList<>(context.plantIds)) {
            deleteSalesOfPlant(plantId, context.token);
            deleteQuiet("/api/admin/plants/" + plantId, context.token);
        }
        List<Integer> categories = new ArrayList<>(context.categoryIds);
        Collections.reverse(categories);
        for (Integer categoryId : categories) {
            deleteQuiet("/api/admin/categories/" + categoryId, context.token);
        }
    }

    private void deleteSalesOfPlant(int plantId, String token) {
        for (int page = 1; page <= 5; page++) {
            Response response = authorized(token).get("/api/admin/sales?page=" + page + "&size=100");
            if (response.statusCode() != 200) {
                return;
            }
            List<Map<String, Object>> sales = response.path("data.content");
            if (sales == null || sales.isEmpty()) {
                return;
            }
            for (Map<String, Object> sale : sales) {
                if (plantIdOf(sale) == plantId && sale.get("id") instanceof Number saleId) {
                    deleteQuiet("/api/admin/sales/" + saleId.intValue(), token);
                }
            }
            if (sales.size() < 100) {
                return;
            }
        }
    }

    private int plantIdOf(Map<String, Object> sale) {
        Object plantId = sale.get("plantId");
        if (plantId instanceof Number number) {
            return number.intValue();
        }
        Object plant = sale.get("plant");
        if (plant instanceof Map<?, ?> nested && nested.get("id") instanceof Number number) {
            return number.intValue();
        }
        return -1;
    }

    private void deleteQuiet(String path, String token) {
        authorized(token).delete(path);
    }

    private RequestSpecification authorized(String token) {
        return given().spec(spec).header("Authorization", "Bearer " + token);
    }
}
