package group02.m03.steps;

import group02.m03.TestContext;
import group02.m03.api.PlantApi;
import io.cucumber.java.en.When;

import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.fail;

public class PlantApiCaseSteps {

    @When("I execute API case {string}")
    public void executeApiCase(String caseId) {
        TestContext context = new TestContext();
        context.prefix = prefix();
        ApiSteps steps = new ApiSteps(context);
        try {
            switch (caseId) {
                case "PM-API-01" -> createValidPlant(steps);
                case "PM-API-02" -> createNameBoundaries(steps);
                case "PM-API-03" -> rejectNameLength(steps);
                case "PM-API-04" -> rejectDuplicateAndTrimName(steps);
                case "PM-API-05" -> createPriceBoundaries(steps);
                case "PM-API-06" -> rejectBadPrices(steps);
                case "PM-API-07" -> quantityRules(steps);
                case "PM-API-08" -> categoryRules(steps);
                case "PM-API-09" -> defaultList(steps);
                case "PM-API-10" -> searchAndFilter(steps);
                case "PM-API-11" -> sortAndInvalidList(steps);
                case "PM-API-12" -> readOnePlant(steps);
                case "PM-API-13" -> updatePlant(steps);
                case "PM-API-14" -> rejectBadUpdate(steps);
                case "PM-API-15" -> deletePlant(steps);
                default -> fail("Unknown API test case: " + caseId);
            }
        } finally {
            new PlantApi().removeCreated(context);
        }
    }

    private void createValidPlant(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.createPlant("Boston Fern", "Ferns", "12.5", "20");
        steps.responseStatus(201);
        steps.messageIs("Plant created successfully");
        steps.savedPrice("12.50");
        steps.readBack("12.50", 20);
    }

    private void createNameBoundaries(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.createNameOfLength(3, "Ferns", "5", "1");
        steps.responseStatus(201);
        steps.messageIs("Plant created successfully");
        steps.savedNameJustSent();
        steps.createNameOfLength(25, "Ferns", "5", "1");
        steps.responseStatus(201);
        steps.messageIs("Plant created successfully");
        steps.savedNameJustSent();
    }

    private void rejectNameLength(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.createEmptyName("Ferns", "5", "1");
        steps.responseStatus(400);
        steps.messageIs("Validation failed");
        steps.fieldError("name", "Plant name is required");
        steps.createNameOfLength(2, "Ferns", "5", "1");
        steps.responseStatus(400);
        steps.messageIs("Validation failed");
        steps.fieldError("name", "Plant name must be between 3 and 25 characters");
        steps.createNameOfLength(26, "Ferns", "5", "1");
        steps.responseStatus(400);
        steps.messageIs("Validation failed");
        steps.fieldError("name", "Plant name must be between 3 and 25 characters");
    }

    private void rejectDuplicateAndTrimName(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Boston Fern", "Ferns", "10", 5);
        steps.createDifferentCase("Boston Fern", "Ferns", "10", "5");
        steps.responseStatus(409);
        steps.fieldError("name", "Plant name already exists");
        steps.createTrimmed("Boston Fern", "Ferns", "10", "5");
        steps.responseStatus(409);
        steps.fieldError("name", "Plant name already exists");
        steps.createTrimmed("Palm Leaf", "Ferns", "10", "5");
        steps.responseStatus(201);
        steps.messageIs("Plant created successfully");
        steps.savedNameTrimmed();
        steps.readBack("10.00", 5);
    }

    private void createPriceBoundaries(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.createPlant("Cent Plant", "Ferns", "0.01", "1");
        steps.responseStatus(201);
        steps.savedPrice("0.01");
        steps.readBack("0.01", 1);
        steps.createPlant("Max Plant", "Ferns", "10000", "1");
        steps.responseStatus(201);
        steps.savedPrice("10000.00");
        steps.createPlant("Max Again", "Ferns", "10000.00", "1");
        steps.responseStatus(201);
        steps.savedPrice("10000.00");
        steps.createPlant("Trailing Plant", "Ferns", "10.500", "1");
        steps.responseStatus(201);
        steps.savedPrice("10.50");
        steps.createPriceAsText("Text Price", "Ferns", "7.00", "1");
        steps.responseStatus(201);
        steps.savedPrice("7.00");
        steps.createPlant("Plain Price", "Ferns", "12.5", "1");
        steps.responseStatus(201);
        steps.savedPrice("12.50");
    }

