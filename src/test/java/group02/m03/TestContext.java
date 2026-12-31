package group02.m03;

import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TestContext {

    public String token;
    public String prefix;
    public String lastName;
    public Response response;
    public WebDriver driver;
    public Map<String, Object> snapshot = new LinkedHashMap<>();
    public final List<Integer> plantIds = new ArrayList<>();
    public final List<Integer> categoryIds = new ArrayList<>();
    public final List<Integer> saleIds = new ArrayList<>();
    public final Map<String, Integer> plants = new LinkedHashMap<>();
    public final Map<String, Integer> categories = new LinkedHashMap<>();

    public void trackPlant(int id, String name) {
        if (!plantIds.contains(id)) {
            plantIds.add(id);
        }
        plants.put(name, id);
    }

    public void trackCategory(int id, String name) {
        if (!categoryIds.contains(id)) {
            categoryIds.add(id);
        }
        categories.put(name, id);
    }

    public void trackSale(int id) {
        if (!saleIds.contains(id)) {
            saleIds.add(id);
        }
    }
}
