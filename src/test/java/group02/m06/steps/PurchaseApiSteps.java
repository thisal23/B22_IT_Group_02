package group02.m06.steps;

import group02.m06.support.Apis;
import group02.m06.support.M06Context;
import group02.m06.support.TestData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

/** M06-API-10 to M06-API-15: Buy Plant info and purchases. */
public class PurchaseApiSteps {

    private final M06Context ctx;
    private final Apis apis;
    private String secondClientToken;

    public PurchaseApiSteps(M06Context ctx, Apis apis) {
        this.ctx = ctx;
        this.apis = apis;
    }

    @Given("the Client {string} is logged in through the API")
    public void clientLoggedIn(String username) {
        apis.clientToken();
    }

    @Given("a second Client is registered and logged in")
    public void secondClient() {
        String username = "m06_" + TestData.newCode() + TestData.newCode();
        String password = "Second1Pass";
        apis.auth.register("Second Client", username + "@example.com", username, password)
                .then().statusCode(201);
        secondClientToken = apis.auth.clientToken(username, password);
    }

    // ---------- When ----------

    @When("the Client requests the Buy Plant info of {string}")
    public void buyInfo(String name) {
        ctx.response = apis.purchases.buyInfo(apis.clientToken(), ctx.data.plantId(name));
    }

    @When("the Client requests the Buy Plant info of plant ID {int}")
    public void buyInfoRaw(int id) {
        ctx.response = apis.purchases.buyInfo(apis.clientToken(), id);
    }

    @When("the Client buys {int} of {string}")
    public void buy(int quantity, String name) {
        ctx.response = apis.purchases.purchase(apis.clientToken(),
                Map.of("plantId", ctx.data.plantId(name), "quantity", quantity));
    }

    @When("the Client buys {int} of plant ID {int}")
    public void buyRawId(int quantity, int id) {
        ctx.response = apis.purchases.purchase(apis.clientToken(), Map.of("plantId", id, "quantity", quantity));
    }

    @When("the Client sends a purchase of {string} with the quantity {}")
    public void buyWithQuantity(String name, String quantity) {
        Map<String, Object> body = new HashMap<>();
        body.put("plantId", ctx.data.plantId(name));
        if (!quantity.equals("missing")) {
            body.put("quantity", quantity.contains(".") ? new BigDecimal(quantity) : new BigInteger(quantity));
        }
        ctx.response = apis.purchases.purchase(apis.clientToken(), body);
    }

    @When("both Clients buy {int} of {string} at the same moment")
    public void buyAtSameMoment(int quantity, String name) throws Exception {
        Map<String, Object> body = Map.of("plantId", ctx.data.plantId(name), "quantity", quantity);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Response>> calls = List.of(
                    () -> { start.await(); return apis.purchases.purchase(apis.clientToken(), body); },
                    () -> { start.await(); return apis.purchases.purchase(secondClientToken, body); });
            List<Future<Response>> futures = calls.stream().map(pool::submit).toList();
            start.countDown(); // release both requests together
            for (Future<Response> future : futures) {
                ctx.responses.add(future.get());
            }
        } finally {
            pool.shutdown();
        }
    }

    // ---------- Then ----------

    @Then("the Buy Plant info shows the name {string}, unit price {string} and available stock {int}")
    public void buyInfoShows(String name, String price, int stock) {
        JsonPath json = ctx.response.jsonPath();
        assertThat(json.getString("data.plantName"), equalTo(ctx.data.realPlantName(name)));
        assertThat(((BigDecimal) json.get("data.unitPrice")).toPlainString(), equalTo(price));
        assertThat(json.getInt("data.availableStock"), equalTo(stock));
    }

    @Then("the purchase response shows unit price {string} and total price {string} with the message {string}")
    public void purchaseResponse(String unit, String total, String message) {
        JsonPath json = ctx.response.jsonPath();
        assertThat(json.getBoolean("success"), equalTo(true));
        assertThat(json.getString("message"), equalTo(message));
        assertThat(((BigDecimal) json.get("data.unitPrice")).toPlainString(), equalTo(unit));
        assertThat(((BigDecimal) json.get("data.totalPrice")).toPlainString(), equalTo(total));
    }

    @Then("the available stock of {string} is {int}")
    public void availableStock(String name, int expected) {
        int actual = apis.purchases.availableStock(apis.clientToken(), ctx.data.plantId(name));
        assertThat("available stock of " + name, actual, equalTo(expected));
    }

    @Then("a Guest sees {string} as {string}")
    public void guestSees(String name, String label) {
        apis.catalog.plant(ctx.data.plantId(name)).then().statusCode(200)
                .body("data.stockLabel", equalTo(label));
    }

    @Then("the Admin sales list has a sale of {int} {string} to the customer {string}")
    public void adminSale(int quantity, String name, String customer) {
        List<Map<String, Object>> sales = sales(name);
        assertThat("sales of " + name, sales, hasSize(1));
        assertThat(sales.get(0).get("customer"), equalTo(customer));
        assertThat(String.valueOf(sales.get(0).get("quantity")), equalTo(String.valueOf(quantity)));
    }

    @Then("no purchase of {string} is saved and its stock is still {int}")
    public void nothingSaved(String name, int stock) {
        assertThat("sales of " + name, sales(name), hasSize(0));
        assertThat(apis.purchases.availableStock(apis.clientToken(), ctx.data.plantId(name)), equalTo(stock));
    }

    @Then("exactly one purchase gets 201 and the other gets 409 {string}")
    public void oneWinner(String message) {
        List<Integer> codes = ctx.responses.stream().map(Response::statusCode).toList();
        assertThat("status codes of the two purchases", codes, containsInAnyOrder(201, 409));
        Response loser = ctx.responses.stream().filter(r -> r.statusCode() == 409).findFirst().orElseThrow();
        assertThat(loser.jsonPath().getString("message"), equalTo(message));
    }

    @Then("only {int} purchase of {string} is saved")
    public void purchasesSaved(int count, String name) {
        assertThat("sales of " + name, sales(name), hasSize(count));
    }

    private List<Map<String, Object>> sales(String name) {
        return apis.admin().salesFor(ctx.data.realPlantName(name))
                .then().statusCode(200)
                .extract().jsonPath().getList("data.content");
    }
}
