package group02.m06.steps;

import group02.m06.support.M06Context;
import io.cucumber.java.en.Then;

import java.util.List;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

/** Checks on the last API response that many scenarios share (Assert). */
public class ResponseSteps {

    private final M06Context ctx;

    public ResponseSteps(M06Context ctx) {
        this.ctx = ctx;
    }

    @Then("the response status is {int}")
    public void status(int status) {
        ctx.response.then().statusCode(status);
    }

    @Then("the response message is {string}")
    public void message(String message) {
        ctx.response.then().body("message", equalTo(message));
    }

    @Then("the response is not successful with the message {string}")
    public void failedWith(String message) {
        ctx.response.then().body("success", equalTo(false)).body("message", equalTo(message));
    }

    @Then("the field {string} has the error {string}")
    public void fieldError(String field, String error) {
        ctx.response.then().body("errors." + field, equalTo(error));
    }

    @Then("the results are empty")
    public void resultsEmpty() {
        List<Object> content = ctx.response.jsonPath().getList("data.content");
        assertThat("data.content", content, empty());
    }
}
