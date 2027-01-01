package group02.m05.steps;

import io.cucumber.java.en.When;
import io.restassured.response.Response;
import group02.m05.TestConfig;
import group02.m05.api.ApiSupport;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class AdminApiCaseSteps {
    private String adminToken;

    @When("I execute API case {string}")
    public void executeApiCase(String caseId) {
        adminToken = ApiSupport.adminToken();
        switch (caseId) {
            case "M05-API-01" -> dashboardSummaryMatchesLists();
            case "M05-API-02" -> protectedEndpointsRejectUnauthorizedUsers();
            case "M05-API-03" -> lowStockBoundaryIsFive();
            case "M05-API-04" -> salesRevenueMatchesSalesList();
            case "M05-API-05" -> clientUserCountsExcludeAdmin();
            case "M05-API-06" -> dashboardChangesAfterUpdates();
            case "M05-API-07" -> usersArePagedAndSorted();
            case "M05-API-08" -> userSearchIsCaseInsensitiveAndLiteral();
            case "M05-API-09" -> usersCanBeFilteredByStatus();
            case "M05-API-10" -> usersCanBeSortedBothWays();
            case "M05-API-11" -> invalidPagingAndSortingAreRejected();
            case "M05-API-12" -> deactivationInvalidatesClientSession();
            case "M05-API-13" -> deactivatingInactiveUserIsRejected();
            case "M05-API-14" -> activationDoesNotRestoreOldToken();
            case "M05-API-15" -> adminAndUnknownUserCannotBeChanged();
            default -> fail("Unknown API test case: " + caseId);
        }
    }

    private void dashboardSummaryMatchesLists() {
        Response summary = get("/api/admin/dashboard/summary");
        assertSuccess(summary);
        Map<String, Object> data = summary.jsonPath().getMap("data");
        Map<String, Object> categories = objectMap(data.get("categories"));
        Map<String, Object> plantsSummary = objectMap(data.get("plants"));
        Map<String, Object> salesSummary = objectMap(data.get("sales"));
        Map<String, Object> usersSummary = objectMap(data.get("users"));

        assertEquals(3, asInt(categories.get("mainCategories")));
        assertEquals(5, asInt(categories.get("subCategories")));
        assertEquals(3, get("/api/admin/categories/main").jsonPath().getList("data").size());
        assertEquals(5, get("/api/admin/categories/sub").jsonPath().getList("data").size());

        List<Map<String, Object>> plants = allRows("/api/admin/plants");
        assertEquals(plants.size(), asInt(plantsSummary.get("total")));
        assertEquals(plants.stream().filter(this::isLowStock).count(),
                (long) asInt(plantsSummary.get("lowStock")));

        List<Map<String, Object>> sales = allRows("/api/admin/sales");
        assertEquals(sales.size(), asInt(salesSummary.get("total")));
        assertEquals(sum(sales, "totalPrice"), decimal(salesSummary.get("revenue")));
        assertTrue(String.valueOf(salesSummary.get("revenue")).matches("\\d+\\.\\d{2}"),
                "Revenue must contain two decimal places");

        List<Map<String, Object>> users = allRows("/api/admin/users");
        assertEquals(users.size(), asInt(usersSummary.get("total")));
        assertEquals(users.stream().filter(row -> "ACTIVE".equals(row.get("status"))).count(),
                (long) asInt(usersSummary.get("active")));
        assertEquals(users.stream().filter(row -> "INACTIVE".equals(row.get("status"))).count(),
                (long) asInt(usersSummary.get("inactive")));
    }

    private void protectedEndpointsRejectUnauthorizedUsers() {
        for (String path : List.of("/api/admin/dashboard/summary", "/api/admin/users")) {
            assertError(ApiSupport.request("GET", path, null, null, null),
                    401, "Authentication required");
            assertError(ApiSupport.request("GET", path, "abc123", null, null),
                    401, "Invalid or expired token");
        }
        assumeTrue(!TestConfig.clientUsername().isBlank() && !TestConfig.clientPassword().isBlank(),
                "Set QA_CLIENT_USERNAME and QA_CLIENT_PASSWORD to check Client-token access");
        String clientToken = ApiSupport.clientToken(TestConfig.clientUsername(), TestConfig.clientPassword());
        for (String path : List.of("/api/admin/dashboard/summary", "/api/admin/users")) {
            assertError(ApiSupport.request("GET", path, clientToken, null, null),
                    403, "You do not have permission to access this resource");
        }
        long userId = asLong(findUser(TestConfig.targetUsername()).get("id"));
        assertError(ApiSupport.request("PATCH", "/api/admin/users/" + userId + "/deactivate",
                clientToken, null, null), 403, "You do not have permission to access this resource");
    }

    private void lowStockBoundaryIsFive() {
        List<Map<String, Object>> plants = allRows("/api/admin/plants");
        assertTrue(plants.stream().anyMatch(p -> asInt(p.get("quantity")) == 4));
        assertTrue(plants.stream().anyMatch(p -> asInt(p.get("quantity")) == 5));
        for (Map<String, Object> plant : plants) {
            assertEquals(asInt(plant.get("quantity")) < 5, Boolean.TRUE.equals(plant.get("lowStock")),
                    "Incorrect low-stock value for plant id " + plant.get("id"));
        }
        Response summaryResponse = get("/api/admin/dashboard/summary");
        assertEquals(200, summaryResponse.statusCode());
        assertSuccess(summaryResponse);
        Map<String, Object> data = summaryResponse.jsonPath().getMap("data.plants");
        assertEquals(plants.size(), asInt(data.get("total")));
        assertEquals(plants.stream().filter(this::isLowStock).count(), (long) asInt(data.get("lowStock")));
    }

    private void salesRevenueMatchesSalesList() {
        List<Map<String, Object>> sales = allRows("/api/admin/sales");
        Response summaryResponse = get("/api/admin/dashboard/summary");
        Map<String, Object> summary = summaryResponse.jsonPath().getMap("data.sales");
        assertEquals(3, sales.size());
        assertEquals(3, asInt(summary.get("total")));
        assertEquals(new BigDecimal("69.75"), sum(sales, "totalPrice"));
        assertEquals(new BigDecimal("69.75"), decimal(summary.get("revenue")));
        assertTrue(summaryResponse.asString().matches("(?s).*\"revenue\"\\s*:\\s*69\\.75(?:,|\\}).*"),
                "Revenue must be serialized with two decimal places");
    }

    private void clientUserCountsExcludeAdmin() {
        long adminId = asLong(ApiSupport.login("/api/admin/auth/login",
                TestConfig.adminUsername(), TestConfig.adminPassword()).jsonPath().get("data.user.id"));
        List<Map<String, Object>> users = userRows(Map.of());
        assertTrue(users.stream().noneMatch(user -> asLong(user.get("id")) == adminId));
        assertTrue(users.stream().allMatch(user ->
                "CLIENT".equalsIgnoreCase(String.valueOf(user.get("role")))));
        long active = users.stream().filter(user -> "ACTIVE".equals(user.get("status"))).count();
        long inactive = users.stream().filter(user -> "INACTIVE".equals(user.get("status"))).count();
        Response summaryResponse = get("/api/admin/dashboard/summary");
        assertEquals(200, summaryResponse.statusCode());
        assertSuccess(summaryResponse);
        Map<String, Object> summary = summaryResponse.jsonPath().getMap("data.users");
        assertEquals(users.size(), asInt(summary.get("total")));
        assertEquals(active, asInt(summary.get("active")));
        assertEquals(inactive, asInt(summary.get("inactive")));
    }

    private void dashboardChangesAfterUpdates() {
        Map<String, Object> user = findFirstWithStatus("ACTIVE");
        long userId = asLong(user.get("id"));
        Response before = get("/api/admin/dashboard/summary");
        Map<String, Object> beforeValues = before.jsonPath().getMap("data");
        Map<String, Object> beforePlants = objectMap(beforeValues.get("plants"));
        Map<String, Object> beforeUsers = objectMap(beforeValues.get("users"));
        assertEquals(200, before.statusCode());
        assertSuccess(before);
        List<Map<String, Object>> subcategories = get("/api/admin/categories/sub").jsonPath().getList("data");
        assertFalse(subcategories.isEmpty());
        long categoryId = asLong(subcategories.get(0).get("id"));
        String name = "qa-" + java.util.UUID.randomUUID().toString().substring(0, 8);
        long plantId = -1;
        try {
            assertSuccess(ApiSupport.request("PATCH", "/api/admin/users/" + userId + "/deactivate",
                    adminToken, null, null));
            Response created = ApiSupport.request("POST", "/api/admin/plants", adminToken, null,
                    Map.of("name", name, "categoryId", categoryId, "price", 1.25, "quantity", 2));
            if (created.statusCode() >= 200 && created.statusCode() < 300
                    && created.jsonPath().get("data.id") instanceof Number createdId) {
                plantId = createdId.longValue();
            }
            assertEquals(201, created.statusCode(), created.asString());
            Map<String, Object> after = get("/api/admin/dashboard/summary").jsonPath().getMap("data");
            Map<String, Object> beforeData = before.jsonPath().getMap("data");
            Map<String, Object> oldUsers = objectMap(beforeData.get("users"));
            Map<String, Object> oldPlants = objectMap(beforeData.get("plants"));
            Map<String, Object> newUsers = objectMap(after.get("users"));
            Map<String, Object> newPlants = objectMap(after.get("plants"));
            assertEquals(asInt(oldUsers.get("total")), asInt(newUsers.get("total")));
            assertEquals(asInt(oldUsers.get("active")) - 1, asInt(newUsers.get("active")));
            assertEquals(asInt(oldUsers.get("inactive")) + 1, asInt(newUsers.get("inactive")));
            assertEquals(asInt(oldPlants.get("total")) + 1, asInt(newPlants.get("total")));
            assertEquals(asInt(oldPlants.get("lowStock")) + 1, asInt(newPlants.get("lowStock")));
        } finally {
            if (plantId > 0) {
                ApiSupport.request("DELETE", "/api/admin/plants/" + plantId, adminToken, null, null);
            }
            ApiSupport.request("PATCH", "/api/admin/users/" + userId + "/activate", adminToken, null, null);
        }
        Map<String, Object> restored = get("/api/admin/dashboard/summary").jsonPath().getMap("data");
        Map<String, Object> restoredUsers = objectMap(restored.get("users"));
        Map<String, Object> restoredPlants = objectMap(restored.get("plants"));
        assertEquals(asInt(beforeUsers.get("total")), asInt(restoredUsers.get("total")));
        assertEquals(asInt(beforeUsers.get("active")), asInt(restoredUsers.get("active")));
        assertEquals(asInt(beforeUsers.get("inactive")), asInt(restoredUsers.get("inactive")));
        assertEquals(asInt(beforePlants.get("total")), asInt(restoredPlants.get("total")));
        assertEquals(asInt(beforePlants.get("lowStock")), asInt(restoredPlants.get("lowStock")));
    }

    private void usersArePagedAndSorted() {
        int pageSize = 10;
        Response first = users(Map.of("page", 1, "size", pageSize));
        assertEquals(200, first.statusCode());
        List<Map<String, Object>> pageOne = first.jsonPath().getList("data.content");
        long totalElements = first.jsonPath().getLong("data.totalElements");
        int totalPages = first.jsonPath().getInt("data.totalPages");
        assertTrue(totalElements > 0, "At least one Client account must exist");
        assertEquals(Math.min(pageSize, totalElements), (long) pageOne.size());
        List<Map<String, Object>> allUsers = new ArrayList<>(pageOne);
        for (int page = 2; page <= totalPages; page++) {
            Response response = users(Map.of("page", page, "size", pageSize));
            assertEquals(200, response.statusCode());
            assertEquals(totalElements, response.jsonPath().getLong("data.totalElements"));
            assertEquals(totalPages, response.jsonPath().getInt("data.totalPages"));
            allUsers.addAll(response.jsonPath().getList("data.content"));
        }
        assertEquals(totalElements, allUsers.size());
        assertEquals(totalElements, allUsers.stream()
                .map(row -> asLong(row.get("id"))).distinct().count());
        assertTrue(allUsers.stream().allMatch(row -> row.containsKey("username")
                && row.containsKey("fullName") && row.containsKey("email")
                && row.containsKey("registeredAt") && row.containsKey("status")));
        assertTrue(allUsers.stream().allMatch(row ->
                "CLIENT".equalsIgnoreCase(String.valueOf(row.get("role")))));
        assertTrue(allUsers.stream()
                .allMatch(row -> String.valueOf(row.get("registeredAt")).endsWith("Z")));
        assertTrue(isOrdered(allUsers, "registeredAt", "desc"));
    }

    private void userSearchIsCaseInsensitiveAndLiteral() {
        List<Map<String, Object>> upper = userRows(Map.of("search", "NIMAL"));
        assertTrue(upper.stream().anyMatch(u -> "nimal_01".equalsIgnoreCase(String.valueOf(u.get("username")))));
        List<Map<String, Object>> email = userRows(Map.of("search", "@mail"));
        assertTrue(email.stream().anyMatch(u -> "nimal_01".equalsIgnoreCase(String.valueOf(u.get("username")))));
        assertTrue(email.stream().anyMatch(u -> "kamal_02".equalsIgnoreCase(String.valueOf(u.get("username")))));
        assertTrue(userRows(Map.of("search", "zzz")).isEmpty());
        List<Map<String, Object>> underscore = userRows(Map.of("search", "_"));
        assertTrue(underscore.stream().allMatch(u -> containsUnderscore(u.get("username"), u.get("email"))));
        assertTrue(userRows(Map.of("search", "%")).isEmpty());
    }

    private void usersCanBeFilteredByStatus() {
        List<Map<String, Object>> all = userRows(Map.of());
        List<Map<String, Object>> active = userRows(Map.of("status", "ACTIVE"));
        List<Map<String, Object>> inactive = userRows(Map.of("status", "INACTIVE"));
        assertTrue(active.stream().allMatch(u -> "ACTIVE".equals(u.get("status"))));
        assertTrue(inactive.stream().allMatch(u -> "INACTIVE".equals(u.get("status"))));
        Set<Long> allIds = new HashSet<>(all.stream().map(row -> asLong(row.get("id"))).toList());
        Set<Long> activeIds = new HashSet<>(active.stream().map(row -> asLong(row.get("id"))).toList());
        Set<Long> inactiveIds = new HashSet<>(inactive.stream().map(row -> asLong(row.get("id"))).toList());
        Set<Long> filteredIds = new HashSet<>(activeIds);
        filteredIds.addAll(inactiveIds);
        assertTrue(java.util.Collections.disjoint(activeIds, inactiveIds));
        assertEquals(allIds, filteredIds);
    }

    private void usersCanBeSortedBothWays() {
        for (String field : List.of("username", "registeredDate")) {
            for (String direction : List.of("asc", "desc")) {
                List<Map<String, Object>> rows = userRows(Map.of("sortBy", field, "sortDir", direction));
                assertTrue(isOrdered(rows, "username".equals(field) ? "username" : "registeredAt", direction));
            }
        }
    }

    private void invalidPagingAndSortingAreRejected() {
        assertError(users(Map.of("page", 0)), 400, "Page must be 1 or greater");
        assertError(users(Map.of("size", 101)), 400, "Size must be between 1 and 100");
        assertError(users(Map.of("size", 0)), 400, "Size must be between 1 and 100");
        assertTrue(users(Map.of("sortBy", "abc")).jsonPath().getString("message")
                .startsWith("Invalid sortBy value. Allowed:"));
        assertError(users(Map.of("sortDir", "up")), 400, "Invalid sortDir value. Allowed: asc, desc");
        assertEquals(200, users(Map.of("page", 999)).statusCode());
        assertTrue(users(Map.of("page", 999)).jsonPath().getList("data.content").isEmpty());
    }

    private void deactivationInvalidatesClientSession() {
        requireClientCredentials();
        assumeTrue(TestConfig.clientUsername().equalsIgnoreCase(TestConfig.targetUsername()),
                "QA_TEST_USERNAME must match QA_CLIENT_USERNAME for this case");
        Map<String, Object> user = findUser(TestConfig.targetUsername());
        long id = asLong(user.get("id"));
        String token = ApiSupport.clientToken(TestConfig.clientUsername(), TestConfig.clientPassword());
        try {
            assertSuccess(ApiSupport.request("PATCH", "/api/admin/users/" + id + "/deactivate",
                    adminToken, null, null));
            assertEquals("INACTIVE", findUser(TestConfig.targetUsername()).get("status"));
            Response oldToken = ApiSupport.request("GET", "/api/client/purchases", token, null, null);
            assertError(oldToken, 401, "Your account is inactive. Please contact support.");
            Response login = ApiSupport.login("/api/client/public/auth/login",
                    TestConfig.clientUsername(), TestConfig.clientPassword());
            assertError(login, 403, "Your account is inactive. Please contact support.");
        } finally {
            ApiSupport.request("PATCH", "/api/admin/users/" + id + "/activate", adminToken, null, null);
        }
    }

    private void deactivatingInactiveUserIsRejected() {
        Map<String, Object> user = findFirstWithStatus("INACTIVE");
        long id = asLong(user.get("id"));
        assertError(ApiSupport.request("PATCH", "/api/admin/users/" + id + "/deactivate",
                adminToken, null, null), 409, "User is already inactive");
        assertEquals("INACTIVE", findUserById(id).get("status"));
    }

    private void activationDoesNotRestoreOldToken() {
        requireClientCredentials();
        assumeTrue(TestConfig.clientUsername().equalsIgnoreCase(TestConfig.targetUsername()),
                "QA_TEST_USERNAME must match QA_CLIENT_USERNAME for this case");
        Map<String, Object> user = findUser(TestConfig.targetUsername());
        assumeTrue("ACTIVE".equals(user.get("status")), "Client test user must start Active");
        long id = asLong(user.get("id"));
        String token = ApiSupport.clientToken(TestConfig.clientUsername(), TestConfig.clientPassword());
        try {
            assertSuccess(ApiSupport.request("PATCH", "/api/admin/users/" + id + "/deactivate",
                    adminToken, null, null));
            assertSuccess(ApiSupport.request("PATCH", "/api/admin/users/" + id + "/activate",
                    adminToken, null, null));
            assertError(ApiSupport.request("GET", "/api/client/purchases", token, null, null),
                    401, "Invalid or expired token");
            Response newLogin = ApiSupport.login("/api/client/public/auth/login",
                    TestConfig.clientUsername(), TestConfig.clientPassword());
            assertEquals(200, newLogin.statusCode());
            assertSuccess(ApiSupport.request("GET", "/api/client/purchases",
                    newLogin.jsonPath().getString("data.token"), null, null));
        } finally {
            ApiSupport.request("PATCH", "/api/admin/users/" + id + "/activate", adminToken, null, null);
        }
    }

    private void adminAndUnknownUserCannotBeChanged() {
        long adminId = asLong(ApiSupport.login("/api/admin/auth/login",
                TestConfig.adminUsername(), TestConfig.adminPassword()).jsonPath().get("data.user.id"));
        for (String action : List.of("deactivate", "activate")) {
            assertError(ApiSupport.request("PATCH", "/api/admin/users/" + adminId + "/" + action,
                    adminToken, null, null), 404, "User not found");
            assertError(ApiSupport.request("PATCH", "/api/admin/users/99999/" + action,
                    adminToken, null, null), 404, "User not found");
        }
    }

    private Response get(String path) {
        return ApiSupport.request("GET", path, adminToken, null, null);
    }

    private Response users(Map<String, ?> query) {
        return ApiSupport.request("GET", "/api/admin/users", adminToken, query, null);
    }

    private List<Map<String, Object>> userRows(Map<String, ?> query) {
        Map<String, Object> parameters = new HashMap<>(query);
        int size = parameters.containsKey("size") ? asInt(parameters.get("size")) : 100;
        parameters.put("size", size);
        parameters.put("page", 1);
        Response first = users(parameters);
        assertEquals(200, first.statusCode());
        long totalElements = first.jsonPath().getLong("data.totalElements");
        int totalPages = first.jsonPath().getInt("data.totalPages");
        List<Map<String, Object>> rows = new ArrayList<>(first.jsonPath().getList("data.content"));
        for (int page = 2; page <= totalPages; page++) {
            parameters.put("page", page);
            Response response = users(parameters);
            assertEquals(200, response.statusCode());
            assertEquals(totalElements, response.jsonPath().getLong("data.totalElements"));
            assertEquals(totalPages, response.jsonPath().getInt("data.totalPages"));
            rows.addAll(response.jsonPath().getList("data.content"));
        }
        assertEquals(totalElements, rows.size());
        return rows;
    }

    private List<Map<String, Object>> allRows(String path) {
        Response response = ApiSupport.request("GET", path, adminToken,
                Map.of("page", 1, "size", 100), null);
        assertEquals(200, response.statusCode());
        return response.jsonPath().getList("data.content");
    }

    private Map<String, Object> findUser(String username) {
        return allRows("/api/admin/users").stream()
                .filter(user -> username.equalsIgnoreCase(String.valueOf(user.get("username"))))
                .findFirst().orElseThrow(() -> new AssertionError("Test user not found: " + username));
    }

    private Map<String, Object> findUserById(long id) {
        return allRows("/api/admin/users").stream()
                .filter(user -> asLong(user.get("id")) == id)
                .findFirst().orElseThrow(() -> new AssertionError("User not found: " + id));
    }

    private Map<String, Object> findFirstWithStatus(String status) {
        return userRows(Map.of()).stream()
                .filter(user -> status.equals(user.get("status")))
                .findFirst().orElseThrow(() -> new AssertionError("No user with status " + status));
    }

    private void requireClientCredentials() {
        assumeTrue(!TestConfig.clientUsername().isBlank() && !TestConfig.clientPassword().isBlank(),
                "Set QA_CLIENT_USERNAME and QA_CLIENT_PASSWORD for Client session test cases");
    }

    private void assertSuccess(Response response) {
        assertTrue(response.statusCode() >= 200 && response.statusCode() < 300,
                "Expected successful response but got HTTP " + response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"), response.asString());
    }

    private void assertError(Response response, int status, String message) {
        assertEquals(status, response.statusCode(), response.asString());
        assertFalse(response.jsonPath().getBoolean("success"), response.asString());
        assertEquals(message, response.jsonPath().getString("message"));
    }

    private boolean isLowStock(Map<String, Object> plant) {
        return asInt(plant.get("quantity")) < 5;
    }

    private BigDecimal sum(List<Map<String, Object>> rows, String field) {
        return rows.stream().map(row -> decimal(row.get(field)))
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2);
    }

    private BigDecimal decimal(Object value) {
        return new BigDecimal(String.valueOf(value)).setScale(2);
    }

    private int asInt(Object value) {
        return ((Number) value).intValue();
    }

    private long asLong(Object value) {
        return ((Number) value).longValue();
    }

    private Map<String, Object> objectMap(Object value) {
        if (!(value instanceof Map<?, ?> raw)) {
            throw new AssertionError("Expected an object in the API response");
        }
        Map<String, Object> result = new HashMap<>();
        raw.forEach((key, entry) -> {
            if (!(key instanceof String)) {
                throw new AssertionError("Expected string keys in the API response");
            }
            result.put((String) key, entry);
        });
        return result;
    }

    private boolean isOrdered(List<Map<String, Object>> rows, String field, String direction) {
        Comparator<String> comparator = Comparator.naturalOrder();
        if ("desc".equals(direction)) {
            comparator = comparator.reversed();
        }
        for (int index = 1; index < rows.size(); index++) {
            String previous = String.valueOf(rows.get(index - 1).get(field));
            String current = String.valueOf(rows.get(index).get(field));
            if (comparator.compare(previous, current) > 0) {
                return false;
            }
            if (comparator.compare(previous, current) == 0
                    && asLong(rows.get(index - 1).get("id")) > asLong(rows.get(index).get("id"))) {
                return false;
            }
        }
        return true;
    }

    private boolean containsUnderscore(Object username, Object email) {
        return String.valueOf(username).contains("_") || String.valueOf(email).contains("_");
    }
}
