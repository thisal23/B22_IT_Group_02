package group02.m04.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import group02.m04.api.Config;
import group02.m04.api.SalesApi;
import group02.m04.pages.LoginPage;
import group02.m04.pages.MyPurchasesPage;
import group02.m04.pages.SalesListPage;
import group02.m04.pages.SellPlantPage;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SalesListUiSteps {

    private static final ZoneId SRI_LANKA = ZoneId.of("Asia/Colombo");
    private static final DateTimeFormatter PAGE_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);

    private final TestContext ctx;
    private final TestData data;
    private final LoginPage loginPage;
    private final SalesListPage salesListPage;
    private final SellPlantPage sellPlantPage;
    private final MyPurchasesPage myPurchasesPage;

    public SalesListUiSteps(TestContext ctx, TestData data) {
        this.ctx = ctx;
        this.data = data;
        this.loginPage = new LoginPage(ctx.driver);
        this.salesListPage = new SalesListPage(ctx.driver);
        this.sellPlantPage = new SellPlantPage(ctx.driver);
        this.myPurchasesPage = new MyPurchasesPage(ctx.driver);
    }

    @Given("the admin is logged in")
    public void adminIsLoggedIn() {
        loginPage.loginAsAdmin(Config.get("admin.username"), Config.get("admin.password"));
    }

    @Given("a client who is logged in to the Client App only")
    public void clientIsLoggedIn() {
        loginPage.loginAsClient(Config.get("client.username"), Config.get("client.password"));
    }

    @Given("a guest who is not logged in")
    public void guestIsNotLoggedIn() {
        loginPage.openAdminLogin();
    }

    @Given("the sales are filtered by the customer type {string}")
    public void salesAreFiltered(String type) {
        viewOurSales();
        if (!type.equals(salesListPage.getCustomerType())) {
            salesListPage.filterByCustomerType(type);
        }
    }

    @Given("the sales are sorted by {string}")
    public void salesAreSorted(String column) {
        viewOurSales();
        salesListPage.sortBy(column);
    }

    @Given("the list is empty because of a search")
    public void listIsEmptyAfterSearch() {
        searchWithButton("zzz");
        listIsEmpty("No sales found");
    }

    @Given("the list is empty because of a date range")
    public void listIsEmptyAfterDates() {
        filterByDates("2030-01-01", "2030-01-31");
        listIsEmpty("No sales found");
    }

    @When("they open {string}")
    public void openPage(String path) {
        ctx.driver.get(Config.baseUrl() + path);
    }

    @When("the admin opens the Sales page")
    public void openSalesPage() {
        salesListPage.open();
    }

    @When("the admin views the sales of these plants")
    public void viewOurSales() {
        salesListPage.open();
        salesListPage.search(data.code());
    }

    @When("the admin views page {int} of the sales of these plants")
    public void viewPage(int page) {
        viewOurSales();
        salesListPage.goToPage(page);
    }

    @When("the admin searches for {string} with the Search button")
    public void searchWithButton(String text) {
        salesListPage.open();
        salesListPage.search(text);
    }

    @When("the admin searches for {string} with the Enter key")
    public void searchWithEnterKey(String text) {
        salesListPage.open();
        salesListPage.searchWithEnterKey(text);
    }

    @When("the admin changes the customer type to {string}")
    public void changeCustomerType(String type) {
        salesListPage.filterByCustomerType(type);
    }

    @When("the admin filters the sales from {string} to {string}")
    public void filterByDates(String from, String to) {
        salesListPage.open();
        salesListPage.filterByDates(toDate(from), toDate(to));
    }

    @When("the admin tries to filter the sales from {string} to {string}")
    public void tryToFilterByDates(String from, String to) {
        viewOurSales();
        salesListPage.tryToFilterByDates(from, to);
    }

    @When("the admin sorts the sales by {string} {string}")
    public void sortBy(String column, String direction) {
        viewOurSales();
        salesListPage.sortBy(column);
        if (direction.equals("descending")) {
            salesListPage.sortBy(column);
        }
    }

    @When("the admin resets the list")
    public void resetList() {
        salesListPage.reset();
    }

    @When("the admin starts to delete the sale of {string}")
    public void startDelete(String plant) {
        viewOurSales();
        salesListPage.startDelete(data.fullName(plant));
    }

    @When("the admin cancels deleting the sale of {string}")
    public void cancelDelete(String plant) {
        startDelete(plant);
        salesListPage.cancelDelete();
    }

    @When("the admin confirms deleting the sale of {string}")
    public void confirmDelete(String plant) {
        startDelete(plant);
        salesListPage.confirmDelete();
    }

    @Then("the Sales page opens")
    public void salesPageOpens() {
        salesListPage.waitUntilLoaded();
    }

    @Then("the Sales page shows the message {string}")
    public void salesPageShowsMessage(String message) {
        salesListPage.waitUntilLoaded();
        assertEquals(message, salesListPage.getMessage());
    }

    @Then("the first sale in the list shows:")
    public void firstSaleShows(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            String column = row.get("column");
            assertEquals(row.get("value"), data.shortName(salesListPage.getFirstSale(column)), column);
        }
    }

    @Then("the first sale has an Admin badge and the current Sri Lanka time")
    public void firstSaleHasBadgeAndTime() {
        assertTrue(salesListPage.firstSaleHasAdminBadge());
        LocalDateTime soldDate = LocalDateTime.parse(salesListPage.getFirstSale("Sold date"), PAGE_DATE);
        long minutes = Duration.between(soldDate, LocalDateTime.now(SRI_LANKA)).abs().toMinutes();
        assertTrue(minutes <= 2, "Sold date is " + soldDate);
    }

    @Then("the Sales page lists {string}")
    public void salesPageLists(String sales) {
        assertEquals(TestData.split(sales),
                data.ourSales(salesListPage.getPlants(), salesListPage.getCustomers()));
    }

    @Then("every sale on the page contains {string}")
    public void everySaleContains(String text) {
        List<String> plants = salesListPage.getPlants();
        List<String> customers = salesListPage.getCustomers();
        for (int i = 0; i < plants.size(); i++) {
            String plantAndCustomer = plants.get(i) + " " + customers.get(i);
            assertTrue(plantAndCustomer.toLowerCase().contains(text.toLowerCase()), plantAndCustomer);
        }
    }

    @Then("the page shows {int} sales, newest first")
    public void pageShowsNewestFirst(int count) {
        List<LocalDateTime> dates = salesListPage.getSoldDates().stream()
                .map(date -> LocalDateTime.parse(date, PAGE_DATE))
                .toList();
        assertEquals(count, dates.size());
        assertEquals(dates.stream().sorted(Comparator.reverseOrder()).toList(), dates);
    }

    @Then("the columns are {string}")
    public void columnsAre(String columns) {
        assertEquals(TestData.split(columns), salesListPage.getColumns());
    }

    @Then("every sale has a Delete button")
    public void everySaleHasDeleteButton() {
        assertEquals(salesListPage.getPlants().size(), salesListPage.countDeleteButtons());
    }

    @Then("the Sell Plant button is shown")
    public void sellPlantButtonIsShown() {
        assertTrue(salesListPage.isSellPlantButtonShown());
    }

    @Then("the summary is {string}")
    public void summaryIs(String summary) {
        assertEquals(summary, salesListPage.getSummary());
    }

    @Then("the paging buttons are {string}")
    public void pagingButtonsAre(String buttons) {
        assertEquals(TestData.split(buttons), salesListPage.getPageButtons());
    }

    @Then("the search box hint is {string}")
    public void searchHintIs(String hint) {
        assertEquals(hint, salesListPage.getSearchHint());
    }

    @Then("the customer type is {string}")
    public void customerTypeIs(String type) {
        assertEquals(type, salesListPage.getCustomerType());
    }

    @Then("the Sold to error is {string}")
    public void soldToErrorIs(String message) {
        assertEquals(message, salesListPage.getSoldToError());
    }

    @Then("the arrow is on {string} {string}")
    public void arrowIsOn(String column, String direction) {
        assertEquals(direction, salesListPage.getSortDirection(column));
    }

    @Then("the question is {string}")
    public void questionIs(String question) {
        assertEquals(question, data.shortName(salesListPage.getDeleteQuestion()));
    }

    @Then("the list is empty and says {string}")
    public void listIsEmpty(String message) {
        assertEquals(message, salesListPage.getEmptyMessage());
        assertEquals("", salesListPage.getSummary());
        assertEquals(List.of(), salesListPage.getPageButtons());
    }

    @Then("the search box and the dates are empty")
    public void filtersAreEmpty() {
        assertTrue(salesListPage.areFiltersEmpty());
    }

    @Then("all sales are listed again")
    public void allSalesAreListed() {
        int total = SalesApi.countAll(ctx.adminToken());
        String expectedEnd = " of " + total + (total == 1 ? " sale" : " sales");
        assertTrue(salesListPage.getSummary().endsWith(expectedEnd), salesListPage.getSummary());
    }

    @Then("the client's My Purchases page does not show {string}")
    public void myPurchasesDoesNotShow(String plant) {
        clientIsLoggedIn();
        myPurchasesPage.open();
        assertFalse(myPurchasesPage.getPlants().contains(data.fullName(plant)));
    }

    @Then("the Admin login page is shown")
    public void adminLoginIsShown() {
        assertTrue(loginPage.isAdminLoginShown());
    }

    @Then("no sales data is shown")
    public void noSalesDataIsShown() {
        assertEquals(List.of(), salesListPage.getPlants());
        assertFalse(sellPlantPage.isFormShown());
    }

    private static String toDate(String day) {
        LocalDate today = LocalDate.now(SRI_LANKA);
        return switch (day) {
            case "today" -> today.toString();
            case "yesterday" -> today.minusDays(1).toString();
            default -> day;
        };
    }
}