    private void rejectBadPrices(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.createWithoutPrice("No Price", "Ferns", "1");
        steps.responseStatus(400);
        steps.messageIs("Validation failed");
        steps.fieldError("price", "Price is required");
        steps.createPlant("Bad Price", "Ferns", "abc", "1");
        steps.responseStatus(400);
        steps.fieldError("price", "Price must be a number");
        steps.createPlant("Zero Price", "Ferns", "0", "1");
        steps.responseStatus(400);
        steps.messageIs("Validation failed");
        steps.fieldError("price", "Price must be greater than 0");
        steps.createPlant("Minus Price", "Ferns", "-1", "1");
        steps.responseStatus(400);
        steps.fieldError("price", "Price must be greater than 0");
        steps.createPlant("Over Price", "Ferns", "10000.01", "1");
        steps.responseStatus(400);
        steps.fieldError("price", "Price cannot exceed 10000.00");
        steps.createPlant("Long Price", "Ferns", "10.555", "1");
        steps.responseStatus(400);
        steps.fieldError("price", "Price can have at most 2 decimal places");
    }

    private void quantityRules(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.createPlant("Zero Qty", "Ferns", "5", "0");
        steps.responseStatus(201);
        steps.messageIs("Plant created successfully");
        steps.createWithoutQuantity("No Qty", "Ferns", "5");
        steps.responseStatus(400);
        steps.messageIs("Validation failed");
        steps.fieldError("quantity", "Quantity is required");
        steps.createPlant("Minus Qty", "Ferns", "5", "-1");
        steps.responseStatus(400);
        steps.fieldError("quantity", "Quantity cannot be negative");
        steps.createPlant("Decimal Qty", "Ferns", "5", "2.5");
        steps.responseStatus(400);
        steps.fieldError("quantity", "Quantity must be a whole number");
        steps.createPlant("Text Qty", "Ferns", "5", "abc");
        steps.responseStatus(400);
        steps.fieldError("quantity", "Quantity must be a whole number");
        steps.createQuantityAsText("Text Number", "Ferns", "5", "3");
        steps.responseStatus(201);
        steps.messageIs("Plant created successfully");
    }

    private void categoryRules(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.createWithoutCategory("No Category", "5", "1");
        steps.responseStatus(400);
        steps.messageIs("Validation failed");
        steps.fieldError("categoryId", "Category is required");
        steps.createWithCategoryId("Bad Category", "abc", "5", "1");
        steps.responseStatus(400);
        steps.fieldError("categoryId", "Category must be a valid category ID");
        steps.createWithCategoryId("Missing Category", "99999", "5", "1");
        steps.responseStatus(400);
        steps.fieldError("categoryId", "Category not found");
        steps.createInMainCategory("Main Category", "Indoor", "5", "1");
        steps.responseStatus(400);
        steps.fieldError("categoryId", "Category must be a sub-category");
    }

    private void defaultList(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.manyPlants(12, "Boston Fern", "12.5", 20);
        steps.listPlants();
        steps.responseStatus(200);
        steps.messageIs("Plants retrieved successfully");
        steps.listSize(10);
        steps.sortedByName();
        steps.twoDecimals();
        steps.listFields();
    }

    private void searchAndFilter(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Boston Fern", "Ferns", "12.5", 20);
        steps.aPlant("Areca Palm", "Palms", "20", 5);
        steps.aPlant("Cactus", "Desert", "8", 3);
        steps.listSearchOwnPlant("Boston Fern");
        steps.responseStatus(200);
        steps.listContains("Boston Fern");
        steps.listCategory("Ferns");
        steps.responseStatus(200);
        steps.listContainsOnly("Boston Fern");
        steps.everyPlantInCategory("Ferns");
        steps.listCategory("Indoor");
        steps.responseStatus(200);
        steps.listContains("Boston Fern");
        steps.listContains("Areca Palm");
        steps.everyPlantUnderMain("Indoor");
        steps.listSearch("zzz");
        steps.responseStatus(200);
        steps.listEmpty();
    }

