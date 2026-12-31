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
 * "Boston Fern k7q" (plant) or "Indoork7q" (category, 3-10 characters).
 */
public class TestData {

    private static final SecureRandom RANDOM = new SecureRandom();

    private String code = newCode();
    private final Map<String, Integer> categoryIds = new LinkedHashMap<>();
    private final Map<String, Integer> plantIds = new LinkedHashMap<>();

    /**
     * Letter, digit, letter, e.g. "k7q". The digit matters: a code of 3 letters can sit inside
     * a normal word ("den" in "Gardenia"), and then a search for it finds other people's plants.
     */
    public static String newCode() {
        return "" + (char) ('a' + RANDOM.nextInt(26)) + RANDOM.nextInt(10) + (char) ('a' + RANDOM.nextInt(26));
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

    /** Turns "Boston Fern k7q" back into "Boston Fern" for readable comparisons. */
    public String plainName(String realName) {
        String suffix = " " + code;
        return realName.endsWith(suffix) ? realName.substring(0, realName.length() - suffix.length()) : realName;
    }
}
