package group02.m01.steps;

import group02.m01.pages.*;
import io.cucumber.java.en.*;
import group02.m01.pages.ClientLoginPage;
import group02.m01.pages.MyPurchasesPage;
import group02.m01.support.TestData;
import group02.m01.pages.ClientRegisterPage;

import java.util.*;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

public class MyPurchasesSteps {
    private static final int PAGE_SIZE = 10;
    // 12 purchases, in purchase order A..L. Quantities, prices and totals are all different,
    // so every sort order differs from the others.
    private static final int[] QTY   = {5, 12, 3, 9, 1, 11, 7, 2, 10, 4, 8, 6};
    private static final int[] PRICE = {20, 15, 50, 5, 99, 8, 30, 60, 13, 46, 25, 70};
    private static final String LETTERS = "ABCDEFGHIJKL";

    record Item(int index, String name, double price, int qty) {
        double total() { return price * qty; }
    }

    private final TestContext ctx;
    private MyPurchasesPage purchases;
    private String username;
    private final String password = "Abcd1234";
    private final List<Item> items = new ArrayList<>();   // the logged-in Client's purchases, in purchase order
    private Item otherClientsItem;
    private int currentPage = 1;

    public MyPurchasesSteps(TestContext ctx) { this.ctx = ctx; }

    private MyPurchasesPage purchases() {
        if (purchases == null) purchases = new MyPurchasesPage(ctx.driver);
        return purchases;
    }

    // The 12-purchase data is built once per test run and shared by the read-only scenarios.
    private static String sharedUser;
    private static final List<Item> sharedItems = new ArrayList<>();

    private void adminLogsIn() {
        AdminLoginPage admin = new AdminLoginPage(ctx.driver);
        admin.open();
        admin.login("admin", "Admin@123");
        assertThat(admin.waitForUrlContaining("/admin/dashboard"))
                .as("Setup: Admin login should open the Dashboard").isTrue();
    }

    /** Creates a main category and a sub-category as the Admin; returns the sub-category name. */
    private String adminCreatesSubCategory() {
        String main = "M" + TestData.digits(6);
        String sub = "S" + TestData.digits(6);
        AdminCategoriesPage categories = new AdminCategoriesPage(ctx.driver);
        categories.add(main, null);
        categories.add(sub, main);
        return sub;
    }

    private String registerClientThroughThePage() {
        String user = TestData.uniqueUsername(10);
        ClientRegisterPage register = new ClientRegisterPage(ctx.driver);
        register.open();
        register.fillForm("Auto Buyer", TestData.uniqueEmail(), user, password, password);
        register.submit();
        assertThat(new ClientHeaderPage(ctx.driver).waitForUrlContaining("/client/login"))
                .as("Setup: the Client should be registered").isTrue();
        return user;
    }

    private void clientBuys(String user, List<Item> toBuy) {
        ClientLoginPage login = new ClientLoginPage(ctx.driver);
        login.open();
        login.login(user, password);
        assertThat(login.waitUntilLoggedIn()).as("Setup: the Client should log in").isTrue();
        BuyPlantPage buyPage = new BuyPlantPage(ctx.driver);
        for (Item item : toBuy) buyPage.buy(item.name(), item.qty());
        login.logout();
    }

    @Given("two Clients have made purchases")
    public void twoClientsHavePurchases() {
        adminLogsIn();
        String sub = adminCreatesSubCategory();
        String tag = TestData.digits(5);
        AdminPlantsPage plants = new AdminPlantsPage(ctx.driver);
        plants.add("PX" + tag, "12.5", 2 + 5, sub);
        plants.add("PZ" + tag, "1250.5", 3 + 5, sub);
        plants.add("PY" + tag, "7", 1 + 5, sub);

        username = registerClientThroughThePage();
        String other = registerClientThroughThePage();

        items.add(new Item(1, "PX" + tag, 12.5, 2));
        items.add(new Item(2, "PZ" + tag, 1250.5, 3));
        otherClientsItem = new Item(3, "PY" + tag, 7, 1);

        clientBuys(username, items);
        clientBuys(other, List.of(otherClientsItem));
    }

    @Given("the Client has made {int} purchases")
    public void clientHasMadePurchases(int count) { makePurchases(count); }

    @Given("the Client has made {int} purchases one after another")
    public void clientHasMadePurchasesOneAfterAnother(int count) { makePurchases(count); }