    private void sortAndInvalidList(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.differentPlants(5);
        steps.listSorted("price", "desc");
        steps.responseStatus(200);
        steps.sortedBy("price", "desc");
        steps.listSorted("quantity", "asc");
        steps.responseStatus(200);
        steps.sortedBy("quantity", "asc");
        steps.listSorted("name", "desc");
        steps.responseStatus(200);
        steps.sortedBy("name", "desc");
        steps.listRaw("sortBy=abc");
        steps.responseStatus(400);
        steps.messageIs("Invalid sortBy value. Allowed: name, price, quantity");
        steps.listRaw("sortDir=up");
        steps.responseStatus(400);
        steps.messageIs("Invalid sortDir value. Allowed: asc, desc");
        steps.listRaw("page=0");
        steps.responseStatus(400);
        steps.messageIs("Page must be 1 or greater");
        steps.listRaw("size=101");
        steps.responseStatus(400);
        steps.messageIs("Size must be between 1 and 100");
        steps.listRaw("page=999");
        steps.responseStatus(200);
        steps.listEmpty();
    }

    private void readOnePlant(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Boston Fern", "Ferns", "12.5", 20);
        steps.readPlant("Boston Fern");
        steps.responseStatus(200);
        steps.onePlantFields();
        steps.savedPrice("12.50");
        steps.readPlantId(99999);
        steps.responseStatus(404);
        steps.messageIs("Plant not found");
    }

    private void updatePlant(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Boston Fern", "Ferns", "12.5", 20);
        steps.aPlant("Areca Palm", "Palms", "20", 5);
        steps.updatePlant("Boston Fern", "Boston Fern", "15.25", "8", "Ferns");
        steps.responseStatus(200);
        steps.messageIs("Plant updated successfully");
        steps.savedPrice("15.25");
        steps.updatePlant("Boston Fern", "Fern King", "15.25", "8", "Ferns");
        steps.responseStatus(200);
        steps.messageIs("Plant updated successfully");
        steps.savedPrice("15.25");
        steps.updateMissing(99999, "Nobody", "5", "1", "Ferns");
        steps.responseStatus(404);
        steps.messageIs("Plant not found");
    }

    private void rejectBadUpdate(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Boston Fern", "Ferns", "12.5", 20);
        steps.aPlant("Areca Palm", "Palms", "20", 5);
        steps.rememberOriginal("Boston Fern");
        steps.updateToOtherName("Boston Fern", "Areca Palm", "12.5", "20", "Ferns");
        steps.responseStatus(409);
        steps.fieldError("name", "Plant name already exists");
        steps.plantUnchanged("Boston Fern");
        steps.updatePlant("Boston Fern", "Boston Fern", "10000.01", "20", "Ferns");
        steps.responseStatus(400);
        steps.fieldError("price", "Price cannot exceed 10000.00");
        steps.plantUnchanged("Boston Fern");
        steps.updatePlant("Boston Fern", "Boston Fern", "12.5", "-1", "Ferns");
        steps.responseStatus(400);
        steps.fieldError("quantity", "Quantity cannot be negative");
        steps.plantUnchanged("Boston Fern");
        steps.updateMainCategory("Boston Fern", "12.5", "20", "Indoor");
        steps.responseStatus(400);
        steps.fieldError("categoryId", "Category must be a sub-category");
        steps.plantUnchanged("Boston Fern");
    }

    private void deletePlant(ApiSteps steps) {
        steps.anAdminToken();
        steps.standardCategories();
        steps.aPlant("Temp Plant", "Ferns", "5", 1);
        steps.aPlant("Sold Plant", "Ferns", "5", 4);
        steps.plantHasASale("Sold Plant");
        steps.deletePlant("Temp Plant");
        steps.responseStatus(200);
        steps.messageIs("Plant deleted successfully");
        steps.deletePlant("Sold Plant");
        steps.responseStatus(409);
        steps.messageIs("Plant cannot be deleted because it has sales records.");
        steps.readPlant("Sold Plant");
        steps.responseStatus(200);
        steps.deletePlant("Temp Plant");
        steps.responseStatus(404);
        steps.messageIs("Plant not found");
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
