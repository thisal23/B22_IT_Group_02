package group02.m06.steps;

import group02.m06.pages.CatalogPage;
import group02.m06.pages.CatalogPage.PlantCard;
import group02.m06.support.Apis;
import group02.m06.support.Browser;
import group02.m06.support.M06Context;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;

/** M06-UI-01 to 05, 17 and 18: the Plant Catalog page. */
public class CatalogUiSteps {

    private final M06Context ctx;
    private final Browser browser;
    private final Apis apis;

    public CatalogUiSteps(M06Context ctx, Browser browser, Apis apis) {
        this.ctx = ctx;
        this.browser = browser;
        this.apis = apis;
    }

    private CatalogPage catalog() {
        return browser.catalog();
    }

    private String real(String plainName) {
        return ctx.data.realPlantName(plainName);
    }

    private List<String> plainNamesOnPage() {
        return catalog().plantNames().stream().map(ctx.data::plainName).toList();
    }

    private static List<String> split(String list) {
        return Arrays.stream(list.split(",")).map(String::trim).toList();
    }

    // ---------- actions ----------

    @When("a Guest opens the Plant Catalog")
    public void guestOpensCatalog() {
        catalog().open();
    }

    @When("a Guest opens the Plant Catalog with only this test's plants")
    public void guestOpensCatalogWithCode() {
        catalog().openWithSearch(ctx.data.code());
    }

    @When("the Client opens the Plant Catalog with only this test's plants")
    public void clientOpensCatalogWithCode() {
        catalog().openWithSearch(ctx.data.code());
    }

    @When("the Guest goes to page {int}")
    public void goToPage(int page) {
        catalog().goToPage(page);
    }

    @When("the Guest searches for {string} with the Search button")
    public void searchWithButton(String text) {
        catalog().searchWithButton(ctx.data.withCode(text));
    }

    @When("the Guest searches for {string} with the Enter key")
    public void searchWithEnter(String text) {
        catalog().searchWithEnter(ctx.data.withCode(text));
    }

    @When("the Guest clicks Reset")
    public void reset() {
        catalog().reset();
    }

    @When("the Guest picks the category {string} under {string}")
    public void pickCategory(String option, String main) {
        String group = ctx.data.realCategoryName(main);
        String text = option.startsWith("All ") ? "All " + group : ctx.data.realCategoryName(option);
        catalog().chooseCategory(group, text);
    }

    @When("the Guest sorts by {string}")
    public void sortBy(String sort) {
        catalog().sortBy(sort);
    }

    @When("the Guest sorts by {string} and goes to page {int}")
    public void sortAndPage(String sort, int page) {
        catalog().sortBy(sort);
        catalog().goToPage(page);
    }

    @When("the Guest changes the page in the address to {string}")
    public void changePageInAddress(String page) {
        String path = catalog().currentPath();
        String query = path.contains("?") ? path.substring(path.indexOf('?') + 1) : "";
        List<String> params = new ArrayList<>();
        for (String pair : query.split("&")) {
            if (!pair.isBlank() && !pair.startsWith("page=")) {
                params.add(pair);
            }
        }
        params.add("page=" + page);
        catalog().openWithQuery(String.join("&", params));
    }

    // ---------- checks ----------

    @Then("page 1 shows 12 plant cards in A to Z name order with the summary {string}")
    public void firstPage(String summary) {
        List<String> names = catalog().plantNames();
        assertThat(names, hasSize(12));
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertThat("A to Z order", names, equalTo(sorted));
        assertThat(catalog().summaryText(), equalTo(summary));
    }

    @Then("every card shows a name, a \"Main > Sub\" category, a price, a stock badge and a Buy button")
    public void everyCardComplete() {
        for (PlantCard card : catalog().plantCards()) {
            assertThat(card.name(), not(""));
            assertThat(card.name() + " category", card.category(), matchesPattern(".+ > .+"));
            assertThat(card.name() + " price", card.price(), matchesPattern("\\d+\\.\\d{2}"));
            assertThat(card.name() + " badge", card.badge(), not(""));
        }
        assertThat(catalog().plantCards(), not(empty()));
    }

    @Then("the card of {string} shows the price {string}")
    public void cardPrice(String name, String price) {
        assertThat(catalog().cardOf(real(name)).price(), equalTo(price));
    }

    @Then("page 2 shows the plants {string} with the summary {string}")
    public void secondPage(String names, String summary) {
        assertThat(plainNamesOnPage(), equalTo(split(names)));
        assertThat(catalog().summaryText(), equalTo(summary));
    }

