package group02.m02.steps;

import group02.m02.M02Config;
import group02.m02.pages.CategoryFormPage;
import group02.m02.pages.CategoryListPage;
import group02.m02.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.net.URI;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class UiSteps {
    private final M02Context ctx;
    private CategoryListPage list;
    private CategoryFormPage form;
    private String typed;
    private String savedUrl;

    public UiSteps(M02Context ctx) {
        this.ctx = ctx;
    }

    private int total() {
        return ctx.api.all(ctx.admin()).size();
    }

    private static String summaryFor(int page, int total) {
        int from = (page - 1) * 10 + 1;
        int to = Math.min(page * 10, total);
        String range = from == to ? String.valueOf(from) : from + "–" + to;
        return String.format(Locale.US, "Showing %s of %,d categories", range, total);
    }

    private void seesText(String text) {
        ctx.eventually(() -> assertTrue(list.text().contains(text), "Page does not show: " + text));
    }

    /** Find a category the UI created, so the After hook can delete it. */
    private void trackByName(String name) {
        ctx.api.all(ctx.admin()).stream()
                .filter(r -> name.equalsIgnoreCase((String) r.get("name")))
                .map(r -> (Integer) r.get("id"))
                .filter(id -> !ctx.createdCategories.contains(id))
                .forEach(ctx.createdCategories::push);
    }

    private void sorted(int column, boolean ascending) {
        ctx.eventually(() -> {
            List<String> actual = list.column(column).stream().map(v -> v.equals("—") ? "" : v.toLowerCase())
                    .map(v -> column == 0 ? String.format("%010d", Integer.parseInt(v)) : v).toList();
            assertFalse(actual.isEmpty());
            List<String> expected = new ArrayList<>(actual);
            expected.sort(ascending ? Comparator.naturalOrder() : Comparator.reverseOrder());
            assertEquals(expected, actual);
        });
    }

    @Given("the admin is logged in to the Admin App")
    public void login() {
        new LoginPage(ctx.driver()).loginAs(M02Config.get("admin.username"), M02Config.get("admin.password"));
        list = new CategoryListPage(ctx.driver());
        form = new CategoryFormPage(ctx.driver());
    }

    @When("the category list page is opened")
    public void openList() {
        list.openList("");
    }

    // UI-01
    @Then("page 1 shows 10 categories in ID order with the correct columns and summary")
    public void firstPage() {
        int total = total();
        ctx.eventually(() -> {
            assertEquals(10, list.column(0).size());
            assertEquals(List.of("ID", "Name", "Parent", "Actions"), list.headings());
            assertEquals(summaryFor(1, total), list.summary());
            assertTrue(list.column(2).contains("—"), "Main categories should show a dash");
        });
        sorted(0, true);
    }

    @Then("page 2 shows the next records with the correct summary")
    public void secondPage() {
        int total = total();
        int lastOnFirst = Integer.parseInt(list.column(0).get(9));
        list.next();
        ctx.eventually(() -> {
            assertEquals(summaryFor(2, total), list.summary());
            assertTrue(Integer.parseInt(list.column(0).get(0)) > lastOnFirst);
        });
    }

    // UI-02
    @Then("searching part of the name of {word} in lower case with the button finds it")
    public void searchLower(String alias) {
        String term = ctx.cat(alias).name().substring(1).toLowerCase();
        list.search(term);
        onlyMatches(alias, term);
    }

    @Then("searching it in upper case with Enter finds it")
    public void searchUpper() {
        String term = ctx.cat("flower").name().substring(1).toUpperCase();
        list.openList("");
        list.searchWithEnter(term);
        onlyMatches("flower", term.toLowerCase());
    }

    private void onlyMatches(String alias, String term) {
        ctx.eventually(() -> {
            assertTrue(list.column(1).contains(ctx.cat(alias).name()));
            list.column(1).forEach(n -> assertTrue(n.toLowerCase().contains(term), n));
        });
    }

    // UI-03
    @When("the parent filter is set to {word}")
    public void filter(String alias) {
        list.filterByParent(ctx.cat(alias).name());
    }

    @Then("only {word} is listed under {word}")
    public void onlyChild(String child, String parent) {
        ctx.eventually(() -> {
            assertEquals(List.of(ctx.cat(child).name()), list.column(1));
            assertEquals(List.of(ctx.cat(parent).name()), list.column(2));
        });
    }

    @Then("the parent filter offers All and main categories only")
    public void filterOptions() {
        List<String> options = list.filterOptions();
        assertTrue(options.get(0).startsWith("All"));
        assertFalse(options.contains(ctx.cat("fern").name()), "A sub-category is offered as a parent");
    }

    @Then("choosing All shows every category again")
    public void chooseAll() {
        int total = total();
        list.filterByParent(list.filterOptions().get(0));
        ctx.eventually(() -> assertEquals(summaryFor(1, total), list.summary()));
    }

    // UI-04
    @Then("the default order is ID ascending")
    public void idDefault() {
        sorted(0, true);
    }

    @Then("clicking the ID heading sorts descending and then ascending")
    public void sortById() {
        sortBy("ID");
    }

    @Then("clicking the {word} heading sorts ascending and then descending")
    public void sortBy(String heading) {
        int column = List.of("ID", "Name", "Parent").indexOf(heading);
        // The list already starts sorted by ID ascending, so the first click on ID reverses it
        boolean firstAscending = !heading.equals("ID");
        list.clickHeading(heading);
        if (firstAscending) {
            ctx.eventually(() -> assertTrue(list.url().toLowerCase().contains(heading.toLowerCase())));
        } else {
            ctx.eventually(() -> assertTrue(list.url().contains("desc")));
        }
        sorted(column, firstAscending);
        list.clickHeading(heading);
        if (firstAscending) {
            ctx.eventually(() -> assertTrue(list.url().contains("desc")));
        } else {
            ctx.eventually(() -> assertFalse(list.url().contains("desc")));
        }
        sorted(column, !firstAscending);
    }

    @Then("the Actions heading cannot be used for sorting")
    public void actionsNotSortable() {
        String before = list.url();
        list.clickHeading("Actions");
        assertEquals(before, list.url());
    }

    // UI-05
    @When("a search that matches nothing is run")
    public void searchNothing() {
        list.search("zzqqxxzzqq");
    }

    @Then("the message {string} is shown")
    public void message(String text) {
        seesText(text);
    }

    // UI-06
    @When("the Add Category page is opened")
    public void openAdd() {
        form.openAdd();
    }

    @Then("the Add Category page has the required fields and controls")
    public void addPageControls() {
        seesText("Add Category");
        assertTrue(form.hasNameAndParent());
        assertTrue(form.hasButton("Save"));
        assertTrue(form.hasButton("Cancel"));
        assertTrue(form.breadcrumbToCategories(), "No breadcrumb link to Categories");
        ctx.eventually(() -> {
            assertEquals("None (main category)", form.parentOptions().get(0));
            assertTrue(form.parentOptions().contains(ctx.cat("indoor").name()));
            assertFalse(form.parentOptions().contains(ctx.cat("fern").name()));
        });
        assertNull(form.nameMaxLength(), "The name field must not limit typing");
    }

    // UI-07 to UI-13
    @When("a new category name is entered")
    public void newName() {
        typed = M02Context.unique(7);
        form.enterName(typed);
    }

    @When("a new name of {int} characters is entered")
    public void newNameLength(int length) {
        typed = M02Context.unique(length);
        form.enterName(typed);
    }

    @When("a new name with spaces around it is entered")
    public void paddedName() {
        typed = M02Context.unique(6);
        form.enterName("  " + typed + "  ");
    }

    @When("the name of {word} is entered in upper case")
    public void upperName(String alias) {
        typed = ctx.cat(alias).name().toUpperCase();
        form.enterName(typed);
    }

    @When("the name of {word} is entered")
    public void sameName(String alias) {
        typed = ctx.cat(alias).name();
        form.enterName(typed);
    }

    @When("{word} is chosen as the parent")
    public void chooseParent(String alias) {
        form.chooseParent(ctx.cat(alias).name());
    }

    @When("the category is saved")
    public void save() {
        form.save();
    }

    @Then("the category is created successfully")
    public void created() {
        seesText("Category created successfully");
        trackByName(typed);
    }

    @Then("the saved category has parent {word}")
    public void savedParent(String parent) {
        Map<String, Object> row = ctx.api.all(ctx.admin()).stream()
                .filter(r -> typed.equals(r.get("name"))
                        && Objects.equals(r.get("parentId"), parent.equals("none") ? null : ctx.cat(parent).id()))
                .findFirst().orElse(null);
        assertNotNull(row, "Not saved as expected: " + typed);
        list.search(typed);
        ctx.eventually(() -> assertTrue(list.column(1).contains(typed)));
    }

    // UI-14
    @When("the Edit page of {word} is opened")
    public void openEdit(String alias) {
        form.openEdit(ctx.cat(alias).id());
    }

    @Then("{word} is not offered as its own parent")
    public void notOwnParent(String alias) {
        ctx.eventually(() -> assertTrue(form.parentOptions().size() > 1));
        assertFalse(form.parentOptions().contains(ctx.cat(alias).name()));
    }

    @Then("renaming it under {word} updates it successfully")
    public void renameUnder(String parent) {
        form.enterName(M02Context.unique(9));
        form.chooseParent(ctx.cat(parent).name());
        form.save();
        seesText("Category updated successfully");
    }

    @When("the empty parent option is chosen")
    public void chooseNone() {
        form.chooseParent("None (main category)");
    }

    @Then("Cancel returns from the Edit page to the list")
    public void cancel() {
        seesText("Edit Category");
        assertTrue(form.breadcrumbToCategories());
        form.cancel();
        ctx.eventually(() -> assertTrue(list.url().contains("/admin/categories")
                && !list.url().contains("/edit/")));
    }

    // UI-15
    @When("Delete is clicked for {word}")
    public void clickDelete(String alias) {
        list.openList("");
        list.search(ctx.cat(alias).name());
        ctx.eventually(() -> assertEquals(List.of(ctx.cat(alias).name()), list.column(1)));
        list.delete(ctx.cat(alias).name());
    }

    @Then("the dialog asks to confirm deleting {word}")
    public void dialogAsks(String alias) {
        String expected = "Are you sure you want to delete the category \"" + ctx.cat(alias).name() + "\"?";
        assertTrue(list.dialogText().contains(expected), list.dialogText());
    }

    @When("the dialog is answered with {word}")
    public void answer(String button) {
        list.answerDialog(button);
    }

    @Then("{word} is still listed")
    public void stillListed(String alias) {
        ctx.eventually(() -> assertTrue(list.column(1).contains(ctx.cat(alias).name())));
    }

    @Then("{word} no longer exists")
    public void gone(String alias) {
        assertTrue(ctx.api.all(ctx.admin()).stream().noneMatch(r -> r.get("id").equals(ctx.cat(alias).id())));
        ctx.createdCategories.remove(ctx.cat(alias).id());
    }

    // UI-16
    @When("the list is sorted by name descending and moved to page 2")
    public void sortAndPage() {
        list.clickHeading("Name");
        ctx.eventually(() -> assertTrue(list.url().toLowerCase().contains("name")));
        list.clickHeading("Name");
        ctx.eventually(() -> assertTrue(list.url().contains("desc")));
        list.next();
        ctx.eventually(() -> assertTrue(list.url().contains("page=2")));
        savedUrl = list.url();
    }

    @Then("refresh, Back and Forward keep the list state")
    public void history() {
        ctx.eventually(() -> assertTrue(list.summary().startsWith("Showing 11")));
        list.refresh();
        ctx.eventually(() -> {
            assertEquals(savedUrl, list.url());
            assertTrue(list.summary().startsWith("Showing 11"));
        });
        list.back();
        ctx.eventually(() -> assertTrue(list.summary().startsWith("Showing 1–")));
        list.forward();
        ctx.eventually(() -> assertTrue(list.summary().startsWith("Showing 11")));
    }

    @When("the list is searched and filtered by {word} and then refreshed")
    public void searchFilterRefresh(String parent) {
        String term = ctx.cat("child").name().substring(1);
        list.openList("");
        list.search(term);
        ctx.eventually(() -> assertEquals(List.of(ctx.cat("child").name()), list.column(1)));
        list.filterByParent(ctx.cat(parent).name());
        list.refresh();
        ctx.eventually(() -> {
            assertEquals(term, list.searchValue());
            assertEquals(ctx.cat(parent).name(), list.selectedFilter());
        });
    }

    @Then("Reset clears the search box, filter and sort and shows page 1")
    public void reset() {
        int total = total();
        list.reset();
        ctx.eventually(() -> assertEquals(summaryFor(1, total), list.summary()));
        sorted(0, true);
        assertTrue(list.selectedFilter().startsWith("All"), "Filter not cleared");
        ctx.eventually(() -> assertEquals("", list.searchValue(), "Search box not cleared by Reset"));
    }
            @Then("coming back from the Dashboard keeps the sort and page")
    public void backFromDashboard() {
        ((org.openqa.selenium.JavascriptExecutor) ctx.driver())
                .executeScript("window.scrollTo({top: 0, behavior: 'instant'});");
        ctx.driver().findElements(org.openqa.selenium.By.linkText("Dashboard")).stream()
                .filter(org.openqa.selenium.WebElement::isDisplayed)
                .findFirst().orElseThrow().click();
        ctx.eventually(() -> assertTrue(list.url().contains("/dashboard")));
        list.back();
        ctx.eventually(() -> {
            assertEquals(savedUrl, list.url(), "Sort or page lost after Back");
            assertTrue(list.summary().startsWith("Showing 11"), "Page 2 lost after Back");
        });
        list.refresh();
        ctx.eventually(() -> assertTrue(list.summary().startsWith("Showing 11"), "Page 2 lost after refresh"));
    }
    @When("the Name heading is clicked twice")
    public void nameTwice() {
        list.clickHeading("Name");
        ctx.eventually(() -> assertTrue(list.url().toLowerCase().contains("name")));
        list.clickHeading("Name");
        ctx.eventually(() -> assertTrue(list.url().contains("desc")));
    }

    // UI-17
    @Then("page 999 in the address shows the last page")
    public void lastPage() {
        int total = total();
        int last = (total + 9) / 10;
        list.openList("?page=999");
        ctx.eventually(() -> assertEquals(summaryFor(last, total), list.summary()));
    }

    @Then("page abc in the address falls back to page 1")
    public void badPage() {
        int total = total();
        list.openList("?page=abc");
        ctx.eventually(() -> assertEquals(summaryFor(1, total), list.summary()));
    }

    @Then("an invalid sort value in the address falls back to ID ascending")
    public void badSort() {
        list.openList("");
        list.clickHeading("Name");
        ctx.eventually(() -> assertTrue(list.url().toLowerCase().contains("name")));
        String key = Arrays.stream(URI.create(list.url()).getQuery().split("&"))
                .map(p -> p.split("="))
                .filter(p -> p.length == 2 && p[1].equalsIgnoreCase("name"))
                .map(p -> p[0]).findFirst().orElse("sortBy");
        list.openList("?" + key + "=xyz");
        sorted(0, true);
    }

    // UI-18
    @Given("the last page holds only one newly created category")
    public void oneOnLastPage() {
        while (total() % 10 != 0) ctx.makeCategory("filler" + total(), null);
        ctx.makeCategory("last", null);
    }

    @Then("deleting it from the last page shows the previous page")
    public void deleteLast() {
        int total = total();
        int last = (total + 9) / 10;
        String name = ctx.cat("last").name();
        list.openList("?page=" + last);
        ctx.eventually(() -> {
            assertEquals(List.of(name), list.column(1));
            assertEquals(summaryFor(last, total), list.summary());
        });
        list.delete(name);
        list.answerDialog("Delete");
        seesText("Category deleted successfully");
        ctx.createdCategories.remove(ctx.cat("last").id());
        ctx.eventually(() -> assertEquals(summaryFor(last - 1, total - 1), list.summary()));
        if (total - 1 <= 10) assertFalse(list.pagingShown(), "Paging should be hidden");
    }

    // UI-19
    @Then("the Edit address with ID {word} shows Category not found and a way back")
    public void notFound(String id) {
        list.open("/admin/categories/edit/" + id);
        seesText("Category not found");
        form.backToCategories();
        ctx.eventually(() -> assertFalse(list.url().contains("/edit/")));
    }
}
