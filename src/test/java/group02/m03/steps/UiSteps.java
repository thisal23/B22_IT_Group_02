package group02.m03.steps;

import group02.m03.Config;
import group02.m03.TestContext;
import group02.m03.api.PlantData;
import group02.m03.pages.LoginPage;
import group02.m03.pages.PlantFormPage;
import group02.m03.pages.PlantListPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UiSteps {

    private final TestContext context;
    private final PlantData data;

    public UiSteps(TestContext context) {
        this.context = context;
        this.data = new PlantData(context);
    }

    @When("the admin opens the plant list")
    public void openList() {
        LoginPage login = new LoginPage(context.driver);
        login.open();
        login.login(Config.adminUsername(), Config.adminPassword());
        new PlantListPage(context.driver).open();
    }

    @When("the admin searches for {string} and presses Search")
    public void searchButton(String keyword) {
        new PlantListPage(context.driver).searchAndClick(searchWord(keyword));
    }

    @When("the admin searches for {string} and presses Enter")
    public void searchEnter(String keyword) {
        new PlantListPage(context.driver).searchAndEnter(keyword);
    }

    @When("the admin resets the plant list")
    public void reset() {
        new PlantListPage(context.driver).reset();
    }

    @When("the admin filters the plant list by {string}")
    public void filter(String option) {
        new PlantListPage(context.driver).filter(filterOption(option));
    }

    @When("the admin sorts by the {string} column")
    public void sort(String column) {
        new PlantListPage(context.driver).clickHeader(column);
    }

    @When("the admin clicks the {string} column")
    public void clickColumn(String column) {
        new PlantListPage(context.driver).clickHeader(column);
    }

    @When("the admin opens page {string}")
    public void openPage(String page) {
        new PlantListPage(context.driver).openPage(page);
    }

    @When("the admin opens the add plant page")
    public void openAdd() {
        new PlantFormPage(context.driver).openAdd();
    }

    @When("the admin saves a new plant with an empty name in {string} with price {string} and quantity {string}")
    public void saveEmpty(String category, String price, String quantity) {
        context.lastName = "";
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill("", data.category(category), price, quantity);
        form.save();
    }

    @When("the admin saves a new plant named {string} in {string} with price {string} and quantity {string}")
    public void saveNew(String name, String category, String price, String quantity) {
        context.lastName = data.plant(name);
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill(context.lastName, category.isBlank() ? null : data.category(category), price, quantity);
        form.save();
        data.rememberIfExists(context.lastName);
    }

    @When("the admin saves a new plant named {string} in a different letter case in {string} with price {string} and quantity {string}")
    public void saveDifferentCase(String name, String category, String price, String quantity) {
        context.lastName = data.plant(name).toUpperCase();
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill(context.lastName, data.category(category), price, quantity);
        form.save();
        data.rememberIfExists(data.plant(name));
    }

    @When("the admin saves a new plant with a name of {int} characters in {string} with price {string} and quantity {string}")
    public void saveLength(int length, String category, String price, String quantity) {
        context.lastName = letters(length);
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill(context.lastName, data.category(category), price, quantity);
        form.save();
        data.rememberIfExists(context.lastName);
    }

    @When("the admin opens the edit page for {string}")
    public void openEdit(String name) {
        new PlantFormPage(context.driver).openEdit(String.valueOf(data.plantId(name)));
    }

    @When("the admin opens the edit address {string}")
    public void openEditAddress(String id) {
        new PlantFormPage(context.driver).openEdit(id);
    }

    @When("the admin changes the price to {string} and the quantity to {string}")
    public void changePriceAndQuantity(String price, String quantity) {
        PlantFormPage form = new PlantFormPage(context.driver);
        form.setPrice(price);
        form.setQuantity(quantity);
    }

    @When("the admin saves the plant form")
    public void saveForm() {
        new PlantFormPage(context.driver).save();
    }

    @When("the admin cancels the plant form")
    public void cancelForm() {
        new PlantFormPage(context.driver).cancel();
    }

    @When("the admin starts deleting {string}")
    public void startDelete(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        list.searchAndClick(data.plant(name));
        list.startDelete(data.plant(name));
    }

    @When("the admin cancels the delete dialog")
    public void cancelDelete() {
        new PlantListPage(context.driver).cancelDialog();
    }

    @When("the admin confirms the delete dialog")
    public void confirmDelete() {
        new PlantListPage(context.driver).confirmDialog();
    }

    @When("the admin clicks the Plants breadcrumb")
    public void breadcrumb() {
        new PlantFormPage(context.driver).clickBreadcrumb();
    }

    @When("the admin clicks Back to Plants")
    public void backToPlants() {
        new PlantFormPage(context.driver).clickBackToPlants();
    }

    @When("the admin clicks the Categories link")
    public void categoriesLink() {
        new PlantFormPage(context.driver).clickCategoriesLink();
    }

    @When("the admin refreshes the page")
    public void refresh() {
        new PlantListPage(context.driver).refresh();
    }

    @When("the admin goes back")
    public void back() {
        new PlantListPage(context.driver).back();
    }

    @When("the admin goes forward")
    public void forward() {
        new PlantListPage(context.driver).forward();
    }

    @Then("the plant table has the columns Name, Category, Price, Quantity and Actions")
    public void columns() {
        String headers = String.join(" ", new PlantListPage(context.driver).headers());
        assertTrue(headers.contains("Name"));
        assertTrue(headers.contains("Category"));
        assertTrue(headers.contains("Price"));
        assertTrue(headers.contains("Quantity"));
        assertTrue(headers.contains("Actions"));
        assertFalse(headers.matches("(?i).*\\bID\\b.*"));
    }

    @Then("the plant list shows {int} rows")
    public void rowCount(int rows) {
        assertEquals(rows, new PlantListPage(context.driver).rowCount());
    }

    @Then("the visible plant names are in ascending order")
    public void namesAscending() {
        assertOrdered(new PlantListPage(context.driver).column("Name"), true, false);
    }

    @Then("the visible plant names are in descending order")
    public void namesDescending() {
        assertOrdered(new PlantListPage(context.driver).column("Name"), false, false);
    }

    @Then("the visible prices are in ascending order")
    public void pricesAscending() {
        assertOrdered(new PlantListPage(context.driver).column("Price"), true, true);
    }

    @Then("the visible prices are in descending order")
    public void pricesDescending() {
        assertOrdered(new PlantListPage(context.driver).column("Price"), false, true);
    }

    @Then("the visible quantities are in ascending order")
    public void quantitiesAscending() {
        assertOrdered(numbers(new PlantListPage(context.driver).column("Quantity")), true);
    }

    @Then("the visible quantities are in descending order")
    public void quantitiesDescending() {
        assertOrdered(numbers(new PlantListPage(context.driver).column("Quantity")), false);
    }

    @Then("the {string} column shows an ascending arrow")
    public void ascendingArrow(String column) {
        assertTrue(isAscending(new PlantListPage(context.driver).headerState(column)), column);
    }

    @Then("the {string} column shows a descending arrow")
    public void descendingArrow(String column) {
        assertTrue(isDescending(new PlantListPage(context.driver).headerState(column)), column);
    }

    @Then("the sort arrow stays on Name")
    public void arrowStaysOnName() {
        String name = new PlantListPage(context.driver).headerState("Name").toLowerCase();
        String category = new PlantListPage(context.driver).headerState("Category").toLowerCase();
        assertTrue(isAscending(name) || name.contains("name"));
        assertFalse(isAscending(category) || isDescending(category));
    }

    @Then("the summary shows page 1")
    public void summaryPage1() {
        String summary = summary();
        assertTrue(summary.contains("Showing 1-10 of") && summary.contains("plants"), summary);
    }

    @Then("the summary starts at the first plant")
    public void summaryStartsAtFirst() {
        String summary = summary();
        assertTrue(summary.startsWith("Showing 1") && summary.contains("plants"), summary);
    }

    @Then("the summary shows page 2")
    public void summaryPage2() {
        String summary = summary();
        assertTrue(summary.contains("Showing 11-") && summary.contains("plants"), summary);
    }

    @Then("the row for {string} shows price {string} and quantity {string}")
    public void rowShows(String name, String price, String quantity) {
        PlantListPage list = new PlantListPage(context.driver);
        list.searchAndClick(data.plant(name));
        String row = list.rowText(data.plant(name));
        assertTrue(row.contains(price), row);
        assertTrue(row.contains(quantity), row);
    }

    @Then("the category cell for {string} shows {string} and {string}")
    public void categoryCell(String name, String sub, String main) {
        PlantListPage list = new PlantListPage(context.driver);
        String cell = list.categoryCell(data.plant(name));
        assertTrue(cell.contains(data.category(sub)), cell);
        assertTrue(cell.contains(data.category(main)), cell);
        String color = list.secondaryCategoryColor(data.plant(name));
        if (!color.isBlank()) {
            assertTrue(isGrey(color), color);
        }
    }

    @Then("the row for {string} has Edit and Delete")
    public void rowActions(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        assertTrue(list.hasAction(data.plant(name), "Edit"));
        assertTrue(list.hasAction(data.plant(name), "Delete"));
    }

    @Then("the page has an Add Plant button")
    public void addButton() {
        assertTrue(new PlantListPage(context.driver).hasAddPlant());
    }

    @Then("the plant list shows {string}")
    public void listShows(String name) {
        String row = new PlantListPage(context.driver).rowText(data.plant(name));
        assertTrue(row.contains(data.plant(name)));
    }

    @Then("the page shows {string}")
    public void pageShows(String text) {
        String page = new PlantFormPage(context.driver).waitForText(text);
        assertTrue(page.contains(text), page);
    }

    @Then("the list page shows {string}")
    public void listPageShows(String text) {
        String page = new PlantListPage(context.driver).pageText();
        assertTrue(page.contains(text), page);
    }

    @Then("the search box is empty")
    public void searchEmpty() {
        assertEquals("", new PlantListPage(context.driver).searchValue());
    }

    @Then("the category filter includes All, then All Indoor, Ferns, Palms, All Outdoor and Desert")
    public void filterOptions() {
        List<String> options = new PlantListPage(context.driver).filterOptions();
        assertEquals("All", options.get(0));
        String indoor = "All " + data.category("Indoor");
        String outdoor = "All " + data.category("Outdoor");
        int allIndoor = options.indexOf(indoor);
        int ferns = options.indexOf(data.category("Ferns"));
        int palms = options.indexOf(data.category("Palms"));
        int allOutdoor = options.indexOf(outdoor);
        int desert = options.indexOf(data.category("Desert"));
        assertTrue(allIndoor > 0 && ferns > allIndoor && palms > ferns, options.toString());
        assertTrue(allOutdoor > 0 && desert > allOutdoor, options.toString());
    }

    @Then("the plant list shows only {string}")
    public void showsOnly(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        assertEquals(1, list.rowCount());
        assertTrue(list.rowText(data.plant(name)).contains(data.plant(name)));
    }

    @Then("the row for {string} shows a Low badge")
    public void lowBadge(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        list.searchAndClick(data.plant(name));
        assertTrue(list.rowText(data.plant(name)).contains("Low"));
    }

    @Then("the row for {string} does not show a Low badge")
    public void noLowBadge(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        list.searchAndClick(data.plant(name));
        assertFalse(list.rowText(data.plant(name)).contains("Low"));
    }

    @Then("the address contains {string}")
    public void addressContains(String part) {
        String url = context.driver.getCurrentUrl();
        assertTrue(url.contains(part), url);
    }

    @Then("the plant {string} was not added again")
    public void notAddedAgain(String name) {
        new PlantListPage(context.driver).searchAndClick(data.plant(name));
        assertEquals(1, new PlantListPage(context.driver).rowCount());
    }

    @Then("the add plant heading is {string}")
    public void heading(String expected) {
        assertEquals(expected, new PlantFormPage(context.driver).heading());
    }

    @Then("the fields are Plant Name, Category, Price and Quantity and each is mandatory")
    public void fieldOrder() {
        List<String> labels = new PlantFormPage(context.driver).labels();
        int name = indexOf(labels, "Plant Name");
        int category = indexOf(labels, "Category");
        int price = indexOf(labels, "Price");
        int quantity = indexOf(labels, "Quantity");
        assertTrue(name < category && category < price && price < quantity, labels.toString());
        assertTrue(labels.get(name).contains("*"));
        assertTrue(labels.get(category).contains("*"));
        assertTrue(labels.get(price).contains("*"));
        assertTrue(labels.get(quantity).contains("*"));
    }

    @Then("Price and Quantity are plain text fields")
    public void plainText() {
        PlantFormPage form = new PlantFormPage(context.driver);
        assertEquals("text", form.fieldType("Price"));
        assertEquals("text", form.fieldType("Quantity"));
    }

    @Then("the category dropdown starts with {string}")
    public void dropdownStarts(String first) {
        assertEquals(first, new PlantFormPage(context.driver).categoryOptions().get(0));
    }

    @Then("the category dropdown lists Ferns, Palms and Desert under Indoor and Outdoor")
    public void dropdownGroups() {
        PlantFormPage form = new PlantFormPage(context.driver);
        List<String> options = form.categoryOptions();
        assertTrue(options.contains(data.category("Ferns")));
        assertTrue(options.contains(data.category("Palms")));
        assertTrue(options.contains(data.category("Desert")));
        assertFalse(options.contains(data.category("Indoor")));
        assertFalse(options.contains(data.category("Outdoor")));
        List<String> groups = form.categoryGroups();
        if (!groups.isEmpty()) {
            assertTrue(groups.contains(data.category("Indoor")), groups.toString());
            assertTrue(groups.contains(data.category("Outdoor")), groups.toString());
        }
    }

    @Then("the price field shows two decimals for {string}")
    public void priceField(String expected) {
        String value = new PlantFormPage(context.driver).fieldValue("Price").replace(",", "");
        assertEquals(expected, value);
    }

    @Then("the edit form is not shown")
    public void formHidden() {
        assertFalse(new PlantFormPage(context.driver).formVisible());
    }

    @Then("the delete dialog asks to delete {string} and offers Cancel and Delete")
    public void deleteDialog(String name) {
        String text = new PlantListPage(context.driver).confirmationText();
        assertTrue(text.contains("Are you sure you want to delete the plant"), text);
        assertTrue(text.contains(data.plant(name)), text);
        assertTrue(text.contains("Cancel"), text);
        assertTrue(text.contains("Delete"), text);
    }

    @Then("the address keeps the price sort and page 2")
    public void addressKeepsSortAndPage() {
        String url = context.driver.getCurrentUrl().toLowerCase();
        assertTrue(url.contains("price"), url);
        assertTrue(url.contains("2"), url);
    }

    @Then("the category filter is All")
    public void filterIsAll() {
        assertEquals("All", new PlantListPage(context.driver).selectedFilter());
    }

    private String searchWord(String keyword) {
        if ("zzz".equals(keyword)) {
            return context.prefix + "zzz";
        }
        return keyword;
    }

    private String filterOption(String option) {
        if (option.startsWith("All ")) {
            return "All " + data.category(option.substring(4));
        }
        return data.category(option);
    }

    private String summary() {
        return new PlantListPage(context.driver).summary().replace('–', '-').replace('—', '-');
    }

    private int indexOf(List<String> labels, String startsWith) {
        for (int i = 0; i < labels.size(); i++) {
            if (labels.get(i).startsWith(startsWith)) {
                return i;
            }
        }
        return -1;
    }

    private void assertOrdered(List<String> values, boolean ascending, boolean numeric) {
        if (numeric) {
            assertOrdered(values.stream().map(value -> value.replace(",", "")).map(Double::valueOf).toList(), ascending);
            return;
        }
        for (int i = 1; i < values.size(); i++) {
            int compared = values.get(i - 1).compareToIgnoreCase(values.get(i));
            if (ascending) {
                assertTrue(compared <= 0, values.toString());
            } else {
                assertTrue(compared >= 0, values.toString());
            }
        }
    }

    private void assertOrdered(List<? extends Comparable<?>> values, boolean ascending) {
        for (int i = 1; i < values.size(); i++) {
            int compared = compare(values.get(i - 1), values.get(i));
            if (ascending) {
                assertTrue(compared <= 0, values.toString());
            } else {
                assertTrue(compared >= 0, values.toString());
            }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private int compare(Comparable left, Comparable right) {
        return left.compareTo(right);
    }

    private List<Long> numbers(List<String> cells) {
        return cells.stream().map(this::leadingNumber).toList();
    }

    private long leadingNumber(String text) {
        Matcher matcher = Pattern.compile("-?\\d[\\d,]*").matcher(text);
        if (!matcher.find()) {
            throw new AssertionError("No quantity in " + text);
        }
        return Long.parseLong(matcher.group().replace(",", ""));
    }

    private boolean isAscending(String state) {
        String value = state.toLowerCase();
        return value.contains("ascending") || value.contains("asc") || value.contains("up")
                || state.contains("▲") || state.contains("↑");
    }

    private boolean isDescending(String state) {
        String value = state.toLowerCase();
        return value.contains("descending") || value.contains("desc") || value.contains("down")
                || state.contains("▼") || state.contains("↓");
    }

    private boolean isGrey(String cssColor) {
        Matcher matcher = Pattern.compile("(\\d+)").matcher(cssColor);
        int[] rgb = new int[3];
        int found = 0;
        while (matcher.find() && found < 3) {
            rgb[found++] = Integer.parseInt(matcher.group());
        }
        if (found < 3) {
            return false;
        }
        int spread = Math.max(rgb[0], Math.max(rgb[1], rgb[2])) - Math.min(rgb[0], Math.min(rgb[1], rgb[2]));
        return spread <= 30 && rgb[0] < 180;
    }

    private String letters(int length) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < length; i++) {
            name.append((char) ('a' + random.nextInt(26)));
        }
        return name.toString();
    }
}
