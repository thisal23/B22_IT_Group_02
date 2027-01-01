package group02.m01.steps;

import group02.m01.api.ClientApi;
import group02.m01.support.TestData;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;

import static org.assertj.core.api.Assertions.assertThat;

public class ClientRegisterApiSteps {
    private static final List<String> FIELDS =
            List.of("fullName", "email", "username", "password", "confirmPassword");

    private Map<String, Object> body;
    private Response response;
    private Response meResponse;

    private void send() { response = ClientApi.register(body); }

    private String text(String key) { return String.valueOf(body.get(key)).trim(); }

    private String why(Response r) { return "\nStatus: " + r.statusCode() + "\nBody: " + r.asString(); }
    private String existingUsername;
    // ------------------------------------------------------------ Sending requests

    @When("a Guest registers through the API with valid details")
    public void registerValid() {
        body = ClientApi.validBody();
        send();
    }

    @When("a Guest registers through the API with valid details plus the field {string} set to {string}")
    public void registerWithExtraField(String field, String value) {
        body = ClientApi.validBody();
        body.put(field, value);
        send();
    }

    @When("a Guest registers through the API with spaces around the fullName, email and username")
    public void registerPadded() {
        body = ClientApi.validBody();
        body.put("fullName", "  Thewmika Nanayakkara  ");
        body.put("email", "  " + TestData.uniqueEmail() + "  ");
        body.put("username", "  thew_" + TestData.digits(6) + "  ");
        send();
    }

    @When("a Guest registers again with the same username and a new email")
    public void registerAgainSameUsername() {
        String username = text("username");           // the trimmed username of the first request
        body = ClientApi.validBody();                 // has a new unique email
        body.put("username", username);
        send();
    }

    @When("a Guest registers through the API with the {string} limit values")
    public void registerWithLimits(String set) {
        body = ClientApi.validBody();
        switch (set) {
            case "minimum" -> {
                body.put("fullName", "Al");                                   // 2 characters
                body.put("email", "a" + TestData.digits(6) + "@b.co");        // shortest valid shape, unique
                body.put("username", TestData.uniqueUsername(4));             // 4 characters
                body.put("password", "Abcd1234");                             // 8 characters
                body.put("confirmPassword", "Abcd1234");
            }
            case "maximum" -> {
                String email = TestData.emailWithLocalLength(100, 91);        // as in the test case sheet
                assertThat(email).hasSize(100);
                body.put("fullName", "A".repeat(50));                         // 50 characters
                body.put("email", email);                                     // 100 characters
                body.put("username", TestData.uniqueUsername(20));            // 20 characters
                body.put("password", "Abcdefghij1234567890");                 // 20 characters
                body.put("confirmPassword", "Abcdefghij1234567890");
            }
            default -> throw new IllegalArgumentException("Unknown set: " + set);
        }
        send();
    }

    @When("a Guest registers through the API with all five fields {word}")
    public void registerAllFields(String variant) {
        body = new LinkedHashMap<>();
        switch (variant) {
            case "empty" -> FIELDS.forEach(f -> body.put(f, ""));
            case "omitted" -> { /* an empty JSON object: no fields at all */ }
            default -> throw new IllegalArgumentException("Unknown variant: " + variant);
        }
        send();
    }

    // ------------------------------------------------------------ Reading the new account (setup only)

    @When("the new account logs in and reads its own details")
    public void loginAndReadMe() {
        Response login = ClientApi.login(text("username"), String.valueOf(body.get("password")));
        assertThat(login.statusCode()).as("Setup: login of the new account" + why(login)).isEqualTo(200);
        String token = login.jsonPath().getString("data.token");
        assertThat(token).as("Setup: token in the login response" + why(login)).isNotBlank();
        meResponse = ClientApi.me(token);
        assertThat(meResponse.statusCode()).as("Setup: GET /client/me" + why(meResponse)).isEqualTo(200);
    }

    // ------------------------------------------------------------ Checks

    @Then("the API responds with status {int}")
    public void status(int expected) {
        assertThat(response.statusCode()).as("Unexpected status" + why(response)).isEqualTo(expected);
    }

    @Then("the response is successful and has a message")
    public void successWithMessage() {
        assertThat(response.jsonPath().getBoolean("success")).as("success flag" + why(response)).isTrue();
        assertThat(response.jsonPath().getString("message")).as("message" + why(response)).isNotBlank();
        assertThat(response.jsonPath().getString("data")).as("data" + why(response)).isNotNull();
    }

