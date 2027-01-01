package group02.m06.support;

import group02.m06.api.AdminApi;
import io.restassured.response.Response;

/**
 * Builds the categories and plants a scenario asks for, through the Admin API.
 * Category paths are written "Indoor > Ferns" (main > sub), as in SRS 7.3.
 */
public class StoreSetup {

    private final AdminApi admin;
    private final TestData data;

    public StoreSetup(AdminApi admin, TestData data) {
        this.admin = admin;
        this.data = data;
    }

    public int category(String path) {
        Integer known = data.categoryId(path);
        if (known != null) {
            return known;
        }
        String[] parts = path.split(">");
        String main = parts[0].trim();
        Integer mainId = data.categoryId(main);
        if (mainId == null) {
            mainId = create(main, null);
            data.rememberCategory(main, mainId);
        }
        if (parts.length == 1) {
            return mainId;
        }
        int subId = create(parts[1].trim(), mainId);
        data.rememberCategory(path, subId);
        return subId;
    }

    private int create(String name, Integer parentId) {
        Response response = admin.createCategory(data.realCategoryName(name), parentId);
        if (response.statusCode() == 409 && parentId == null && data.categoryId(name) == null) {
            // An earlier run used the same random code: pick another one and try again.
            data.renewCode();
            response = admin.createCategory(data.realCategoryName(name), null);
        }
        return response.then().statusCode(201).extract().path("data.id");
    }

    public int plant(String name, String categoryPath, String price, int quantity) {
        int categoryId = category(categoryPath);
        int id = admin.createPlant(data.realPlantName(name), categoryId, price, quantity)
                .then().statusCode(201)
                .extract().path("data.id");
        data.rememberPlant(name, id);
        return id;
    }
}
