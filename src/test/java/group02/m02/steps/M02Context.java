package group02.m02.steps;

import group02.m02.M02Config;
import group02.m02.api.CategoryApi;
import io.restassured.response.Response;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/** One fresh copy per scenario (PicoContainer). Holds the driver and the test data. */
public class M02Context {

    public record Cat(int id, String name) {
    }

    public final CategoryApi api = new CategoryApi();
    public final Map<String, Cat> cats = new HashMap<>();
    public final Deque<Integer> createdCategories = new ArrayDeque<>();
    public final Deque<Integer> createdPlants = new ArrayDeque<>();
    public Response response;
    public String token;
    private String adminToken;
    private WebDriver driver;

    public String admin() {
        if (adminToken == null) adminToken = api.adminToken();
        return adminToken;
    }

    public WebDriver driver() {
        if (driver == null) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--window-size=1280,900");
            if (Boolean.parseBoolean(M02Config.get("headless"))) options.addArguments("--headless=new");
            options.setExperimentalOption("prefs", Map.of(
                    "credentials_enable_service", false,
                    "profile.password_manager_leak_detection", false));
            driver = new ChromeDriver(options);
        }
        return driver;
    }

    public WebDriver driverIfOpen() {
        return driver;
    }

    public static String unique(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyz";
        StringBuilder s = new StringBuilder("Q");
        while (s.length() < length) {
            s.append(chars.charAt(ThreadLocalRandom.current().nextInt(chars.length())));
        }
        return s.toString();
    }

    /** Remember anything the app created, so it can be removed afterwards. */
    public void track(Response res) {
        if (res.statusCode() == 201) createdCategories.push(res.<Integer>path("data.id"));
    }

    public Cat makeCategory(String alias, Integer parentId) {
        String name = unique(8);
        Response res = api.create(admin(), name, parentId);
        if (res.statusCode() != 201) throw new IllegalStateException("Setup failed: " + res.asString());
        track(res);
        Cat cat = new Cat(res.path("data.id"), name);
        cats.put(alias, cat);
        return cat;
    }

    public void makePlant(int categoryId) {
        Response res = api.createPlant(admin(), unique(12), categoryId);
        if (res.statusCode() != 201) throw new IllegalStateException("Plant setup failed: " + res.asString());
        createdPlants.push(res.<Integer>path("data.id"));
    }

    public Cat cat(String alias) {
        Cat c = cats.get(alias);
        if (c == null) throw new IllegalStateException("No test category called " + alias);
        return c;
    }

    /** Retries a check until it passes or the timeout ends. Replaces Thread.sleep. */
    public void eventually(Runnable check) {
        try {
            new FluentWait<>(driver())
                    .withTimeout(Duration.ofSeconds(Long.parseLong(M02Config.get("timeout.seconds"))))
                    .pollingEvery(Duration.ofMillis(250))
                    .ignoring(AssertionError.class)
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        check.run();
                        return true;
                    });
        } catch (org.openqa.selenium.TimeoutException timeout) {
            // report the check that kept failing (a failed test), not the wait that ran out (a broken test)
            if (timeout.getCause() instanceof AssertionError failed) {
                throw failed;
            }
            throw timeout;
        }
    }
}
