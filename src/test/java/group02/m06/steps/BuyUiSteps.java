package group02.m06.steps;

import group02.common.Config;
import group02.m06.pages.AdminSalesPage.SaleRow;
import group02.m06.pages.BuyPlantPage;
import group02.m06.support.Apis;
import group02.m06.support.Browser;
import group02.m06.support.M06Context;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;

/** M06-UI-08 to 15, 19, 20 and the extra BUG-M06-003 test: the Buy Plant page. */
public class BuyUiSteps {

    private final M06Context ctx;
    private final Browser browser;
    private final Apis apis;

    public BuyUiSteps(M06Context ctx, Browser browser, Apis apis) {
        this.ctx = ctx;
        this.browser = browser;
        this.apis = apis;
    }

    private BuyPlantPage buy() {
        return browser.buy();
    }

    private String buyPath(String name) {
        return "/client/plants/" + ctx.data.plantId(name) + "/buy";
    }

    // ---------- setup ----------

    @Given("the Client {string} is logged in on the Client App")
    public void clientLoggedIn(String username) {
        browser.clientLogin().open().logInAs(username, DetailsUiSteps.passwordOf(username));
    }

    @Given("the Client {string} has bought {int} of {string}")
    public void clientHasBought(String username, int quantity, String name) {
        apis.purchases.purchase(apis.clientToken(), Map.of("plantId", ctx.data.plantId(name), "quantity", quantity))
                .then().statusCode(201);
    }

    // ---------- actions ----------

    @When("the Client opens the Buy Plant page of {string}")
    public void openBuyPage(String name) {
        buy().open(String.valueOf(ctx.data.plantId(name)));
    }

    @When("the Client opens the Buy Plant page for the ID {string}")
    public void openBuyPageById(String id) {
        buy().open(id);
    }

    @When("the Client changes the quantity to {string}")
    public void changeQuantity(String quantity) {
        buy().enterQuantity(quantity);
    }

    @When("the Client clicks Confirm Purchase")
    public void clickConfirm() {
        buy().clickConfirm();
    }

    @When("the Client buys {int} of {string} on the Buy Plant page")
    public void buyOnPage(int quantity, String name) {
        openBuyPage(name);
        buy().enterQuantity(String.valueOf(quantity));
        buy().clickConfirm();
    }

    @When("the Client confirms the purchase with the quantity {string}")
    public void confirmWithQuantity(String quantity) {
        buy().enterQuantity(quantity);
        buy().clickConfirm();
    }

    @When("the Client double-clicks Confirm Purchase with the quantity {string}")
    public void doubleClickConfirm(String quantity) {
        buy().enterQuantity(quantity);
        buy().doubleClickConfirm();
    }

    @When("the Client clicks Cancel")
    public void clickCancel() {
        buy().clickCancel();
    }

    @When("the Admin sells {int} of {string} in the meantime")
    public void adminSells(int quantity, String name) {
        // Stands in for the Admin's second browser in the written test case.
        apis.admin().sell(ctx.data.plantId(name), quantity).then().statusCode(201);
    }

    @When("the Admin logs in to the Admin App and searches the Sales list for {string}")
    public void adminSearchesSales(String name) {
        browser.adminLogin().logInAs(Config.adminUsername(), Config.adminPassword());
        browser.adminSales().open().searchFor(ctx.data.realPlantName(name));
    }

    // ---------- checks ----------

    @Then("the Buy Plant page shows {string}, unit price {string} and available stock {string}")
    public void buyPageShows(String name, String price, String stock) {
        assertThat(buy().heading(), equalTo("Buy Plant"));
        assertThat(buy().plantName(), equalTo(ctx.data.realPlantName(name)));
        assertThat(buy().unitPrice(), equalTo(price));
        assertThat(buy().availableStock(), equalTo(stock));
        assertThat("Confirm Purchase enabled", buy().confirmEnabled(), is(true));
    }