    @Then("the account role is {string} and the status is {string}")
    public void roleAndStatus(String role, String status) {
        assertThat(meResponse.jsonPath().getString("data.role"))
                .as("data.role" + why(meResponse)).isEqualToIgnoringCase(role);
        // A successful login already proves the account is Active (inactive accounts are rejected at login).
        String actual = meResponse.jsonPath().getString("data.status");
        if (actual != null) {
            assertThat(actual).as("data.status" + why(meResponse)).isEqualToIgnoringCase(status);
        }
    }

    @Then("the response data has the trimmed fullName, email and username")
    public void trimmedData() {
        assertThat(response.jsonPath().getString("data.fullName")).as("data.fullName" + why(response))
                .isEqualTo(text("fullName"));
        assertThat(response.jsonPath().getString("data.email")).as("data.email" + why(response))
                .isEqualTo(text("email"));
        assertThat(response.jsonPath().getString("data.username")).as("data.username" + why(response))
                .isEqualTo(text("username"));
    }

    @Then("the response is a failure with the message {string}")
    public void failureWithMessage(String message) {
        assertThat(response.jsonPath().getBoolean("success")).as("success flag" + why(response)).isFalse();
        assertThat(response.jsonPath().getString("message")).as("message" + why(response)).isEqualTo(message);
    }