    @Then("the catalog shows {string} and no plant cards")
    public void showsEmptyMessage(String message) {
        assertThat(catalog().emptyMessageText(), equalTo(message));
        assertThat(catalog().plantCards(), empty());
    }

    @Then("the search box is empty")
    public void searchBoxEmpty() {
        assertThat(catalog().searchBoxText(), equalTo(""));
    }

    @Then("the category filter starts with {string}")
    public void categoryFilterStartsWith(String first) {
        assertThat(catalog().firstCategoryOption(), equalTo(first));
    }

    @Then("the category filter groups {string} under {string} and {string} under {string}")
    public void categoryGroups(String subsA, String allA, String subsB, String allB) {
        Map<String, List<String>> groups = catalog().categoryGroups();
        checkGroup(groups, allA, subsA);
        checkGroup(groups, allB, subsB);
    }

    private void checkGroup(Map<String, List<String>> groups, String allLabel, String subs) {
        String main = ctx.data.realCategoryName(allLabel.substring("All ".length()));
        List<String> expected = new ArrayList<>();
        expected.add("All " + main);
        split(subs).forEach(s -> expected.add(ctx.data.realCategoryName(s)));
        assertThat("options under " + main, groups.get(main), equalTo(expected));
    }

    @Then("the catalog shows only {string}")
    public void showsOnly(String names) {
        List<String> shown = new ArrayList<>(plainNamesOnPage());
        shown.sort(String::compareTo);
        assertThat(shown, equalTo(split(names)));
    }

    @Then("the sort is {string} and the plants are in the order {string}")
    public void defaultSort(String sort, String order) {
        assertThat(catalog().selectedSort(), equalTo(sort));
        assertThat(plainNamesOnPage(), equalTo(split(order)));
    }

    @Then("the plants are in the order {string}")
    public void order(String order) {
        assertThat(plainNamesOnPage(), equalTo(split(order)));
    }

    @Then("the cards show these stock badges:")
    public void stockBadges(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            PlantCard card = catalog().cardOf(real(row.get("name")));
            String who = row.get("name") + ": ";
            assertThat(who + "badge text", card.badge(), equalTo(row.get("badge")));
            assertThat(who + "badge colour", card.colour(), equalTo(row.get("colour")));
            assertThat(who + "Buy button", card.buyEnabled() ? "enabled" : "disabled", equalTo(row.get("buy")));
        }
    }

    @Then("the search box is empty, the category is {string} and the sort is {string}")
    public void resetState(String category, String sort) {
        assertThat(catalog().searchBoxText(), equalTo(""));
        assertThat(catalog().selectedCategory(), equalTo(category));
        assertThat(catalog().selectedSort(), equalTo(sort));
    }

    @Then("page 1 of all plants in the store is shown")
    public void firstPageOfAll() {
        int total = apis.catalog.plants(Map.of()).then().statusCode(200).extract().path("data.totalElements");
        assertThat(catalog().currentPath(), equalTo("/client/plants"));
        assertThat(catalog().currentPageNumber(), equalTo(1));
        String range = total >= 12 ? "1–12" : (total == 1 ? "1" : "1–" + total);
        assertThat(catalog().summaryText(), equalTo("Showing " + range + " of " + total + " plants"));
    }

    @Then("the catalog shows {string} page {int} after a refresh")
    public void afterRefresh(String sort, int page) {
        catalog().refresh();
        checkSortAndPage(sort, page);
    }

    @Then("the catalog shows {string} page {int} after opening a plant and pressing Back")
    public void afterBack(String sort, int page) {
        catalog().openDetailsOf(catalog().plantNames().get(0));
        browser.details().waitUntilLoaded();
        catalog().pressBrowserBack();
        checkSortAndPage(sort, page);
    }

    private void checkSortAndPage(String sort, int page) {
        assertThat(catalog().selectedSort(), equalTo(sort));
        assertThat(catalog().currentPageNumber(), equalTo(page));
        assertThat(catalog().currentPath(), containsString("page=" + page));
    }

    @Then("the catalog shows page {int} of {int}")
    public void pageOf(int page, int pages) {
        assertThat(catalog().currentPageNumber(), equalTo(page));
        int count = page < pages ? 12 : 14 - 12 * (pages - 1);
        assertThat(catalog().plantNames(), hasSize(count));
        assertThat(catalog().summaryText(), startsWith("Showing " + (12 * (page - 1) + 1)));
    }
}
