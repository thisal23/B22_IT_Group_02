package group02.m06.steps;

import group02.common.Config;
import group02.m06.pages.PlantDetailsPage;
import group02.m06.support.Browser;
import group02.m06.support.M06Context;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;

/** M06-UI-06, 07 and 16: Plant Details, and Buy for a Guest. */
public class DetailsUiSteps {

    private final M06Context ctx;
    private final Browser browser;

    public DetailsUiSteps(M06Context ctx, Browser browser) {
        this.ctx = ctx;
        this.browser = browser;
    }

    private PlantDetailsPage details() {
        return browser.details();
    }

    private String realPath(String path) {
        String[] parts = path.split(">");
        return ctx.data.realCategoryName(parts[0].trim()) + " > " + ctx.data.realCategoryName(parts[1].trim());
    }

    @When("the Guest opens the details of {string}")
    public void openDetails(String name) {
        browser.catalog().openDetailsOf(ctx.data.realPlantName(name));
        details().waitUntilLoaded();
    }

    @When("the Guest clicks Back to Catalog")
    public void backToCatalog() {
        details().clickBackToCatalog();
        details().waitForPath("/client/plants");
    }

    @When("a Guest opens the Plant Details page for the ID {string}")
    public void openById(String id) {
        details().open(id);
    }

    @When("the Guest clicks Buy on {string}")
    public void clickBuyInCatalog(String name) {
        browser.catalog().clickBuyOn(ctx.data.realPlantName(name));
    }

    @When("the Guest logs in as the Client {string}")
    public void logIn(String username) {
        browser.clientLogin().logInAs(username, passwordOf(username));
    }

    @When("the Client logs out and clicks Buy on the Plant Details page of {string}")
    public void logOutAndBuyFromDetails(String name) {
        browser.clientLogin().logOut();
        details().open(String.valueOf(ctx.data.plantId(name)));
        details().clickBuy();
    }

    @Then("the Plant Details page shows {string}, {string}, {string} and an {word} {string} badge with a Buy button")
    public void detailsShown(String name, String path, String price, String colour, String badge) {
        assertThat(details().currentPath(), equalTo("/client/plants/" + ctx.data.plantId(name)));
        assertThat(details().plantName(), equalTo(ctx.data.realPlantName(name)));
        assertThat(details().categoryPath(), equalTo(realPath(path)));
        assertThat(details().price(), equalTo(price));
        assertThat(details().badgeText(), equalTo(badge));
        assertThat(details().badgeColour(), equalTo(colour));
        assertThat("Buy button enabled", details().buyButtonEnabled(), is(true));
    }

    @Then("the browser tab title is {string}")
    public void tabTitle(String title) {
        String plantName = title.substring(0, title.indexOf(" | "));
        assertThat(details().title(), equalTo(title.replace(plantName, ctx.data.realPlantName(plantName))));
    }

    @Then("the catalog opens with the search {string} still applied")
    public void catalogKeepsSearch(String search) {
        String text = ctx.data.withCode(search);
        browser.catalog().waitUntilLoaded();
        assertThat(browser.catalog().currentPath(),
                equalTo("/client/plants?search=" + URLEncoder.encode(text, StandardCharsets.UTF_8)));
        assertThat(browser.catalog().searchBoxText(), equalTo(text));
    }

    @Then("the page shows {string} and {string}")
    public void notFound(String message, String hint) {
        assertThat("not-found panel shown", details().notFoundShown(), is(true));
        assertThat(details().notFoundMessage(), equalTo(message));
        assertThat(details().notFoundHint(), equalTo(hint));
    }

    @Then("the Client login page opens")
    public void loginPageOpens() {
        browser.clientLogin().waitForPath("/client/login");
        assertThat(browser.clientLogin().currentPath(), startsWith("/client/login?returnTo="));
    }

    @Then("the Buy Plant page of {string} opens")
    public void buyPageOpens(String name) {
        String path = "/client/plants/" + ctx.data.plantId(name) + "/buy";
        browser.buy().waitForPath(path);
        browser.buy().waitUntilLoaded();
        assertThat(browser.buy().currentPath(), equalTo(path));
        assertThat(browser.buy().plantName(), equalTo(ctx.data.realPlantName(name)));
    }

    static String passwordOf(String username) {
        if (username.equals(Config.clientUsername())) {
            return Config.clientPassword();
        }
        throw new IllegalArgumentException("No password in config.properties for " + username);
    }
}
