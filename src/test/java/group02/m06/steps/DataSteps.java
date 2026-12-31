package group02.m06.steps;

import group02.m06.support.Apis;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;

import java.util.Map;

/** Givens that build the store data a scenario needs (Arrange). Shared by API and UI features. */
public class DataSteps {

    private final Apis apis;

    public DataSteps(Apis apis) {
        this.apis = apis;
    }

    @Given("these plants exist:")
    public void thesePlantsExist(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            apis.setup().plant(row.get("name"), row.get("category"), row.get("price"),
                    Integer.parseInt(row.get("quantity")));
        }
    }

    @Given("14 plants exist for this test and one of them is priced 12.5")
    public void fourteenPlants() {
        String[] names = {"Aloe", "Bamboo", "Cactus", "Daisy", "Echeveria", "Fern", "Gardenia",
                "Hosta", "Ivy", "Jasmine", "Kalanchoe", "Lavender", "Mint", "Neem"};
        for (int i = 0; i < names.length; i++) {
            String price = i == 4 ? "12.5" : (10 + i) + ".00";
            apis.setup().plant(names[i], i % 2 == 0 ? "Indoor > Ferns" : "Indoor > Palms", price, 10);
        }
    }

    @Given("these categories exist: {string}, {string} and {string}")
    public void theseCategoriesExist(String first, String second, String third) {
        apis.setup().category(first);
        apis.setup().category(second);
        apis.setup().category(third);
    }
}
