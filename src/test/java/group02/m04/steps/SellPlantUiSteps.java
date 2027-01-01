package group02.m04.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import group02.m04.pages.PlantListPage;
import group02.m04.pages.SalesListPage;
import group02.m04.pages.SellPlantPage;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;

public class SellPlantUiSteps {

    private static final String NO_PLANT = "Select a plant";

    private final TestData data;
    private final SellPlantPage sellPlantPage;
    private final SalesListPage salesListPage;
    private final PlantListPage plantListPage;

    public SellPlantUiSteps(TestContext ctx, TestData data) {
        this.data = data;
        this.sellPlantPage = new SellPlantPage(ctx.driver);
        this.salesListPage = new SalesListPage(ctx.driver);
        this.plantListPage = new PlantListPage(ctx.driver);
    }

    @Given("the admin has filled in a sale of {int} {string}")
    public void saleIsFilledIn(int quantity, String plant) {
        sellPlantPage.open();
        sellPlantPage.fillInSale(data.fullName(plant), String.valueOf(quantity));
    }

    @When("the admin opens the Sell Plant page")
    public void openSellPlantPage() {
        sellPlantPage.open();
    }

    @When("the admin sells {word} {string} on the Sell Plant page")
    public void sellOnPage(String quantity, String plant) {
        salesListPage.open();
        salesListPage.goToSellPlant();
        sellPlantPage.waitUntilLoaded();
        sellPlantPage.sell(data.fullName(plant), quantity);
    }

    @When("the admin submits the sale")
    public void submitSale() {
        sellPlantPage.submit();
    }

    @When("the admin submits a sale without a plant")
    public void submitWithoutPlant() {
        sellPlantPage.open();
        sellPlantPage.sellWithoutPlant("1");
    }

    @When("the admin cancels a sale of {int} {string}")
    public void cancelSale(int quantity, String plant) {
        saleIsFilledIn(quantity, plant);
        sellPlantPage.cancel();
    }

    @Then("the Quantity error is {string}")
    public void quantityErrorIs(String message) {
        assertEquals(message, sellPlantPage.getQuantityError());
    }

    @Then("the Plant error is {string}")
    public void plantErrorIs(String message) {
        assertEquals(message, sellPlantPage.getPlantError());
    }

    @Then("the Sell Plant page shows the error {string}")
    public void pageShowsError(String message) {
        assertEquals(message, sellPlantPage.getMessage());
    }

    @Then("the admin stays on the Sell Plant page")
    public void adminStaysOnPage() {
        assertTrue(sellPlantPage.isOpen());
    }

    @Then("the selected plant is {string}")
    public void selectedPlantIs(String option) {
        assertEquals(option, sellPlantPage.getSelectedPlant());
    }

    @Then("{string} is removed from the Plant dropdown")
    public void plantIsRemoved(String plant) {
        assertTrue(sellPlantPage.isPlantRemoved(data.fullName(plant)), plant + " is still in the dropdown");
    }

    @Then("the Plant dropdown shows:")
    public void dropdownShows(DataTable table) {
        assertEquals(table.asMaps().stream().map(row -> row.get("option")).toList(), ourOptions());
    }

    @Then("the Sell Plant page offers {string}")
    public void pageOffers(String option) {
        sellPlantPage.open();
        assertTrue(ourOptions().contains(option), option + " is not in " + ourOptions());
    }

    @Then("the Sell Plant page does not offer {string}")
    public void pageDoesNotOffer(String plant) {
        sellPlantPage.open();
        assertFalse(ourOptions().stream().anyMatch(option -> option.startsWith(plant)), plant + " is offered");
    }

    @Then("the Plants page shows {int} {string}")
    public void plantsPageShows(int quantity, String plant) {
        plantListPage.findPlant(data.fullName(plant));
        assertEquals(String.valueOf(quantity), plantListPage.getQuantity(), "Quantity of " + plant);
    }

    @Then("the Plants page shows {int} {string} with a Low badge")
    public void plantsPageShowsLowBadge(int quantity, String plant) {
        plantsPageShows(quantity, plant);
        assertTrue(plantListPage.hasLowBadge());
    }

    private List<String> ourOptions() {
        return sellPlantPage.getPlantOptions().stream()
                .filter(option -> option.equals(NO_PLANT) || option.contains(data.code()))
                .map(data::shortName)
                .toList();
    }
}
