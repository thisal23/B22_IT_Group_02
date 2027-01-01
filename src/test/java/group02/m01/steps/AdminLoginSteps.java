package group02.m01.steps;
import io.cucumber.java.en.*;
import group02.m01.pages.AdminLoginPage;
import static org.assertj.core.api.Assertions.assertThat;

public class AdminLoginSteps {
    private final TestContext ctx;
    private AdminLoginPage page;
    public AdminLoginSteps(TestContext ctx) { this.ctx = ctx; }

    @Given("the Admin opens the login page")
    public void open() { page = new AdminLoginPage(ctx.driver); page.open(); }

    @When("the Admin logs in with username {string} and password {string}")
    public void login(String u, String p) { page.login(u, p); }

    @Then("the Dashboard is displayed")
    public void dashboard() {
        assertThat(page.waitForUrlContaining("/admin/dashboard"))
                .as("Expected the Dashboard, but the URL was " + ctx.driver.getCurrentUrl())
                .isTrue();
    }

    @Then("the error {string} is displayed")
    public void error(String msg) {
        assertThat(page.waitForText(msg)).contains(msg);
    }
}