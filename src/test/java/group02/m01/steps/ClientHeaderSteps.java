package group02.m01.steps;

import io.cucumber.java.en.*;
import group02.m01.pages.ClientHeaderPage;
import group02.m01.pages.ClientLoginPage;
import static org.assertj.core.api.Assertions.assertThat;

public class ClientHeaderSteps {
    private final TestContext ctx;
    private ClientHeaderPage header;

    public ClientHeaderSteps(TestContext ctx) { this.ctx = ctx; }

    private ClientHeaderPage header() {
        if (header == null) header = new ClientHeaderPage(ctx.driver);
        return header;
    }

    @Given("a Guest opens the Client page {string}")
    public void guestOpens(String path) { header().open(path); }

    @Given("the Client {string} is logged in with password {string}")
    public void clientLoggedIn(String user, String pass) {
        ClientLoginPage login = new ClientLoginPage(ctx.driver);
        login.open();
        login.login(user, pass);
        assertThat(login.waitUntilLoggedIn())
                .as("Login should leave /client/login").isTrue();
    }

    @When("the Client opens the page {string}")
    public void clientOpens(String path) { header().open(path); }

    @Then("the header shows {string}")
    public void headerShows(String text) {
        assertThat(header().waitForHeaderToContain(text))
                .as("Header should contain '" + text + "' but was: " + header().headerText())
                .isTrue();
    }

    @Then("the header shows the username {string}")
    public void headerShowsUsername(String username) {
        header().waitForHeaderToContain(username);
        assertThat(header().headerText()).containsPattern("\\b" + username.toLowerCase() + "\\b");
    }

    @Then("the header does not show {string}")
    public void headerDoesNotShow(String text) {
        assertThat(header().headerText())
                .as("Header should NOT contain '" + text + "'")
                .doesNotContain(text.toLowerCase());
    }
}