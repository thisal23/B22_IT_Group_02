package group02.m04.steps;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import group02.m04.api.ApiSpec;
import group02.m04.api.PlantApi;
import group02.m04.api.PurchaseApi;
import group02.m04.api.SalesApi;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class SalesApiSteps {

    private final TestContext ctx;
    private final TestData data;

    public SalesApiSteps(TestContext ctx, TestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    @Given("the admin has a valid token")
    public void adminHasToken() {
        assertTrue(ctx.adminToken().length() > 0);
    }

    @Given("the admin has already deleted the sale of {string}")
    public void saleIsAlreadyDeleted(String plant) {
        SalesApi.delete(ctx.adminToken(), data.saleId(plant)).then().statusCode(200);
    }

    @When("the admin sells {int} {string}")
    public void sell(int quantity, String plant) {
        ctx.response = SalesApi.sell(ctx.adminToken(), data.plantId(plant), quantity);
    }

    @When("the admin tries to sell {bigdecimal} {string}")
    public void tryToSell(BigDecimal quantity, String plant) {
        ctx.response = SalesApi.sell(ctx.adminToken(), data.plantId(plant), quantity);
    }

    @When("the admin sells {int} {string} with the quantity as text")
    public void sellWithTextQuantity(int quantity, String plant) {
        ctx.response = SalesApi.sell(ctx.adminToken(), data.plantId(plant), String.valueOf(quantity));
    }

    @When("the admin sends a sale without any details")
    public void sellWithoutDetails() {
        ctx.response = SalesApi.sell(ApiSpec.withToken(ctx.adminToken()), Map.of());
    }

    @When("the admin tries to sell the plant with ID {string}")
    public void sellPlantWithId(String plantId) {
        Map<String, Object> sale = new HashMap<>();
        sale.put("quantity", 1);
        if (plantId.matches("\\d+")) {
            sale.put("plantId", Integer.parseInt(plantId));
        } else if (!plantId.isEmpty()) {
            sale.put("plantId", plantId);
        }
        ctx.response = SalesApi.sell(ApiSpec.withToken(ctx.adminToken()), sale);
    }

    @When("{int} sales of {string} are sent at the same time")
    public void sellAtTheSameTime(int count, String plant) {
        String token = ctx.adminToken();
        long plantId = data.plantId(plant);
        ctx.responses = sendTogether(count, () -> SalesApi.sell(token, plantId, 1));
    }

    @When("the admin asks for the plants in stock")
    public void getPlantsInStock() {
        ctx.response = PlantApi.getPlantsInStock(ctx.adminToken());
    }

    @When("the admin lists the sales of these plants")
    public void listOurSales() {
        ctx.response = SalesApi.list(ctx.adminToken(), Map.of("search", data.code()));
    }

    @When("the admin lists page {int} of the sales of these plants")
    public void listPage(int page) {
        ctx.response = SalesApi.list(ctx.adminToken(), Map.of("search", data.code(), "page", page));
    }

    @When("the admin lists the sales of these plants sorted by {string} {string}")
    public void listSorted(String field, String direction) {
        ctx.response = SalesApi.list(ctx.adminToken(),
                Map.of("search", data.code(), "sortBy", field, "sortDir", direction));
    }

    @When("the admin lists the sales with {word} {string}")
    public void listWithParameter(String parameter, String value) {
        Map<String, Object> filters = new HashMap<>(Map.of("size", 100));
        filters.put(parameter, value);
        ctx.response = SalesApi.list(ctx.adminToken(), filters);
    }

    @When("the admin lists the sales sold from {string} to {string}")
    public void listByDate(String from, String to) {
        Map<String, Object> filters = new HashMap<>(Map.of("size", 100));
        if (!from.isEmpty()) {
            filters.put("soldFrom", toDate(from));
        }
        if (!to.isEmpty()) {
            filters.put("soldTo", toDate(to));
        }
        ctx.response = SalesApi.list(ctx.adminToken(), filters);
    }

    @When("the admin deletes the sale of {string}")
    public void deleteSale(String plant) {
        ctx.response = SalesApi.delete(ctx.adminToken(), data.saleId(plant));
    }

    @When("{int} requests to delete each sale of {string} are sent at the same time")
    public void deleteAtTheSameTime(int count, String plant) {
        String token = ctx.adminToken();
        ctx.responses = new ArrayList<>();
        for (long saleId : SalesApi.findIds(token, data.fullName(plant))) {
            ctx.responses.addAll(sendTogether(count, () -> SalesApi.delete(token, saleId)));
        }
    }

    @When("^a guest without a token tries to (.+)$")
    public void guestTries(String action) {
        ctx.response = switch (action) {
            case "list the sales" -> SalesApi.list(ApiSpec.withoutToken(), Map.of());
            case "sell a plant" -> SalesApi.sell(ApiSpec.withoutToken(),
                    Map.of("plantId", data.plantId("Boston Fern"), "quantity", 1));
            default -> throw new IllegalArgumentException("Unknown action: " + action);
        };
    }

    @When("a guest with an invalid token tries to list the sales")
    public void guestWithInvalidTokenLists() {
        ctx.response = SalesApi.list("abc.def.ghi", Map.of());
    }

    @When("^a client tries to (.+)$")
    public void clientTries(String action) {
        String token = ctx.clientToken();
        ctx.response = switch (action) {
            case "list the sales" -> SalesApi.list(token, Map.of());
            case "sell a plant" -> SalesApi.sell(token, data.plantId("Boston Fern"), 1);
            case "delete a sale" -> SalesApi.delete(token, data.saleId("Areca Palm"));
            case "see the stock" -> PlantApi.getPlantsInStock(token);
            default -> throw new IllegalArgumentException("Unknown action: " + action);
        };
    }

    @Then("the response is {int} {string}")
    public void responseIs(int status, String message) {
        ctx.response.then().log().ifValidationFails()
                .statusCode(status)
                .body("message", equalTo(message));
    }

    @Then("the success value is false")
    public void successIsFalse() {
        ctx.response.then().body("success", equalTo(false));
    }

    @Then("the response has no {string} field")
    public void responseHasNoField(String field) {
        ctx.response.then().body("$", not(hasKey(field)));
    }

    @Then("the only error is {string} for {string}")
    public void onlyErrorIs(String message, String field) {
        ctx.response.then()
                .body("errors.size()", equalTo(1))
                .body("errors." + field, equalTo(message));
    }

    @Then("the errors are:")
    public void errorsAre(DataTable table) {
        ctx.response.then().body("errors.size()", equalTo(table.asMaps().size()));
        for (Map<String, String> row : table.asMaps()) {
            ctx.response.then().body("errors." + row.get("field"), equalTo(row.get("message")));
        }
    }

    @Then("the sale shows:")
    public void saleShows(DataTable table) {
        checkFields(table, ctx.response.jsonPath().getMap("data"));
    }

    @Then("the page shows:")
    public void pageShows(DataTable table) {
        checkFields(table, ctx.response.jsonPath().getMap("data"));
    }

    @Then("the earlier sale of {string} shows:")
    public void earlierSaleShows(String plant, DataTable table) {
        Map<String, Object> sale = SalesApi.list(ctx.adminToken(), Map.of("search", data.fullName(plant)))
                .then().statusCode(200)
                .extract().jsonPath().getMap("data.content[0]");
        checkFields(table, sale);
    }

    @Then("the sold date is in UTC")
    public void soldDateIsInUtc() {
        ctx.response.then().body("data.soldDate", endsWith("Z"));
    }

    @Then("the sale is the first one in the sales list")
    public void saleIsFirstInList() {
        int saleId = ctx.response.path("data.id");
        SalesApi.list(ctx.adminToken(), Map.of())
                .then().statusCode(200)
                .body("data.content[0].id", equalTo(saleId));
    }

    @Then("only {int} sale is accepted")
    public void salesAreAccepted(int count) {
        assertEquals(count, ctx.responses.stream().filter(r -> r.statusCode() == 201).count());
    }

    @Then("the other {int} are refused with {int} {string}")
    public void salesAreRefused(int count, int status, String message) {
        List<Response> refused = ctx.responses.stream().filter(r -> r.statusCode() != 201).toList();
        assertEquals(count, refused.size());
        for (Response response : refused) {
            response.then().statusCode(status).body("message", equalTo(message));
        }
    }

    @Then("{int} requests return {int} {string}")
    public void requestsReturn(int count, int status, String message) {
        long actual = ctx.responses.stream()
                .filter(r -> r.statusCode() == status && message.equals(r.path("message")))
                .count();
        assertEquals(count, actual, "Requests with " + status + " " + message);
    }

    @Then("the plants in stock are:")
    public void plantsInStockAre(DataTable table) {
        List<String> labels = ctx.response.then().statusCode(200).extract().path("data.label");
        List<String> ourLabels = labels.stream()
                .filter(label -> label.contains(data.code()))
                .map(data::shortName)
                .toList();
        assertEquals(table.asMaps().stream().map(row -> row.get("label")).toList(), ourLabels);
    }

    @Then("the page has {int} sales")
    public void pageHasSales(int count) {
        ctx.response.then().body("data.content", hasSize(count));
    }

    @Then("the newest sale is first and belongs to {string}")
    public void newestSaleIsFirst(String customer) {
        ctx.response.then()
                .body("data.content[0].customer", equalTo(customer))
                .body("data.content.soldDate", everyItem(endsWith("Z")));
        List<String> soldDates = ctx.response.path("data.content.soldDate");
        List<Instant> times = soldDates.stream().map(Instant::parse).toList();
        assertEquals(times.stream().sorted(Comparator.reverseOrder()).toList(), times);
    }

    @Then("the sales returned are {string}")
    public void salesReturnedAre(String sales) {
        JsonPath body = ctx.response.jsonPath();
        assertEquals(TestData.split(sales),
                data.ourSales(body.getList("data.content.plantName"), body.getList("data.content.customer")));
    }

    @Then("every sale returned contains {string}")
    public void everySaleContains(String text) {
        List<Map<String, Object>> sales = ctx.response.path("data.content");
        for (Map<String, Object> sale : sales) {
            String plantAndCustomer = sale.get("plantName") + " " + sale.get("customer");
            assertTrue(plantAndCustomer.toLowerCase().contains(text.toLowerCase()), plantAndCustomer);
        }
    }

    @Then("every sale returned has the customer type {string}")
    public void everySaleHasCustomerType(String type) {
        ctx.response.then().body("data.content.customerType", everyItem(equalTo(type)));
    }

    @Then("the total prices are {string}")
    public void totalPricesAre(String prices) {
        List<Object> totals = ctx.response.path("data.content.totalPrice");
        assertEquals(TestData.split(prices).stream().map(SalesApiSteps::toNumber).toList(),
                totals.stream().map(SalesApiSteps::toNumber).toList());
    }

    @Then("the client no longer has the purchase of {string}")
    public void purchaseIsGone(String plant) {
        PurchaseApi.getMyPurchases(ctx.clientToken())
                .then().statusCode(200)
                .body("data.content.id", not(hasItem((int) data.saleId(plant))));
    }

    private static List<Response> sendTogether(int count, Supplier<Response> request) {
        List<CompletableFuture<Response>> requests = Stream
                .generate(() -> CompletableFuture.supplyAsync(request))
                .limit(count)
                .toList();
        return requests.stream().map(CompletableFuture::join).toList();
    }

    private void checkFields(DataTable table, Map<String, Object> actual) {
        for (Map<String, String> row : table.asMaps()) {
            String field = row.get("field");
            Object value = actual.get(field);
            if (value instanceof Number) {
                assertEquals(toNumber(row.get("value")), toNumber(value), field);
            } else {
                assertEquals(row.get("value"), data.shortName(String.valueOf(value)), field);
            }
        }
    }

    private static BigDecimal toNumber(Object value) {
        return new BigDecimal(value.toString()).setScale(2);
    }

    private static String toDate(String day) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Colombo"));
        return switch (day) {
            case "today" -> today.toString();
            case "yesterday" -> today.minusDays(1).toString();
            case "tomorrow" -> today.plusDays(1).toString();
            default -> day;
        };
    }
}
