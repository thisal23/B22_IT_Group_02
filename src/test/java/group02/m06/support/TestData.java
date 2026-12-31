package group02.m06.support;

import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The data one scenario creates. There is no reset endpoint (SRS v2.2), so every scenario
 * builds its own categories and plants, and gives them a short random code so they never
 * clash with other members' data or with an earlier run (Week 10: independent, repeatable).
 *
 * The feature files use plain names such as "Boston Fern". The real record is
 * "Boston Fern qkt" (plant) or "Indoorqkt" (category, 3-10 characters).
 */
public class TestData {

    private static final SecureRandom RANDOM = new SecureRandom();

    private String code = newCode();
    private final Map<String, Integer> categoryIds = new LinkedHashMap<>();
    private final Map<String, Integer> plantIds = new LinkedHashMap<>();

    public static String newCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            sb.append((char) ('a' + RANDOM.nextInt(26)));
        }
        return sb.toString();
    }

    /** Used only when a generated category name already exists. */
    public void renewCode() {
        code = newCode();
    }

    public String code() {
        return code;
    }

    public String realPlantName(String name) {
        return name + " " + code;
    }

    public String realCategoryName(String name) {
        return name + code;
    }

    public void rememberCategory(String path, int id) {
        categoryIds.put(path, id);
    }

    public Integer categoryId(String path) {
        return categoryIds.get(path);
    }

    public void rememberPlant(String name, int id) {
        plantIds.put(name, id);
    }

    public int plantId(String name) {
        Integer id = plantIds.get(name);
        if (id == null) {
            throw new IllegalStateException("No plant called '" + name + "' was created in this scenario");
        }
        return id;
    }

    /** Fills in {code} (lower case) and {CODE} (capitals) in a search text from a feature file. */
    public String withCode(String text) {
        return text.replace("{code}", code).replace("{CODE}", code.toUpperCase());
    }

    /** Turns "Boston Fern qkt" back into "Boston Fern" for readable comparisons. */
    public String plainName(String realName) {
        String suffix = " " + code;
        return realName.endsWith(suffix) ? realName.substring(0, realName.length() - suffix.length()) : realName;
    }
}
