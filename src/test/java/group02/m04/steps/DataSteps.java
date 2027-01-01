package group02.m04.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import group02.m04.api.SalesApi;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import java.math.BigDecimal;
import java.util.Map;

public class DataSteps {

    private final TestContext ctx;
    private final TestData data;

    public DataSteps(TestContext ctx, TestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    @Given("the plant {string} costs {bigdecimal} and has {int} in stock")
    public void plantExists(String plant, BigDecimal price, int stock) {
        data.addPlant(plant, price, stock);
    }

    @Given("the store (also )has these plants:")
    public void plantsExist(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            data.addPlant(row.get("plant"), new BigDecimal(row.get("price")), Integer.parseInt(row.get("stock")));
        }
    }

    @Given("{string} has {int} in stock")
    public void plantHasStock(String plant, int stock) {
        data.changeStock(plant, stock);
    }

    @Given("the price of {string} changes to {bigdecimal}")
    public void priceChanges(String plant, BigDecimal price) {
        data.changePrice(plant, price);
    }

    @Given("the admin has sold {int} {string}")
    public void adminHasSold(int quantity, String plant) {
        data.sell("Admin", plant, quantity);
    }

    @Given("the client has bought {int} {string}")
    public void clientHasBought(int quantity, String plant) {
        data.sell("user", plant, quantity);
    }

    @Given("these sales exist:")
    public void salesExist(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            data.sell(row.get("customer"), row.get("plant"), Integer.parseInt(row.get("quantity")));
        }
    }

    @Given("{string} has {int} sales by the admin")
    public void plantHasAdminSales(String plant, int count) {
        for (int i = 0; i < count; i++) {
            data.sell("Admin", plant, 1);
        }
    }

    @Given("{string} has {int} sales by the admin and a newer one by the client")
    public void plantHasManySales(String plant, int count) {
        data.changeStock(plant, count + 1);
        plantHasAdminSales(plant, count);
        data.sell("user", plant, 1);
    }

    @Given("{string} sells out in another session")
    public void plantSellsOut(String plant) {
        data.sell("Admin", plant, data.stockOf(plant));
    }

    @Given("the number of sales is known")
    public void numberOfSalesIsKnown() {
        ctx.salesBefore = SalesApi.countAll(ctx.adminToken());
    }

    @Then("no sale is added")
    public void noSaleIsAdded() {
        assertEquals(ctx.salesBefore, SalesApi.countAll(ctx.adminToken()));
    }

    @Then("the stock of {string} is {int}")
    public void stockIs(String plant, int stock) {
        assertEquals(stock, data.stockOf(plant), "Stock of " + plant);
    }

    @Then("{string} has {int} sale(s)")
    public void plantHasSales(String plant, int count) {
        assertEquals(count, SalesApi.findIds(ctx.adminToken(), data.fullName(plant)).size(), "Sales of " + plant);
    }
}