    private void makePurchases(int count) {
        assertThat(count).isBetween(1, 12);
        if (sharedUser == null || sharedItems.size() != count) {
            adminLogsIn();
            String sub = adminCreatesSubCategory();
            String tag = TestData.digits(5);
            AdminPlantsPage plants = new AdminPlantsPage(ctx.driver);
            List<Item> created = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                Item item = new Item(i, "P" + tag + LETTERS.charAt(i), PRICE[i], QTY[i]);
                plants.add(item.name(), String.valueOf(item.price()), item.qty() + 5, sub);
                created.add(item);
            }
            sharedUser = registerClientThroughThePage();
            clientBuys(sharedUser, created);       // each purchase takes seconds, so timestamps differ
            sharedItems.clear();
            sharedItems.addAll(created);
        }
        username = sharedUser;
        items.clear();
        items.addAll(sharedItems);
    }

    @Given("a new Client with no purchases exists")
    public void newClientWithNoPurchases() { username = registerClientThroughThePage(); }

    // ------------------------------------------------------------ Login and navigation

    @Given("that Client is logged in")
    public void thatClientIsLoggedIn() {
        ClientLoginPage login = new ClientLoginPage(ctx.driver);
        login.open();
        login.login(username, password);
        assertThat(login.waitUntilLoggedIn()).as("Login should leave /client/login").isTrue();
    }

    @When("the Client clicks the {string} column header {int} time(s)")
    public void clickHeader(String header, int times) {
        for (int i = 0; i < times; i++) {
            purchases().waitUntilLoaded();
            List<List<String>> before = purchases().rows();
            purchases().clickHeader(header);
            purchases().waitForRowsToChange(before);
        }
        currentPage = 1;
    }

    @When("the Client goes to the next page")
    public void goToNextPage() {
        purchases().waitUntilLoaded();
        purchases().clickNext();
        currentPage++;
    }

    @When("the Client clicks the {string} button")
    public void clickButton(String text) { purchases().clickButton(text); }

    // ------------------------------------------------------------ Checks: own purchases and columns

    @Then("the purchases table has the columns {string}")
    public void tableColumns(String csv) {
        purchases().waitUntilLoaded();
        List<String> expected = Arrays.stream(csv.split(",")).map(String::trim).toList();
        assertThat(purchases().headers()).containsExactlyElementsOf(expected);
    }

    @Then("the table shows only {int} purchases")
    public void tableShowsOnly(int count) {
        purchases().waitUntilLoaded();
        assertThat(purchases().rows()).as("Rows shown: " + purchases().rows()).hasSize(count);
    }

    @Then("the row of that Client's plant {int} shows quantity {int}, unit price {string} and total price {string}")
    public void rowShows(int plantNumber, int qty, String unitPrice, String totalPrice) {
        purchases().waitUntilLoaded();
        Item item = items.get(plantNumber - 1);
        List<String> headers = purchases().headers();
        int plantCol = headers.indexOf("Plant");
        List<String> row = purchases().rows().stream()
                .filter(r -> r.get(plantCol).equals(item.name()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Plant " + item.name() + " not found. Rows: " + purchases().rows()));
        assertThat(row.get(headers.indexOf("Quantity"))).isEqualTo(String.valueOf(qty));
        assertThat(row.get(headers.indexOf("Unit Price"))).isEqualTo(unitPrice);
        assertThat(row.get(headers.indexOf("Total Price"))).isEqualTo(totalPrice);
    }

    @Then("the other Client's plant is not listed")
    public void otherPlantNotListed() {
        assertThat(purchases().bodyText()).doesNotContain(otherClientsItem.name());
    }

    @Then("the Purchase Date of every row is shown like {string}")
    public void purchaseDateFormat(String example) {
        // example: 26 Nov 2026, 09:42  (Sri Lanka time, 24-hour clock, no time zone)
        Pattern format = Pattern.compile("\\d{1,2} [A-Z][a-z]{2} \\d{4}, \\d{2}:\\d{2}");
        int col = purchases().headers().indexOf("Purchase Date");
        for (List<String> row : purchases().rows()) {
            assertThat(row.get(col)).as("Date in row " + row).matches(format);
        }
    }

    // ------------------------------------------------------------ Checks: order and paging

    @Then("the summary line shows {string}")
    public void summaryLine(String text) {
        purchases().waitUntilLoaded();
        assertThat(purchases().summary()).isEqualTo(text.replace('\u2013', '-').trim());
    }

    @Then("the page lists the purchases ordered by {word} {word}")
    public void pageListsOrdered(String field, String direction) {
        purchases().waitUntilLoaded();
        Comparator<Item> order = switch (field) {
            case "date"     -> Comparator.comparingInt(Item::index);       // purchase order = oldest first
            case "plant"    -> Comparator.comparing(Item::name, String.CASE_INSENSITIVE_ORDER);
            case "quantity" -> Comparator.comparingInt(Item::qty);
            case "total"    -> Comparator.comparingDouble(Item::total);
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        };
        if (direction.equals("descending")) order = order.reversed();

        List<String> expected = items.stream().sorted(order)
                .skip((long) (currentPage - 1) * PAGE_SIZE).limit(PAGE_SIZE)
                .map(Item::name).toList();
        int plantCol = purchases().headers().indexOf("Plant");
        List<String> actual = purchases().rows().stream().map(r -> r.get(plantCol)).toList();

        assertThat(actual)
                .as("Plant order on page " + currentPage + " when sorted by " + field + " " + direction)
                .containsExactlyElementsOf(expected);
    }

    // ------------------------------------------------------------ Checks: empty state

    @Then("the empty message {string} is shown")
    public void emptyMessage(String message) {
        assertThat(purchases().waitForBodyText(message))
                .as("Message not found. Page text: " + purchases().bodyText()).isTrue();
    }

    @Then("a {string} button is shown")
    public void buttonShown(String text) {
        assertThat(purchases().hasButton(text)).as("Button '" + text + "'").isTrue();
    }
}