package group02.m04.steps;

import group02.m04.api.PlantApi;
import group02.m04.api.PurchaseApi;
import group02.m04.api.SalesApi;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TestData {

    private final TestContext ctx;
    private final String code = UUID.randomUUID().toString().substring(0, 6);
    private final Map<String, Long> plantIds = new HashMap<>();
    private final Map<String, BigDecimal> prices = new HashMap<>();
    private final Map<String, Long> saleIds = new HashMap<>();
    private Long mainCategoryId;
    private Long subCategoryId;

    public TestData(TestContext ctx) {
        this.ctx = ctx;
    }

    public void addPlant(String plant, BigDecimal price, int stock) {
        if (mainCategoryId == null) {
            mainCategoryId = PlantApi.createCategory(ctx.adminToken(), "M" + code, null);
            subCategoryId = PlantApi.createCategory(ctx.adminToken(), "S" + code, mainCategoryId);
        }
        plantIds.put(plant, PlantApi.createPlant(ctx.adminToken(), fullName(plant), subCategoryId, price, stock));
        prices.put(plant, price);
    }

    public void changeStock(String plant, int stock) {
        PlantApi.updatePlant(ctx.adminToken(), plantId(plant), fullName(plant), subCategoryId, prices.get(plant), stock);
    }

    public void changePrice(String plant, BigDecimal price) {
        prices.put(plant, price);
        changeStock(plant, stockOf(plant));
    }

    public void sell(String customer, String plant, int quantity) {
        long id = switch (customer) {
            case "Admin" -> SalesApi.sell(ctx.adminToken(), plantId(plant), quantity)
                    .then().statusCode(201).extract().jsonPath().getLong("data.id");
            case "user" -> buy(ctx.clientToken(), plant, quantity);
            case "Admin_m04" -> buy(ctx.adminLikeClientToken(), plant, quantity);
            default -> throw new IllegalArgumentException("Unknown customer: " + customer);
        };
        saleIds.put(plant, id);
    }

    public long plantId(String plant) {
        return plantIds.get(plant);
    }

    public long saleId(String plant) {
        return saleIds.get(plant);
    }

    public int stockOf(String plant) {
        return PlantApi.getStock(ctx.adminToken(), plantId(plant));
    }

    public String code() {
        return code;
    }

    public String fullName(String plant) {
        return plant + " " + code;
    }

    public String shortName(String text) {
        return text.replace(" " + code, "");
    }

    public List<String> ourSales(List<String> plants, List<String> customers) {
        List<String> sales = new ArrayList<>();
        for (int i = 0; i < plants.size(); i++) {
            if (plants.get(i).endsWith(code)) {
                sales.add(shortName(plants.get(i)) + " by " + customers.get(i));
            }
        }
        return sales;
    }

    public static List<String> split(String text) {
        return text.isEmpty() ? List.of() : Arrays.asList(text.split(", "));
    }

    public void deleteAll() {
        if (mainCategoryId == null) {
            return;
        }
        for (long saleId : SalesApi.findIds(ctx.adminToken(), code)) {
            SalesApi.delete(ctx.adminToken(), saleId);
        }
        for (long plantId : plantIds.values()) {
            PlantApi.deletePlant(ctx.adminToken(), plantId);
        }
        PlantApi.deleteCategory(ctx.adminToken(), subCategoryId);
        PlantApi.deleteCategory(ctx.adminToken(), mainCategoryId);
    }

    private long buy(String token, String plant, int quantity) {
        return PurchaseApi.buy(token, plantId(plant), quantity)
                .then().statusCode(201).extract().jsonPath().getLong("data.id");
    }
}
