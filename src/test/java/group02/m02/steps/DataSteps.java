package group02.m02.steps;

import io.cucumber.java.en.Given;

public class DataSteps {
    private final M02Context ctx;

    public DataSteps(M02Context ctx) {
        this.ctx = ctx;
    }

    @Given("a main category {word} exists")
    public void mainCategory(String alias) {
        ctx.makeCategory(alias, null);
    }

    @Given("a sub-category {word} exists under {word}")
    public void subCategory(String alias, String parent) {
        ctx.makeCategory(alias, ctx.cat(parent).id());
    }

    @Given("{int} plant(s) exist(s) in {word}")
    public void plants(int count, String alias) {
        for (int i = 0; i < count; i++) ctx.makePlant(ctx.cat(alias).id());
    }

    @Given("at least {int} categories exist")
    public void atLeast(int count) {
        for (int i = ctx.api.all(ctx.admin()).size(); i < count; i++) ctx.makeCategory("filler" + i, null);
    }
}
