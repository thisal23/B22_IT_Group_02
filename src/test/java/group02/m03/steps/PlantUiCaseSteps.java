package group02.m03.steps;

import group02.m03.TestContext;
import group02.m03.api.PlantApi;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.When;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.fail;

public class PlantUiCaseSteps {

    private Scenario scenario;

    @Before
    public void keepScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @When("I execute UI case {string}")
    public void executeUiCase(String caseId) {
        TestContext context = new TestContext();
        context.prefix = prefix();
        context.driver = newDriver();
        UiSteps steps = new UiSteps(context);
        try {
            switch (caseId) {
                case "PM-UI-01" -> plantList(steps);
                case "PM-UI-02" -> search(steps);
                case "PM-UI-03" -> filter(steps);
                case "PM-UI-04" -> sort(steps);
                case "PM-UI-05" -> lowBadge(steps);
                case "PM-UI-06" -> addValid(steps);
                case "PM-UI-07" -> nameRules(steps);
                case "PM-UI-08" -> duplicateName(steps);
                case "PM-UI-09" -> priceRules(steps);
                case "PM-UI-10" -> priceText(steps);
                case "PM-UI-11" -> quantityRules(steps);
                case "PM-UI-12" -> categoryDropdown(steps);
                case "PM-UI-13" -> editPlant(steps);
                case "PM-UI-14" -> deletePlant(steps);
                case "PM-UI-15" -> deleteWithSales(steps);
                case "PM-UI-16" -> addPage(steps);
                case "PM-UI-17" -> noSubCategories(steps);
                case "PM-UI-18" -> unknownEdit(steps);
                case "PM-UI-19" -> thousands(steps);
                case "PM-UI-20" -> addressKeepsState(steps);
                default -> fail("Unknown UI test case: " + caseId);
            }
        } catch (RuntimeException ex) {
            if (context.driver != null) {
                byte[] png = ((TakesScreenshot) context.driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(png, "image/png", "failure");
            }
            throw ex;
        } finally {
            new PlantApi().removeCreated(context);
            if (context.driver != null) {
                context.driver.quit();
            }
        }
    }

    private void plantList(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.manyPlants(12, "Boston Fern", "12.5", 20);
        steps.openList();
        steps.columns();
        steps.rowCount(10);
        steps.namesAscending();
        steps.summaryPage1();
        steps.addButton();
        steps.openPage("2");
        steps.summaryPage2();
        steps.rowShows("Boston Fern", "12.50", "20");
        steps.categoryCell("Boston Fern", "Ferns", "Indoor");
        steps.rowActions("Boston Fern");
    }

    private void search(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Boston Fern", "Ferns", "12.5", 20);
        steps.aPlant("Areca Palm", "Palms", "20", 5);
        steps.openList();
        steps.searchPartialButton("Boston Fern", true);
        steps.listShows("Boston Fern");
        steps.searchPartialEnter("Areca Palm", false);
        steps.listShows("Areca Palm");
        steps.searchButton("zzz");
        steps.listPageShows("No plants found");
        steps.reset();
        steps.searchEmpty();
        steps.summaryStartsAtFirst();
    }

    private void filter(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Boston Fern", "Ferns", "12.5", 20);
        steps.aPlant("Areca Palm", "Palms", "20", 5);
        steps.aPlant("Cactus", "Desert", "8", 3);
        steps.openList();
        steps.filterOptions();
        steps.filter("Ferns");
        steps.showsOnly("Boston Fern");
        steps.filter("All Indoor");
        steps.listShows("Boston Fern");
        steps.listShows("Areca Palm");
        steps.filter("All Outdoor");
        steps.showsOnly("Cactus");
    }

    private void sort(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.differentPlants(5);
        steps.openList();
        steps.namesAscending();
        steps.sort("Name");
        steps.namesAscending();
        steps.ascendingArrow("Name");
        steps.sort("Name");
        steps.namesDescending();
        steps.descendingArrow("Name");
        steps.sort("Price");
        steps.pricesAscending();
        steps.ascendingArrow("Price");
        steps.sort("Price");
        steps.pricesDescending();
        steps.sort("Quantity");
        steps.quantitiesAscending();
        steps.sort("Quantity");
        steps.quantitiesDescending();
        steps.clickColumn("Category");
        steps.clickColumn("Actions");
        steps.descendingArrow("Quantity");
        steps.reset();
        steps.namesAscending();
        steps.summaryStartsAtFirst();
    }

    private void lowBadge(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Zero Qty", "Ferns", "5", 0);
        steps.aPlant("Four Qty", "Ferns", "5", 4);
        steps.aPlant("Five Qty", "Ferns", "5", 5);
        steps.aPlant("Six Qty", "Ferns", "5", 6);
        steps.openList();
        steps.lowBadge("Zero Qty");
        steps.lowBadge("Four Qty");
        steps.noLowBadge("Five Qty");
        steps.noLowBadge("Six Qty");
    }

    private void addValid(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.openList();
        steps.openAdd();
        steps.saveNew("Boston Fern", "Ferns", "12.5", "20");
        steps.pageShows("Plant created successfully");
        steps.addressContains("/admin/plants");
        steps.rowShows("Boston Fern", "12.50", "20");
    }

    private void nameRules(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.openList();
        steps.openAdd();
        steps.saveEmpty("Ferns", "5", "1");
        steps.pageShows("Plant name is required");
        steps.saveLength(2, "Ferns", "5", "1");
        steps.pageShows("Plant name must be between 3 and 25 characters");
        steps.saveLength(26, "Ferns", "5", "1");
        steps.pageShows("Plant name must be between 3 and 25 characters");
        steps.saveLength(3, "Ferns", "5", "1");
        steps.pageShows("Plant created successfully");
        steps.openAdd();
        steps.saveLength(25, "Ferns", "5", "1");
        steps.pageShows("Plant created successfully");
    }

    private void duplicateName(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Boston Fern", "Ferns", "10", 5);
        steps.openList();
        steps.openAdd();
        steps.saveDifferentCase("Boston Fern", "Ferns", "10", "5");
        steps.pageShows("Plant name already exists");
        steps.notAddedAgain("Boston Fern");
    }

    private void priceRules(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.openList();
        steps.openAdd();
        steps.saveNew("Zero Price", "Ferns", "0", "1");
        steps.pageShows("Price must be greater than 0");
        steps.saveNew("Over Price", "Ferns", "10000.01", "1");
        steps.pageShows("Price cannot exceed 10000.00");
        steps.saveNew("Long Price", "Ferns", "10.555", "1");
        steps.pageShows("Price can have at most 2 decimal places");
        steps.saveNew("Cent Price", "Ferns", "0.01", "1");
        steps.pageShows("Plant created successfully");
        steps.rowShows("Cent Price", "0.01", "1");
        steps.openAdd();
        steps.saveNew("Max Price", "Ferns", "10000", "1");
        steps.pageShows("Plant created successfully");
        steps.rowShows("Max Price", "10,000.00", "1");
        steps.openAdd();
        steps.saveNew("Trailing Price", "Ferns", "10.500", "1");
        steps.pageShows("Plant created successfully");
        steps.rowShows("Trailing Price", "10.50", "1");
    }

    private void priceText(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.openList();
        steps.openAdd();
        steps.saveNew("Empty Price", "Ferns", "", "1");
        steps.pageShows("Price is required");
        steps.saveNew("Word Price", "Ferns", "abc", "1");
        steps.pageShows("Price must be a number");
    }

    private void quantityRules(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.openList();
        steps.openAdd();
        steps.saveNew("Empty Qty", "Ferns", "5", "");
        steps.pageShows("Quantity is required");
        steps.saveNew("Minus Qty", "Ferns", "5", "-1");
        steps.pageShows("Quantity cannot be negative");
        steps.saveNew("Decimal Qty", "Ferns", "5", "2.5");
        steps.pageShows("Quantity must be a whole number");
        steps.saveNew("Zero Qty", "Ferns", "5", "0");
        steps.pageShows("Plant created successfully");
        steps.lowBadge("Zero Qty");
    }

    private void categoryDropdown(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.openList();
        steps.openAdd();
        steps.dropdownStarts("Select a category");
        steps.dropdownGroups();
        steps.saveNew("No Category", "", "5", "1");
        steps.pageShows("Category is required");
    }

    private void editPlant(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Boston Fern", "Ferns", "12.5", 20);
        steps.openList();
        steps.openEdit("Boston Fern");
        steps.priceField("12.50");
        steps.changePriceAndQuantity("15.25", "8");
        steps.saveForm();
        steps.pageShows("Plant updated successfully");
        steps.rowShows("Boston Fern", "15.25", "8");
        steps.openEditAddress("99999");
        steps.pageShows("Plant not found");
        steps.openEdit("Boston Fern");
        steps.cancelForm();
        steps.addressContains("/admin/plants");
        steps.rowShows("Boston Fern", "15.25", "8");
    }

    private void deletePlant(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Temp Plant", "Ferns", "5", 1);
        steps.openList();
        steps.startDelete("Temp Plant");
        steps.deleteDialog("Temp Plant");
        steps.cancelDelete();
        steps.listShows("Temp Plant");
        steps.startDelete("Temp Plant");
        steps.confirmDelete();
        steps.listPageShows("Plant deleted successfully");
        steps.plantIsGone("Temp Plant");
    }

    private void deleteWithSales(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Sold Plant", "Ferns", "5", 4);
        steps.plantHasASale("Sold Plant");
        steps.openList();
        steps.startDelete("Sold Plant");
        steps.deleteDialog("Sold Plant");
        steps.confirmDelete();
        steps.listPageShows("Plant cannot be deleted because it has sales records.");
        steps.listShows("Sold Plant");
    }

    private void addPage(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.openList();
        steps.openAdd();
        steps.heading("Add Plant");
        steps.fieldOrder();
        steps.plainText();
        steps.dropdownStarts("Select a category");
        steps.dropdownGroups();
        steps.breadcrumb();
        steps.addressContains("/admin/plants");
        steps.openAdd();
        steps.cancelForm();
        steps.addressContains("/admin/plants");
    }

    private void noSubCategories(UiSteps steps) {
        steps.anAdminToken();
        // the message only shows when the whole database has no sub-categories; other members' tests create some,
        // and we never delete their data, so on a shared database this case is skipped instead of run
        steps.noSubCategoriesInDatabase();
        steps.mainCategoriesOnly();
        steps.openList();
        steps.openAdd();
        steps.pageShows("No sub-categories yet. Create one in Categories first.");
        steps.categoriesLink();
        steps.addressContains("/admin/categories");
    }

    private void unknownEdit(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.openList();
        steps.openEditAddress("99999");
        steps.pageShows("Plant not found");
        steps.formHidden();
        steps.backToPlants();
        steps.addressContains("/admin/plants");
        steps.openEditAddress("abc");
        steps.pageShows("Plant not found");
        steps.formHidden();
    }

    private void thousands(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Big Fern", "Ferns", "1250.5", 1234);
        steps.aPlant("Max Price Fern", "Ferns", "10000", 6);
        steps.openList();
        steps.rowShows("Big Fern", "1,250.50", "1,234");
        steps.rowShows("Max Price Fern", "10,000.00", "6");
        steps.openEdit("Big Fern");
        steps.priceField("1250.50");
    }

    private void addressKeepsState(UiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.manyPlants(25, "Boston Fern", "12.5", 20);
        steps.openList();
        steps.sort("Price");
        steps.sort("Price");
        steps.openPage("2");
        steps.addressKeepsSortAndPage();
        steps.descendingArrow("Price");
        steps.refresh();
        steps.addressKeepsSortAndPage();
        steps.summaryPage2();
        steps.back();
        steps.forward();
        steps.addressKeepsSortAndPage();
        steps.filter("Ferns");
        steps.searchButton("FERN");
        steps.reset();
        steps.searchEmpty();
        steps.filterIsAll();
        steps.namesAscending();
        steps.summaryPage1();
    }

    private WebDriver newDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1440,1200");
        options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
        if (Boolean.parseBoolean(System.getProperty("qa.chrome.noSandbox", "false"))) {
            options.addArguments("--no-sandbox");
        }
        return new ChromeDriver(options);
    }

    private String prefix() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        char[] letters = new char[3];
        for (int i = 0; i < letters.length; i++) {
            letters[i] = (char) ('a' + random.nextInt(26));
        }
        return new String(letters);
    }
}
