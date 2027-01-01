package group02.m03.steps;

import group02.m03.TestConfig;
import group02.m03.TestContext;
import group02.m03.api.PlantData;
import group02.m03.pages.LoginPage;
import group02.m03.pages.PlantFormPage;
import group02.m03.pages.PlantListPage;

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
    private final ApiSteps api;

    public UiSteps(TestContext context) {
        this.context = context;
        this.data = new PlantData(context);
        this.api = new ApiSteps(context);
    }

    public void anAdminToken() {
        api.anAdminToken();
    }

    public void standardCategories() {
        api.standardCategories();
    }

    public void mainCategoriesOnly() {
        api.mainCategoriesOnly();
    }

    public void noSubCategoriesInDatabase() {
        int count = new group02.m03.api.PlantApi().subCategoryCount(context.token);
        org.junit.jupiter.api.Assumptions.assumeTrue(count == 0,
                "Skipped: needs a database with no sub-categories, this one has " + count
                        + " (run it on a fresh database)");
    }

    public void manyPlants(int count, String named, String price, int quantity) {
        api.manyPlants(count, named, price, quantity);
    }

    public void aPlant(String name, String category, String price, int quantity) {
        api.aPlant(name, category, price, quantity);
    }

    public void differentPlants(int count) {
        api.differentPlants(count);
    }

    public void plantHasASale(String name) {
        api.plantHasASale(name);
    }

    public void openList() {
        LoginPage login = new LoginPage(context.driver);
        login.open();
        login.login(TestConfig.adminUsername(), TestConfig.adminPassword());
        new PlantListPage(context.driver).open();
    }

    public void searchButton(String keyword) {
        new PlantListPage(context.driver).searchAndClick(searchWord(keyword));
    }

    public void searchEnter(String keyword) {
        new PlantListPage(context.driver).searchAndEnter(keyword);
    }

    /** Searches this test's own plant by part of its name (all but the last letter) in upper or lower case. */
    public void searchPartialButton(String name, boolean upperCase) {
        new PlantListPage(context.driver).searchAndClick(partOf(name, upperCase));
    }

    public void searchPartialEnter(String name, boolean upperCase) {
        new PlantListPage(context.driver).searchAndEnter(partOf(name, upperCase));
    }

    public void plantIsGone(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        list.searchAndClick(data.plant(name));
        String page = list.waitForPageText("No plants found");
        assertTrue(page.contains("No plants found"), page);
    }

    public void reset() {
        new PlantListPage(context.driver).reset();
    }

    public void filter(String option) {
        new PlantListPage(context.driver).filter(filterOption(option));
    }

    public void sort(String column) {
        new PlantListPage(context.driver).clickHeader(column);
    }

    public void clickColumn(String column) {
        new PlantListPage(context.driver).clickHeader(column);
    }

    public void openPage(String page) {
        new PlantListPage(context.driver).openPage(page);
    }

    public void openAdd() {
        new PlantFormPage(context.driver).openAdd();
    }

    public void saveEmpty(String category, String price, String quantity) {
        context.lastName = "";
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill("", data.category(category), price, quantity);
        form.save();
    }

    public void saveNew(String name, String category, String price, String quantity) {
        context.lastName = data.plant(name);
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill(context.lastName, category.isBlank() ? null : data.category(category), price, quantity);
        form.save();
        data.rememberIfExists(context.lastName);
    }

    public void saveDifferentCase(String name, String category, String price, String quantity) {
        context.lastName = data.plant(name).toUpperCase();
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill(context.lastName, data.category(category), price, quantity);
        form.save();
        data.rememberIfExists(data.plant(name));
    }

    public void saveLength(int length, String category, String price, String quantity) {
        context.lastName = letters(length);
        PlantFormPage form = new PlantFormPage(context.driver);
        form.fill(context.lastName, data.category(category), price, quantity);
        form.save();
        data.rememberIfExists(context.lastName);
    }

    public void openEdit(String name) {
        new PlantFormPage(context.driver).openEdit(String.valueOf(data.plantId(name)));
    }

    public void openEditAddress(String id) {
        new PlantFormPage(context.driver).openEdit(id);
    }

    public void changePriceAndQuantity(String price, String quantity) {
        PlantFormPage form = new PlantFormPage(context.driver);
        form.setPrice(price);
        form.setQuantity(quantity);
    }

    public void saveForm() {
        new PlantFormPage(context.driver).save();
    }

    public void cancelForm() {
        new PlantFormPage(context.driver).cancel();
    }

    public void startDelete(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        list.searchAndClick(data.plant(name));
        list.startDelete(data.plant(name));
    }

    public void cancelDelete() {
        new PlantListPage(context.driver).cancelDialog();
    }

    public void confirmDelete() {
        new PlantListPage(context.driver).confirmDialog();
    }

    public void breadcrumb() {
        new PlantFormPage(context.driver).clickBreadcrumb();
    }

    public void backToPlants() {
        new PlantFormPage(context.driver).clickBackToPlants();
    }

    public void categoriesLink() {
        new PlantFormPage(context.driver).clickCategoriesLink();
    }

    public void refresh() {
        new PlantListPage(context.driver).refresh();
    }

    public void back() {
        new PlantListPage(context.driver).back();
    }

    public void forward() {
        new PlantListPage(context.driver).forward();
    }

    public void columns() {
        String headers = String.join(" ", new PlantListPage(context.driver).headers());
        assertTrue(headers.contains("Name"));
        assertTrue(headers.contains("Category"));
        assertTrue(headers.contains("Price"));
        assertTrue(headers.contains("Quantity"));
        assertTrue(headers.contains("Actions"));
        assertFalse(headers.matches("(?i).*\\bID\\b.*"));
    }

    public void rowCount(int rows) {
        assertEquals(rows, new PlantListPage(context.driver).rowCount());
    }

    public void namesAscending() {
        eventually(() -> assertOrdered(new PlantListPage(context.driver).column("Name"), true, false));
    }

    public void namesDescending() {
        eventually(() -> assertOrdered(new PlantListPage(context.driver).column("Name"), false, false));
    }

    public void pricesAscending() {
        eventually(() -> assertOrdered(new PlantListPage(context.driver).column("Price"), true, true));
    }

    public void pricesDescending() {
        eventually(() -> assertOrdered(new PlantListPage(context.driver).column("Price"), false, true));
    }

    public void quantitiesAscending() {
        eventually(() -> assertOrdered(numbers(new PlantListPage(context.driver).column("Quantity")), true));
    }

    public void quantitiesDescending() {
        eventually(() -> assertOrdered(numbers(new PlantListPage(context.driver).column("Quantity")), false));
    }

    public void ascendingArrow(String column) {
        eventually(() -> assertTrue(isAscending(new PlantListPage(context.driver).headerState(column)), column));
    }

    public void descendingArrow(String column) {
        eventually(() -> assertTrue(isDescending(new PlantListPage(context.driver).headerState(column)), column));
    }

    public void arrowStaysOnName() {
        String name = new PlantListPage(context.driver).headerState("Name").toLowerCase();
        String category = new PlantListPage(context.driver).headerState("Category").toLowerCase();
        assertTrue(isAscending(name) || name.contains("name"));
        assertFalse(isAscending(category) || isDescending(category));
    }

    public void summaryPage1() {
        String summary = summary();
        assertTrue(summary.contains("Showing 1-10 of") && summary.contains("plants"), summary);
    }

    public void summaryStartsAtFirst() {
        String summary = summary();
        assertTrue(summary.startsWith("Showing 1") && summary.contains("plants"), summary);
    }

    public void summaryPage2() {
        String summary = summary();
        assertTrue(summary.contains("Showing 11-") && summary.contains("plants"), summary);
    }

    public void rowShows(String name, String price, String quantity) {
        PlantListPage list = new PlantListPage(context.driver);
        list.searchAndClick(data.plant(name));
        String row = list.rowText(data.plant(name));
        assertTrue(row.contains(price), row);
        assertTrue(row.contains(quantity), row);
    }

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

    public void rowActions(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        assertTrue(list.hasAction(data.plant(name), "Edit"));
        assertTrue(list.hasAction(data.plant(name), "Delete"));
    }

    public void addButton() {
        assertTrue(new PlantListPage(context.driver).hasAddPlant());
    }

    public void listShows(String name) {
        String row = new PlantListPage(context.driver).rowText(data.plant(name));
        assertTrue(row.contains(data.plant(name)));
    }

    public void pageShows(String text) {
        String page = new PlantFormPage(context.driver).waitForText(text);
        assertTrue(page.contains(text), "Expected \"" + text + "\" on the page, but it shows: " + page);
    }

    public void listPageShows(String text) {
        String page = new PlantListPage(context.driver).waitForPageText(text);
        assertTrue(page.contains(text), page);
    }

    public void searchEmpty() {
        assertEquals("", new PlantListPage(context.driver).searchValue());
    }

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

    public void showsOnly(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        assertEquals(1, list.rowCount());
        assertTrue(list.rowText(data.plant(name)).contains(data.plant(name)));
    }

    public void lowBadge(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        list.searchAndClick(data.plant(name));
        assertTrue(list.rowText(data.plant(name)).contains("Low"));
    }

    public void noLowBadge(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        list.searchAndClick(data.plant(name));
        assertFalse(list.rowText(data.plant(name)).contains("Low"));
    }

    public void addressContains(String part) {
        String url = context.driver.getCurrentUrl();
        assertTrue(url.contains(part), url);
    }

    public void notAddedAgain(String name) {
        PlantListPage list = new PlantListPage(context.driver);
        list.open();
        list.searchAndClick(data.plant(name));
        assertEquals(1, list.waitForRowCount(1));
    }

    public void heading(String expected) {
        assertEquals(expected, new PlantFormPage(context.driver).heading());
    }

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

    public void plainText() {
        PlantFormPage form = new PlantFormPage(context.driver);
        assertEquals("text", form.fieldType("Price"));
        assertEquals("text", form.fieldType("Quantity"));
    }

    public void dropdownStarts(String first) {
        assertEquals(first, new PlantFormPage(context.driver).categoryOptions().get(0));
    }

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

    public void priceField(String expected) {
        String value = new PlantFormPage(context.driver).fieldValue("Price").replace(",", "");
        assertEquals(expected, value);
    }

    public void formHidden() {
        assertFalse(new PlantFormPage(context.driver).formVisible());
    }

    public void deleteDialog(String name) {
        String text = new PlantListPage(context.driver).confirmationText();
        assertTrue(text.contains("Are you sure you want to delete the plant"), text);
        assertTrue(text.contains(data.plant(name)), text);
        assertTrue(text.contains("Cancel"), text);
        assertTrue(text.contains("Delete"), text);
    }

    public void addressKeepsSortAndPage() {
        String url = context.driver.getCurrentUrl().toLowerCase();
        assertTrue(url.contains("price"), url);
        assertTrue(url.contains("2"), url);
    }

    public void filterIsAll() {
        assertEquals("All", new PlantListPage(context.driver).selectedFilter());
    }

    /** The list redraws a moment after a sort click, so give the check a few seconds before it fails. */
    private void eventually(Runnable check) {
        long end = System.currentTimeMillis() + 5000;
        while (true) {
            try {
                check.run();
                return;
            } catch (AssertionError | org.openqa.selenium.StaleElementReferenceException e) {
                if (System.currentTimeMillis() > end) {
                    throw e;
                }
                try {
                    Thread.sleep(250);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    private String partOf(String name, boolean upperCase) {
        String full = data.plant(name);
        String part = full.substring(0, full.length() - 1);
        return upperCase ? part.toUpperCase() : part.toLowerCase();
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