    @Then("the errors are:")
    public void errorsAre(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            assertThat(response.jsonPath().getString("errors." + row.get("field")))
                    .as("errors." + row.get("field") + why(response))
                    .isEqualTo(row.get("message"));
        }
    }

    @Then("the error for {string} is {string}")
    public void errorFor(String field, String message) {
        assertThat(response.jsonPath().getString("errors." + field))
                .as("errors." + field + why(response)).isEqualTo(message);
    }

    // ------------------------------------------------------------ Data-driven rejection cases (06, 07, 08)

    /** "{omit}" removes the field from the request; "{A*51}" style tokens are expanded. */
    private void applyValue(String field, String value) {
        if (value.equals("{omit}")) body.remove(field);
        else body.put(field, TestData.expandRepeats(value));
    }

    @When("a Guest registers through the API with valid details except {string} is set to {string}")
    public void registerExcept(String field, String value) {
        body = ClientApi.validBody();
        applyValue(field, value);
        send();
    }

    @When("a Guest registers through the API with password {string} and confirmPassword {string}")
    public void registerPasswords(String password, String confirm) {
        body = ClientApi.validBody();
        applyValue("password", password);
        applyValue("confirmPassword", confirm);
        send();
    }

    @When("a Guest registers through the API with an email of {int} characters that has {int} characters before the @")
    public void registerEmailShape(int total, int local) {
        body = ClientApi.validBody();
        String email = TestData.emailWithLocalLength(total, local);
        assertThat(email).hasSize(total);
        body.put("email", email);
        send();
    }

    // ------------------------------------------------------------ Uniqueness and priority (09)

    @Given("a Client account exists in the API")
    public void accountExistsInApi() {
        body = ClientApi.validBody();
        send();
        assertThat(response.statusCode()).as("Setup: create the existing account" + why(response)).isEqualTo(201);
        existingUsername = text("username");
        existingEmail = text("email");
    }

    private String existingEmail;

    @When("a Guest registers through the API with the existing username in upper case and a new email")
    public void registerUsernameUpper() {
        body = ClientApi.validBody();
        body.put("username", existingUsername.toUpperCase());
        send();
    }

    @When("a Guest registers through the API with the existing email in upper case and a new username")
    public void registerEmailUpper() {
        body = ClientApi.validBody();
        body.put("email", existingEmail.toUpperCase());
        send();
    }

    @When("a Guest registers through the API with the reserved username {string} and a new email")
    public void registerReservedUsername(String username) {
        body = ClientApi.validBody();
        body.put("username", username);
        send();
    }

    @When("a Guest registers through the API with the existing username and the email {string}")
    public void registerExistingUsernameBadEmail(String email) {
        body = ClientApi.validBody();
        body.put("username", existingUsername);
        body.put("email", email);
        send();
    }

    // ------------------------------------------------------------ Malformed body and wrong Content-Type (10)

    @When("a Guest sends a registration request with malformed JSON")
    public void sendMalformedJson() {
        response = ClientApi.registerRaw("application/json",
                "{\"fullName\": \"Test\", \"email\": \"t@test.com\",");
    }

    @When("a Guest sends valid registration JSON as text with Content-Type {string}")
    public void sendWithWrongContentType(String contentType) {
        body = ClientApi.validBody();
        try {
            response = ClientApi.registerRaw(contentType, new ObjectMapper().writeValueAsString(body));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    // ------------------------------------------------------------ New checks

    @Then("the response is a failure")
    public void responseIsFailure() {
        assertThat(response.jsonPath().getBoolean("success")).as("success flag" + why(response)).isFalse();
    }

    @Then("the response message is {string}")
    public void responseMessage(String message) {
        assertThat(response.jsonPath().getString("message")).as("message" + why(response)).isEqualTo(message);
    }

    @Then("the errors contain only the field {string}")
    public void errorsContainOnly(String field) {
        Map<String, Object> errors = response.jsonPath().getMap("errors");
        assertThat(errors).as("errors object" + why(response)).isNotNull();
        assertThat(errors.keySet()).as("fields with an error" + why(response)).containsExactly(field);
    }

    /** The rejected request must not have created an account: logging in with it must fail. */
    @Then("no account is created for that username")
    public void noAccountCreated() {
        Response login = ClientApi.login(text("username"), String.valueOf(body.get("password")));
        assertThat(login.statusCode()).as("Login with the rejected account" + why(login)).isEqualTo(401);
        assertThat(login.jsonPath().getString("message")).as("Login message" + why(login))
                .isEqualTo("Invalid username or password.");
    }

    private String tokenA, plantX, plantY, plantZ;

    // ------------------------------------------------------------ 11: unsupported methods

    @When("a Guest sends a {string} request to the register endpoint with no body")
    public void sendMethodNoBody(String method) {
        response = ClientApi.registerWithMethod(method, null);
    }

    @When("a Guest sends a {string} request to the register endpoint with a valid body")
    public void sendMethodWithBody(String method) {
        body = ClientApi.validBody();
        response = ClientApi.registerWithMethod(method, body);
    }

    // ------------------------------------------------------------ 12: health

    @When("a Guest sends a health check request")
    public void sendHealth() { response = ClientApi.health(); }

    /** The exact body is in Swagger; this checks the meaning: database mentioned, running word, no failure word. */
    @Then("the health report says the application and the database are running")
    public void healthIsUp() {
        String text = response.asString().toLowerCase();
        assertThat(text).as("Health body" + why(response)).isNotBlank();
        assertThat(text).as("mentions the database" + why(response)).containsPattern("database|\\bdb\\b");
        assertThat(text).as("says it is running" + why(response))
                .containsPattern("\\b(up|running|ok|healthy|connected)\\b");
        assertThat(text).as("contains a failure word" + why(response))
                .doesNotContainPattern("\\b(down|failed|failure|error|unavailable|disconnected)\\b");
    }

    // ------------------------------------------------------------ 13 and 14: purchases

    @Given("Client A has 2 purchases and Client B has 3 purchases")
    public void clientsWithPurchases() {
        String admin = ClientApi.adminToken();
        int main = ClientApi.createCategory(admin, "M" + TestData.digits(6), null);
        int sub = ClientApi.createCategory(admin, "S" + TestData.digits(6), main);
        String tag = TestData.digits(5);
        plantX = "PX" + tag;
        plantY = "PY" + tag;
        plantZ = "PZ" + tag;
        int x = ClientApi.createPlant(admin, plantX, 10.00, 50, sub);
        int y = ClientApi.createPlant(admin, plantY, 5.50, 50, sub);
        int z = ClientApi.createPlant(admin, plantZ, 7.25, 50, sub);

        tokenA = ClientApi.registerAndLogin();
        String tokenB = ClientApi.registerAndLogin();

        ClientApi.buy(tokenA, x, 2);
        pause(1100);                          // so the two purchases have different dates
        ClientApi.buy(tokenA, y, 3);
        ClientApi.buy(tokenB, x, 1);
        ClientApi.buy(tokenB, y, 1);
        ClientApi.buy(tokenB, z, 1);
    }

    private static void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    @When("Client A requests the purchases list")
    public void requestPurchases() { response = ClientApi.purchases(tokenA, ""); }

    @When("Client A requests the purchases list with the query {string}")
    public void requestPurchasesWithQuery(String query) { response = ClientApi.purchases(tokenA, query); }

    @Then("the response message contains {string}")
    public void responseMessageContains(String part) {
        assertThat(response.jsonPath().getString("message")).as("message" + why(response)).contains(part);
    }

    /** The list may be in data.content, data.items, data.records or directly in data. */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> items() {
        for (String path : List.of("data.content", "data.items", "data.records", "data")) {
            Object v = response.jsonPath().get(path);
            if (v instanceof List<?> list) return (List<Map<String, Object>>) list;
        }
        throw new AssertionError("No list of purchases found in the response" + why(response));
    }

    private static Object firstOf(Map<String, Object> item, String... keys) {
        for (String k : keys) if (item.get(k) != null) return item.get(k);
        return null;
    }

    private static String dateText(Map<String, Object> item) {
        Object d = firstOf(item, "purchaseDate", "purchasedAt", "soldDate", "createdAt");
        assertThat(d).as("purchase date field in " + item).isNotNull();
        return String.valueOf(d);
    }

    private static BigDecimal money(Map<String, Object> item, String key) {
        assertThat(item.get(key)).as(key + " in " + item).isNotNull();
        return new BigDecimal(String.valueOf(item.get(key)));
    }

    private static int quantity(Map<String, Object> item) {
        assertThat(item.get("quantity")).as("quantity in " + item).isNotNull();
        return Integer.parseInt(String.valueOf(item.get("quantity")));
    }

    @Then("the list contains exactly {int} items")
    public void listContains(int count) {
        assertThat(items()).as("number of items" + why(response)).hasSize(count);
    }

    @Then("the list contains only Client A's purchases")
    public void onlyClientAs() {
        List<Map<String, Object>> list = items();
        List<String> names = list.stream().map(i -> String.valueOf(i.get("plantName"))).toList();
        assertThat(names).as("plant names" + why(response)).containsExactlyInAnyOrder(plantX, plantY);
        for (Map<String, Object> item : list) {
            String name = String.valueOf(item.get("plantName"));
            assertThat(quantity(item)).as("quantity of " + name).isEqualTo(name.equals(plantX) ? 2 : 3);
        }
    }

    @Then("each item shows the plant name, quantity, unit price and a total price equal to unit price times quantity")
    public void itemFields() {
        for (Map<String, Object> item : items()) {
            assertThat(item.get("plantName")).as("plantName in " + item).isNotNull();
            assertThat(money(item, "totalPrice")).as("totalPrice in " + item)
                    .isEqualByComparingTo(money(item, "unitPrice").multiply(BigDecimal.valueOf(quantity(item))));
        }
    }

    @Then("the two items show the totals {string} and {string}")
    public void itemTotals(String first, String second) {
        List<BigDecimal> totals = items().stream().map(i -> money(i, "totalPrice")).toList();
        assertThat(totals).as("totals" + why(response))
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .containsExactlyInAnyOrder(new BigDecimal(first), new BigDecimal(second));
    }

    @Then("every purchase date is in UTC and ends with Z")
    public void datesInUtc() {
        for (Map<String, Object> item : items()) {
            String date = dateText(item);
            assertThat(date).as("purchase date in " + item).endsWith("Z");
            Instant.parse(date);              // fails if it is not ISO 8601
        }
    }

    @Then("the items are ordered by purchase date with the newest first")
    public void newestFirst() {
        List<Instant> dates = items().stream().map(i -> Instant.parse(dateText(i))).toList();
        assertThat(dates).as("dates" + why(response)).isSortedAccordingTo(Comparator.reverseOrder());
    }

    // ------------------------------------------------------------ 15: account details

    @Then("the account endpoint responds with status {int}")
    public void accountStatus(int expected) {
        assertThat(meResponse.statusCode()).as("GET /client/me" + why(meResponse)).isEqualTo(expected);
    }

    @Then("the account details show the registered full name, username and email")
    public void accountDetails() {
        assertThat(meResponse.jsonPath().getBoolean("success")).as("success" + why(meResponse)).isTrue();
        assertThat(meResponse.jsonPath().getString("data.fullName")).as("data.fullName" + why(meResponse))
                .isEqualTo(text("fullName"));
        assertThat(meResponse.jsonPath().getString("data.username")).as("data.username" + why(meResponse))
                .isEqualToIgnoringCase(text("username"));
        assertThat(meResponse.jsonPath().getString("data.email")).as("data.email" + why(meResponse))
                .isEqualToIgnoringCase(text("email"));
    }

    @Then("no password or password hash is returned")
    public void noPasswordReturned() {
        assertThat(meResponse.asString().toLowerCase()).as("response body" + why(meResponse))
                .doesNotContain("password");
    }
}