    @Then("the quantity is {string} and the total price is {string}")
    public void quantityAndTotal(String quantity, String total) {
        assertThat(buy().quantityValue(), equalTo(quantity));
        assertThat(buy().totalPrice(), equalTo(total));
    }

    @Then("the total price is {string}")
    public void totalPrice(String total) {
        assertThat(buy().totalPrice(), equalTo(total));
    }

    @Then("My Purchases opens with the message {string}")
    public void myPurchasesMessage(String message) {
        assertThat(browser.myPurchases().messageAfterPurchase(), equalTo(message));
    }

    @Then("the Buy Plant page of {string} shows available stock {string}")
    public void stockOnBuyPage(String name, String stock) {
        openBuyPage(name);
        assertThat("available stock of " + name, buy().availableStock(), equalTo(stock));
    }

    @Then("the quantity error {string} is shown below the Quantity field")
    public void quantityError(String error) {
        buy().waitForQuantityError();
        assertThat(buy().quantityError(), equalTo(error));
    }

    @Then("the Client stays on the Buy Plant page and the stock of {string} is still {int}")
    public void staysOnPage(String name, int stock) {
        assertThat(buy().currentPath(), equalTo(buyPath(name)));
        assertThat(apis.purchases.availableStock(apis.clientToken(), ctx.data.plantId(name)), equalTo(stock));
        assertThat("sales of " + name, sales(name), hasSize(0));
    }

    @Then("the yellow banner {string} is shown and Confirm Purchase is disabled")
    public void outOfStockBanner(String text) {
        assertThat("banner shown", buy().outOfStockBannerShown(), is(true));
        assertThat(buy().outOfStockBannerText(), containsString(text));
        assertThat(buy().outOfStockBannerClass(), containsString("alert-warning"));
        assertThat("Confirm Purchase enabled", buy().confirmEnabled(), is(false));
    }

    @Then("the Buy Plant page now shows available stock {string}")
    public void stockReloaded(String stock) {
        buy().waitForAvailableStock(stock);
        assertThat(buy().currentPath(), containsString("/buy"));
    }

    @Then("only the Admin sale of {string} is saved")
    public void onlyAdminSale(String name) {
        List<Map<String, Object>> sales = sales(name);
        assertThat("sales of " + name, sales, hasSize(1));
        assertThat(sales.get(0).get("customerType"), equalTo("ADMIN"));
    }

    @Then("the sale row shows {string}, quantity {string}, total {string} and the Client customer {string}")
    public void saleRow(String name, String quantity, String total, String customer) {
        List<SaleRow> rows = browser.adminSales().saleRows();
        assertThat(rows, hasSize(1));
        SaleRow row = rows.get(0);
        assertThat(row.plant(), equalTo(ctx.data.realPlantName(name)));
        assertThat(row.quantity(), equalTo(quantity));
        assertThat(row.total(), equalTo(total));
        assertThat(row.customer(), equalTo(customer));
        assertThat("customer shown as a Client, not Admin", row.clientCustomer(), is(true));
    }

    @Then("the Plant Details page of {string} opens and nothing is bought")
    public void detailsAfterCancel(String name) {
        String path = "/client/plants/" + ctx.data.plantId(name);
        browser.details().waitForPath(path);
        browser.details().waitUntilLoaded();
        assertThat(browser.details().currentPath(), equalTo(path));
        assertThat("sales of " + name, sales(name), hasSize(0));
    }

    @Then("the Buy page shows {string} with a Back to Catalog button")
    public void buyNotFound(String message) {
        assertThat("not-found panel shown", buy().notFoundShown(), is(true));
        assertThat(buy().notFoundMessage(), equalTo(message));
        assertThat("Back to Catalog shown", buy().backToCatalogShown(), is(true));
    }

    private List<Map<String, Object>> sales(String name) {
        return apis.admin().salesFor(ctx.data.realPlantName(name))
                .then().statusCode(200).extract().jsonPath().getList("data.content");
    }
}
