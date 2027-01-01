package group02.m01.steps;

import io.cucumber.java.en.*;
import group02.m01.pages.ClientHeaderPage;
import group02.m01.pages.ClientLoginPage;
import group02.m01.pages.ClientRegisterPage;
import io.cucumber.datatable.DataTable;
import group02.m01.support.TestData;
import org.openqa.selenium.By;

import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

public class ClientRegisterSteps {
    private final TestContext ctx;
    private ClientRegisterPage register;
    private ClientHeaderPage page;

    private String fullName = "Auto Tester";
    private String email = TestData.uniqueEmail();
    private String username = TestData.uniqueUsername(10);
    private String password = "Abcd1234";
    private String confirm = null;      // null means "same as password"
    private String existingUsername, existingEmail;

    private void submitForm() {
        register.fillForm(fullName, email, username, password, confirm == null ? password : confirm);
        register.submit();
    }

    public ClientRegisterSteps(TestContext ctx) { this.ctx = ctx; }

    private ClientHeaderPage page() {
        if (page == null) page = new ClientHeaderPage(ctx.driver);
        return page;
    }

    @Then("the Plant Catalog is displayed")
    public void catalogDisplayed() {
        assertThat(page().waitForUrlContaining("/client/plants"))
                .as("Expected the Plant Catalog but the URL was " + page().currentUrl())
                .isTrue();
    }

    @Given("a Guest opens the registration page")
    public void openRegistration() {
        register = new ClientRegisterPage(ctx.driver);
        register.open();
    }

    @When("the Guest registers a new account with valid details")
    public void registerValid() {
        // unique every run, because usernames and emails must be unique (4-20 chars: letters, numbers, _)
        String unique = String.valueOf(System.currentTimeMillis() % 100000000L);
        String username = "reg_" + unique;                 // e.g. reg_41532987 (12 chars)
        register.fillForm("Auto Tester", username + "@test.com", username, "Abcd1234", "Abcd1234");
        register.submit();
    }

    @Then("the Client login page is displayed")
    public void loginPageDisplayed() {
        assertThat(page().waitForUrlContaining("/client/login"))
                .as("Expected /client/login but the URL was " + page().currentUrl())
                .isTrue();
    }

    @Then("the login card shows the message {string}")
    public void loginPageMessage(String message) {
        assertThat(page().waitForBodyText(message))
                .as("Message '" + message + "' not found on the login page")
                .isTrue();
    }

    @When("the Guest submits the registration form with all fields empty")
    public void submitEmpty() {
        register.submit();
    }

    @Then("these messages are shown below the fields:")
    public void messagesBelowFields(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            String field = row.get("field");
            String message = row.get("message");
            assertThat(register.waitForMessageBelow(field, message))
                    .as("Expected '" + message + "' below " + field
                            + " but that block shows: " + register.textOfField(field))
                    .isTrue();
        }
    }

    @Then("the Guest stays on the registration page")
    public void staysOnRegistration() {
        assertThat(register.currentUrl()).contains("/client/register");
    }

    @Then("the link {string} is displayed")
    public void linkDisplayed(String text) {
        assertThat(register.isLoginLinkDisplayed(text.trim()))
                .as("Link '" + text + "' should be displayed").isTrue();
    }

    @When("the Guest registers with the {string} set to {string}")
    public void registersWithFieldSetTo(String field, String value) {
        String v = TestData.expand(value);
        switch (field) {
            case "Full Name" -> fullName = v;
            case "Email"     -> email = v;
            case "Username"  -> username = v;
            case "Password"  -> password = v;
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        }
        submitForm();
    }

    @When("the Guest registers with a unique {string} of {int} characters")
    public void registersWithUniqueOfLength(String field, int length) {
        if (!field.equals("Username")) throw new IllegalArgumentException("Only Username is supported");
        username = TestData.uniqueUsername(length);
        submitForm();
    }

    @Then("the message {string} is shown below {string}")
    public void messageBelow(String message, String field) {
        assertThat(register.waitForMessageBelow(field, message))
                .as("Expected '" + message + "' below " + field + " but that block shows: "
                        + register.textOfField(field))
                .isTrue();
    }

    @Then("the registration is accepted")
    public void registrationAccepted() {
        boolean onLogin = page().waitForUrlContaining("/client/login");
        String pageText = ctx.driver.findElement(org.openqa.selenium.By.tagName("body")).getText();
        assertThat(onLogin)
                .as("Registration should go to the login page, but the URL was " + page().currentUrl()
                        + "\nEmail used (" + email.length() + " chars): " + email
                        + "\nPage text:\n" + pageText)
                .isTrue();
        assertThat(page().waitForBodyText("Registration successful. Please log in.")).isTrue();
    }



    @When("the Guest logs in with the new username and password {string}")
    public void loginWithNewAccount(String pass) {
        new ClientLoginPage(ctx.driver).login(username, TestData.expand(pass));
    }

    @Then("the Guest is logged in")
    public void guestLoggedIn() {
        assertThat(new ClientLoginPage(ctx.driver).waitUntilLoggedIn())
                .as("Login should leave /client/login").isTrue();
    }

    @Then("the login is rejected with {string}")
    public void loginRejected(String message) {
        assertThat(page().waitForBodyText(message)).as("Message '" + message + "' not shown").isTrue();
        assertThat(page().currentUrl()).contains("/client/login");
    }

    @When("the Guest registers with Password {string} and Confirm Password {string}")
    public void passwordAndConfirm(String p, String c) {
        password = TestData.expand(p);
        confirm = TestData.expand(c);
        submitForm();
    }

    @Then("the {string} field masks its input")
    public void fieldMasks(String label) {
        assertThat(register.inputType(label)).isEqualTo("password");
    }

    @When("the Guest registers with an Email of {int} characters")
    public void emailOfLength(int length) {
        email = TestData.emailOfLength(length);
        assertThat(email).hasSize(length);
        submitForm();
    }

    @Given("a Client account exists with a unique username and email")
    public void accountExists() {
        existingUsername = TestData.uniqueUsername(10);
        existingEmail = TestData.uniqueEmail();
        register = new ClientRegisterPage(ctx.driver);
        register.open();
        register.fillForm("Existing User", existingEmail, existingUsername, "Abcd1234", "Abcd1234");
        register.submit();
        assertThat(page().waitForUrlContaining("/client/login"))
                .as("Setup: the first account should be created").isTrue();
    }

    @When("the Guest registers with the same username in upper case")
    public void sameUsernameUpper() {
        username = existingUsername.toUpperCase();
        submitForm();
    }

    @When("the Guest registers with the same email in upper case")
    public void sameEmailUpper() {
        email = existingEmail.toUpperCase();
        submitForm();
    }

    @When("the Guest registers with spaces around the Full Name, Email and Username")
    public void spacesAround() {
        fullName = "   Auto Tester   ";
        email = "   " + email + "   ";
        username = "   " + username + "   ";
        submitForm();
    }

    @When("the Guest registers with a unique Username of {int} characters surrounded by spaces")
    public void usernameWithSpaces(int length) {
        username = "  " + TestData.uniqueUsername(length) + "  ";
        submitForm();
    }

    @Then("the registration form is not displayed")
    public void registrationFormNotDisplayed() {
        assertThat(ctx.driver.findElement(By.tagName("body")).getText())
                .doesNotContain("Create an account");
    }
}