package group02.m05.steps;

import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import group02.m05.TestConfig;
import group02.m05.api.ApiSupport;
import group02.m05.pages.AdminLoginPage;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class AdminUiCaseSteps {
    private WebDriver driver;
    private WebDriverWait wait;

    @When("I execute UI case {string}")
    public void executeUiCase(String caseId) {
        driver = newDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            loginAsAdmin(driver);
            switch (caseId) {
                case "M05-UI-01" -> dashboardLayoutAndCards();
                case "M05-UI-02" -> dashboardValuesMatchLists();
                case "M05-UI-03" -> plantCategoryFilterShowsMatchingPlants();
                case "M05-UI-04" -> salesCardHasFormattedTotals();
                case "M05-UI-05" -> dashboardLinksOpenTheirPages();
                case "M05-UI-06" -> dashboardLoadingAndErrorStates();
                case "M05-UI-07" -> usersPageLayoutAndPaging();
                case "M05-UI-08" -> searchNeedsSubmitAndMatchesEmail();
                case "M05-UI-09" -> statusFilterWorksWithSearch();
                case "M05-UI-10" -> sortableUserHeadersWork();
                case "M05-UI-11" -> logoutInAnotherTabShowsExpiredMessage();
                case "M05-UI-12" -> cancellingDeactivationKeepsUserActive();
                case "M05-UI-13" -> activatingUserUpdatesDashboard();
                case "M05-UI-14" -> staleUserActionsShowErrors();
                case "M05-UI-15" -> clientDeactivationAndReactivation();
                default -> fail("Unknown UI test case: " + caseId);
            }
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    private void dashboardLayoutAndCards() {
        driver.get(TestConfig.baseUrl() + "/admin/dashboard");
        waitForBody("Categories");
        assertEquals("Dashboard | QA Training App Admin", driver.getTitle());
        String body = driver.findElement(By.tagName("body")).getText();
        for (String expected : List.of("QA Training App · Admin", "Dashboard", "Categories",
                "Plants", "Sales", "Client Users", "View categories", "View plants",
                "View sales", "View users", "Total revenue")) {
            assertTrue(body.contains(expected), "Dashboard is missing: " + expected);
        }
        assertTrue(driver.findElement(By.tagName("body")).getText().contains(TestConfig.adminUsername()));
        assertEquals("3", metric("Main categories"));
        assertEquals("5", metric("Sub-categories"));
        assertEquals("8", metric("Total plants"));
        assertEquals("3", metric("Low stock"));
        assertEquals("3", metric("Total sales"));
        assertEquals("69.75", metric("Total revenue").replace(",", ""));
        assertEquals("5", metric("Total"));
        assertEquals("3", metric("Active"));
        assertEquals("2", metric("Inactive"));
        List<WebElement> navigation = driver.findElements(By.cssSelector("nav a"));
        assertEquals(List.of("/admin/dashboard", "/admin/categories", "/admin/plants", "/admin/sales",
                        "/admin/users"),
                navigation.stream().map(link -> link.getAttribute("href")
                        .substring(TestConfig.baseUrl().length())).toList());
        assertActiveAdminNav("/admin/dashboard");
    }

    private void dashboardValuesMatchLists() {
        driver.get(TestConfig.baseUrl() + "/admin/dashboard");
        waitForBody("Total revenue");
        Map<String, Object> summary = adminGet("/api/admin/dashboard/summary").jsonPath().getMap("data");
        Map<String, Object> categories = castMap(summary.get("categories"));
        Map<String, Object> plants = castMap(summary.get("plants"));
        Map<String, Object> sales = castMap(summary.get("sales"));
        Map<String, Object> users = castMap(summary.get("users"));
        assertEquals(((Number) categories.get("mainCategories")).intValue(),
                adminGet("/api/admin/categories/main").jsonPath().getList("data").size());
        assertEquals(((Number) categories.get("subCategories")).intValue(),
                adminGet("/api/admin/categories/sub").jsonPath().getList("data").size());
        assertEquals(((Number) plants.get("total")).intValue(),
                adminGet("/api/admin/plants", Map.of("page", 1, "size", 100))
                        .jsonPath().getList("data.content").size());
        assertEquals(((Number) sales.get("total")).intValue(),
                adminGet("/api/admin/sales", Map.of("page", 1, "size", 100))
                        .jsonPath().getList("data.content").size());
        assertEquals(((Number) users.get("total")).intValue(),
                adminGet("/api/admin/users", Map.of("page", 1, "size", 100))
                        .jsonPath().getList("data.content").size());
        assertEquals(String.valueOf(categories.get("mainCategories")), metric("Main categories"));
        assertEquals(String.valueOf(categories.get("subCategories")), metric("Sub-categories"));
        assertEquals(String.valueOf(plants.get("total")), metric("Total plants"));
        assertEquals(String.valueOf(plants.get("lowStock")), metric("Low stock"));
        assertEquals(String.valueOf(sales.get("total")), metric("Total sales"));
        assertEquals(new java.math.BigDecimal(String.valueOf(sales.get("revenue")))
                .setScale(2).toPlainString(), metric("Total revenue").replace(",", ""));
        assertEquals(String.valueOf(users.get("total")), metric("Total"));
        assertEquals(String.valueOf(users.get("active")), metric("Active"));
        assertEquals(String.valueOf(users.get("inactive")), metric("Inactive"));
        for (String path : List.of("/admin/categories", "/admin/plants", "/admin/sales", "/admin/users")) {
            driver.get(TestConfig.baseUrl() + path);
            assertTrue(driver.getCurrentUrl().endsWith(path));
            String heading = switch (path) {
                case "/admin/categories" -> "Categories";
                case "/admin/plants" -> "Plants";
                case "/admin/sales" -> "Sales";
                default -> "Users";
            };
            waitForBody(heading);
        }
    }

    private void plantCategoryFilterShowsMatchingPlants() {
        // own category and plant, so the case does not depend on sample data being in the database
        String token = ApiSupport.adminToken();
        String code = randomLetters(5);
        String subName = "Ms" + code;
        long mainId = -1;
        long subId = -1;
        long plantId = -1;
        try {
            mainId = createCategory(token, "Mm" + code, null);
            subId = createCategory(token, subName, mainId);
            plantId = createPlant(token, "M05 plant " + code, subId);
            driver.get(TestConfig.baseUrl() + "/admin/plants");
            waitForBody("Search by name");
            new Select(driver.findElement(By.cssSelector("select"))).selectByVisibleText(subName);
            driver.findElement(By.xpath("//button[normalize-space(.)='Search']")).click();
            List<String> displayedCategories = wait.until(d -> {
                if (!d.getCurrentUrl().contains("categoryId=")) {
                    return null;
                }
                try {
                    List<WebElement> rows = d.findElements(By.cssSelector("tbody tr"));
                    if (rows.isEmpty()) {
                        return null;
                    }
                    List<String> categories = new ArrayList<>();
                    for (WebElement row : rows) {
                        categories.add(row.findElement(By.xpath("./td[2]")).getText());
                    }
                    return categories.stream().allMatch(category -> category.contains(subName))
                            ? categories : null;
                } catch (StaleElementReferenceException ignored) {
                    return null;
                }
            });
            assertFalse(displayedCategories.isEmpty(), subName + " category should return plants");
        } finally {
            deleteQuietly(token, "/api/admin/plants/", plantId);
            deleteQuietly(token, "/api/admin/categories/", subId);
            deleteQuietly(token, "/api/admin/categories/", mainId);
        }
    }

    private void salesCardHasFormattedTotals() {
        String adminToken = ApiSupport.adminToken();
        List<Map<String, Object>> plants = adminGet("/api/admin/plants",
                Map.of("page", 1, "size", 100)).jsonPath().getList("data.content");
        Map<String, Object> plant = plants.stream()
                .filter(p -> ((Number) p.get("quantity")).intValue() >= 5)
                .filter(p -> new java.math.BigDecimal(String.valueOf(p.get("price")))
                        .compareTo(new java.math.BigDecimal("250.00")) == 0)
                .findFirst().orElseThrow(() -> new AssertionError("Need a plant with at least five in stock"));
        long plantId = ((Number) plant.get("id")).longValue();
        int oldQuantity = ((Number) plant.get("quantity")).intValue();
        Map<String, Object> plantData = new java.util.HashMap<>(plant);
        List<Map<String, Object>> oldSales = adminGet("/api/admin/sales", Map.of("page", 1, "size", 100))
                .jsonPath().getList("data.content");
        List<Long> oldSaleIds = oldSales.stream()
                .map(sale -> ((Number) sale.get("id")).longValue()).toList();
        long saleId = -1;
        try {
            Map<String, Object> before = adminGet("/api/admin/dashboard/summary").jsonPath()
                    .getMap("data.sales");
            assertEquals(3, ((Number) before.get("total")).intValue());
            assertEquals(new java.math.BigDecimal("69.75"),
                    new java.math.BigDecimal(String.valueOf(before.get("revenue"))).setScale(2));

            driver.get(TestConfig.baseUrl() + "/admin/sales");
            driver.findElement(By.linkText("Sell Plant")).click();
            wait.until(d -> d.getCurrentUrl().endsWith("/admin/sales/new"));
            new Select(driver.findElement(By.id("plantId"))).selectByValue(String.valueOf(plantId));
            driver.findElement(By.id("quantity")).sendKeys("5");
            driver.findElement(By.xpath("//button[normalize-space(.)='Sell']")).click();
            wait.until(d -> d.getCurrentUrl().endsWith("/admin/sales"));
            List<Map<String, Object>> newSales = adminGet("/api/admin/sales",
                    Map.of("page", 1, "size", 100)).jsonPath().getList("data.content");
            saleId = newSales.stream()
                    .map(s -> ((Number) s.get("id")).longValue())
                    .filter(id -> !oldSaleIds.contains(id)).findFirst()
                    .orElseThrow(() -> new AssertionError("The UI did not create a sale"));

            java.math.BigDecimal expectedRevenue = new java.math.BigDecimal(String.valueOf(before.get("revenue")))
                    .add(new java.math.BigDecimal(String.valueOf(plant.get("price")))
                            .multiply(new java.math.BigDecimal("5"))).setScale(2);
            assertEquals(new java.math.BigDecimal("1319.75"), expectedRevenue);
            driver.get(TestConfig.baseUrl() + "/admin/dashboard");
            waitForBody("Total revenue");
            assertEquals("4", metric("Total sales"));
            assertEquals(expectedRevenue.toPlainString(), metric("Total revenue").replace(",", ""));
        } finally {
            long saleToRemove = saleId;
            if (saleToRemove <= 0) {
                List<Map<String, Object>> currentSales = adminGet("/api/admin/sales",
                        Map.of("page", 1, "size", 100)).jsonPath().getList("data.content");
                saleToRemove = currentSales.stream()
                        .filter(s -> !oldSaleIds.contains(((Number) s.get("id")).longValue()))
                        .filter(s -> ((Number) s.get("plantId")).longValue() == plantId)
                        .filter(s -> ((Number) s.get("quantity")).intValue() == 5)
                        .filter(s -> "ADMIN".equals(s.get("customerType")))
                        .map(s -> ((Number) s.get("id")).longValue())
                        .findFirst().orElse(-1L);
            }
            if (saleToRemove > 0) {
                ApiSupport.request("DELETE", "/api/admin/sales/" + saleToRemove, adminToken, null, null);
            }
            updatePlantQuantity(plantData, oldQuantity);
        }
    }

    private void dashboardLinksOpenTheirPages() {
        driver.get(TestConfig.baseUrl() + "/admin/dashboard");
        waitForBody("View users");
        Map<String, String> destinations = Map.of(
                "View categories", "/admin/categories",
                "View plants", "/admin/plants",
                "View sales", "/admin/sales",
                "View users", "/admin/users");
        for (Map.Entry<String, String> entry : destinations.entrySet()) {
            WebElement link = driver.findElement(By.xpath("//a[normalize-space(.)='" + entry.getKey() + "']"));
            assertTrue(link.getAttribute("href").endsWith(entry.getValue()),
                    entry.getKey() + " must open " + entry.getValue());
            link.click();
            wait.until(d -> d.getCurrentUrl().endsWith(entry.getValue()));
            String heading = entry.getKey().substring("View ".length());
            waitForBody(Character.toUpperCase(heading.charAt(0)) + heading.substring(1));
            assertActiveAdminNav(entry.getValue());
            driver.get(TestConfig.baseUrl() + "/admin/dashboard");
            waitForBody("View users");
        }
    }

    private void dashboardLoadingAndErrorStates() {
        cdp("Network.enable", Map.of());
        cdp("Network.setCacheDisabled", Map.of("cacheDisabled", true));
        cdp("Page.enable", Map.of());
        String delayScript = "(() => {"
                + "const target = url => String(url).includes('/api/admin/dashboard/summary');"
                + "window.__qaDelayDashboardRequests = true;"
                + "const nativeFetch = window.fetch && window.fetch.bind(window);"
                + "if (nativeFetch) window.fetch = (input, init) => {"
                + "const url = input && input.url ? input.url : input;"
                + "if (!window.__qaDelayDashboardRequests || !target(url)) return nativeFetch(input, init);"
                + "return new Promise((resolve, reject) => setTimeout(() =>"
                + "nativeFetch(input, init).then(resolve, reject), 5000));"
                + "};"
                + "const originalOpen = XMLHttpRequest.prototype.open;"
                + "XMLHttpRequest.prototype.open = function(method, url, ...rest) {"
                + "this.__qaUrl = url; return originalOpen.call(this, method, url, ...rest);"
                + "};"
                + "const originalSend = XMLHttpRequest.prototype.send;"
                + "XMLHttpRequest.prototype.send = function(...args) {"
                + "if (!window.__qaDelayDashboardRequests || !target(this.__qaUrl))"
                + "return originalSend.apply(this, args);"
                + "const request = this; setTimeout(() => originalSend.apply(request, args), 5000);"
                + "};"
                + "})();";
        cdp("Page.addScriptToEvaluateOnNewDocument", Map.of("source", delayScript));
        driver.navigate().refresh();
        wait.until(d -> d.findElement(By.tagName("body")).getText().contains("…"));
        wait.until(d -> {
            String revenue = d.findElement(By.xpath(
                    "//dt[normalize-space()='Total revenue']/following-sibling::dd[1]")).getText().trim();
            return !revenue.equals("…") && !revenue.equals("–");
        });
        ((JavascriptExecutor) driver).executeScript("window.__qaDelayDashboardRequests = false;");
        cdp("Network.setCacheDisabled", Map.of("cacheDisabled", false));
        cdp("Network.setBlockedURLs",
                Map.of("urls", List.of("*/api/admin/dashboard/summary*")));
        driver.navigate().refresh();
        waitForBody("Cannot reach the server. Please try again.");
        String body = bodyText();
        assertTrue(body.contains("–"));
        assertTrue(body.contains("Cannot reach the server. Please try again."));
        cdp("Network.setBlockedURLs", Map.of("urls", List.of()));
    }

    private void usersPageLayoutAndPaging() {
        driver.get(TestConfig.baseUrl() + "/admin/users");
        waitForBody("Registered Date");
        assertEquals("Users | QA Training App Admin", driver.getTitle());
        List<WebElement> rows = driver.findElements(By.cssSelector("tbody tr"));
        assertEquals(10, rows.size());
        assertTrue(bodyText().contains("Showing 1–10 of 13 users"));
        assertTrue(rows.stream().noneMatch(row -> row.getText().contains(TestConfig.adminUsername())));
        for (WebElement row : rows) {
            String status = row.findElement(By.xpath("./td[5]")).getText();
            String action = row.findElement(By.xpath("./td[6]")).getText();
            assertTrue(row.findElement(By.xpath("./td[4]")).getText().matches("\\d{1,2} [A-Z][a-z]{2} \\d{4}"));
            assertEquals("Active".equalsIgnoreCase(status) ? "Deactivate" : "Activate",
                    action.contains("Deactivate") ? "Deactivate" : "Activate");
        }
        assertTrue(bodyText().contains("Registered Date"));
        driver.findElement(By.xpath("//button[normalize-space(.)='Next']")).click();
        wait.until(d -> d.findElements(By.cssSelector("tbody tr")).size() == 3);
        assertTrue(bodyText().contains("Showing 11–13 of 13 users"));
        driver.findElement(By.xpath("//button[normalize-space(.)='Previous']")).click();
        wait.until(d -> d.findElements(By.cssSelector("tbody tr")).size() == 10);
        Select statusFilter = new Select(driver.findElement(By.cssSelector("select")));
        statusFilter.selectByVisibleText("Inactive");
        wait.until(d -> d.findElements(By.cssSelector("tbody tr")).size() == 5);
        assertTrue(driver.findElements(By.cssSelector("nav[aria-label='User pages'] button")).isEmpty());
    }

    private void searchNeedsSubmitAndMatchesEmail() {
        // two own users with an email domain only this run uses, so the case does not depend on sample users
        String emailPart = "@mail" + randomLetters(4);
        String first = createOwnClient(emailPart + ".test");
        String second = createOwnClient(emailPart + ".test");
        driver.get(TestConfig.baseUrl() + "/admin/users");
        waitForBody("Search");
        WebElement search = driver.findElement(By.cssSelector("input[type='search'], input[placeholder*='username']"));
        assertTrue(search.getAttribute("placeholder").contains("Username or email"));
        search.sendKeys(first.toUpperCase());
        driver.findElement(By.xpath("//button[normalize-space(.)='Search']")).click();
        waitForBody(first);
        assertTrue(bodyText().contains(first));
        search = driver.findElement(By.cssSelector("input[type='search'], input[placeholder*='username']"));
        search.clear();
        search.sendKeys(emailPart);
        driver.findElement(By.xpath("//button[normalize-space(.)='Search']")).click();
        wait.until(d -> d.getCurrentUrl().contains("mail")
                && d.findElements(By.cssSelector("tbody tr")).size() > 1);
        assertAllSearchPagesMatchEmail(emailPart, List.of(first, second));
        search = driver.findElement(By.cssSelector("input[type='search'], input[placeholder*='username']"));
        search.clear();
        search.sendKeys("zzz");
        driver.findElement(By.xpath("//button[normalize-space(.)='Search']")).click();
        waitForBody("No users found");
        assertTrue(bodyText().contains("No users found"));
        search = driver.findElement(By.cssSelector("input[type='search'], input[placeholder*='username']"));
        search.clear();
        search.sendKeys("user");
        assertTrue(bodyText().contains("No users found"),
                "Typing without submit must not update the result list");
        driver.findElement(By.xpath("//button[normalize-space(.)='Search']")).click();
        waitForSearchRowContaining("user");
    }

    private void statusFilterWorksWithSearch() {
        driver.get(TestConfig.baseUrl() + "/admin/users");
        waitForBody("Status");
        assertTrue(bodyText().contains("Showing 1–10 of 13 users"));
        Select status = new Select(driver.findElement(By.cssSelector("select")));
        assertEquals("All", status.getFirstSelectedOption().getText());
        status.selectByVisibleText("Active");
        wait.until(d -> visibleRowsHaveStatus("Active"));
        assertEquals(8, driver.findElements(By.cssSelector("tbody tr")).size());
        status = new Select(driver.findElement(By.cssSelector("select")));
        status.selectByVisibleText("Inactive");
        wait.until(d -> visibleRowsHaveStatus("Inactive"));
        assertEquals(5, driver.findElements(By.cssSelector("tbody tr")).size());
        status = new Select(driver.findElement(By.cssSelector("select")));
        status.selectByVisibleText("All");
        WebElement search = driver.findElement(By.cssSelector("input[type='search'], input[placeholder*='username']"));
        search.sendKeys("mail");
        driver.findElement(By.xpath("//button[normalize-space(.)='Search']")).click();
        new Select(driver.findElement(By.cssSelector("select"))).selectByVisibleText("Active");
        wait.until(d -> {
            String text = d.findElement(By.tagName("body")).getText();
            return text.contains("No users found") || visibleRowsMatchStatusAndText("Active", "mail");
        });
        List<WebElement> filteredRows = driver.findElements(By.cssSelector("tbody tr"));
        if (filteredRows.isEmpty()) {
            assertTrue(bodyText().contains("No users found"));
        } else {
            assertTrue(filteredRows.stream().allMatch(row ->
                    "Active".equalsIgnoreCase(row.findElement(By.xpath("./td[5]")).getText())
                            && row.getText().contains("mail")));
        }
    }

    private void sortableUserHeadersWork() {
        driver.get(TestConfig.baseUrl() + "/admin/users");
        waitForBody("Registered Date");
        assertTrue(bodyText().contains("Registered Date"));
        for (String heading : List.of("Username", "Registered Date")) {
            String sortBy = "Username".equals(heading) ? "username" : "registeredDate";
            for (String direction : List.of("asc", "desc")) {
                driver.findElement(By.xpath("//th//button[normalize-space(.)='" + heading + "']")).click();
                assertSortedUsers(sortBy, direction);
            }
        }
        for (String heading : List.of("Full Name", "Email", "Status", "Action")) {
            assertTrue(driver.findElements(By.xpath("//th//button[normalize-space(.)='" + heading + "']")).isEmpty(),
                    heading + " should not be sortable");
        }
    }

    private void logoutInAnotherTabShowsExpiredMessage() {
        String firstTab = driver.getWindowHandle();
        driver.get(TestConfig.baseUrl() + "/admin/dashboard");
        waitForBody("Dashboard");
        driver.switchTo().newWindow(org.openqa.selenium.WindowType.TAB);
        driver.get(TestConfig.baseUrl() + "/admin/users");
        waitForBody("Users");
        driver.findElement(By.xpath("//button[normalize-space(.)='Logout']")).click();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/login"));
        driver.switchTo().window(firstTab);
        driver.navigate().refresh();
        wait.until(d -> d.getCurrentUrl().endsWith("/admin/login"));
        assertTrue(bodyText().contains("Your session has expired. Please log in again."),
                "BUG-003: the expired-session message was not shown");
    }

    private void cancellingDeactivationKeepsUserActive() {
        String username = TestConfig.targetUsername();
        Map<String, Object> user = findUser(username);
        long id = ((Number) user.get("id")).longValue();
        assertEquals("ACTIVE", user.get("status"), "Test user must start Active");
        try {
            driver.get(TestConfig.baseUrl() + "/admin/users");
            searchForUser(driver, username);
            clickUserButton(driver, username, "Deactivate");
            String dialogText = "";
            List<WebElement> dialogs = waitForConfirmationDialog(driver);
            if (dialogs.isEmpty()) {
                org.openqa.selenium.Alert alert = driver.switchTo().alert();
                dialogText = alert.getText();
                alert.dismiss();
            } else {
                dialogText = dialogs.get(0).getText();
                dialogs.get(0).findElement(By.xpath(".//button[normalize-space(.)='Cancel']")).click();
            }
            assertTrue(dialogText.contains("Deactivate user"));
            assertTrue(dialogText.contains("Are you sure you want to deactivate " + username + "?"));
            wait.until(d -> d.findElements(By.cssSelector("[role='dialog']")).isEmpty());
            try {
                new WebDriverWait(driver, Duration.ofSeconds(5)).until(d ->
                        "INACTIVE".equals(findUser(username).get("status")));
                fail("BUG-002: clicking Cancel changed the user's status to Inactive");
            } catch (TimeoutException expected) {
                assertEquals("ACTIVE", findUser(username).get("status"),
                        "User must remain Active after cancelling deactivation");
                assertTrue(driver.findElement(By.xpath("//tr[.//*[normalize-space()='"
                        + username + "']]")).getText().contains("Active"));
                assertTrue(driver.findElement(By.xpath("//tr[.//*[normalize-space()='"
                        + username + "']]//button[contains(.,'Deactivate')]")).isDisplayed());
            }
        } finally {
            ApiSupport.request("PATCH", "/api/admin/users/" + id + "/activate",
                    ApiSupport.adminToken(), null, null);
        }
    }

    private void activatingUserUpdatesDashboard() {
        // own user, made inactive here, so the case does not depend on an inactive sample user
        String username = createOwnClient("@mail.test");
        long id = ((Number) findUser(username).get("id")).longValue();
        var deactivated = ApiSupport.request("PATCH", "/api/admin/users/" + id + "/deactivate",
                ApiSupport.adminToken(), null, null);
        assertEquals(200, deactivated.statusCode(), "Could not make the test user inactive: " + deactivated.asString());
        Map<String, Object> before = adminGet("/api/admin/dashboard/summary").jsonPath().getMap("data.users");
        try {
            driver.get(TestConfig.baseUrl() + "/admin/users");
            searchForUser(driver, username);
            By activateButton = By.xpath("//tr[.//*[normalize-space()='" + username
                    + "']]//button[contains(.,'Activate')]");
            for (int attempt = 0; attempt < 3; attempt++) {
                try {
                    WebElement button = wait.until(d -> {
                        try {
                            WebElement candidate = d.findElement(activateButton);
                            return candidate.isDisplayed() && candidate.isEnabled() ? candidate : null;
                        } catch (StaleElementReferenceException ignored) {
                            return null;
                        }
                    });
                    button.click();
                    break;
                } catch (StaleElementReferenceException stale) {
                    if ("ACTIVE".equals(findUser(username).get("status"))) {
                        break;
                    }
                    if (attempt == 2) {
                        throw stale;
                    }
                }
            }
            wait.until(d -> findUser(username).get("status").equals("ACTIVE"));
            assertTrue(bodyText().contains("User activated successfully."));
            driver.get(TestConfig.baseUrl() + "/admin/dashboard");
            waitForBody("Active");
            assertEquals(String.valueOf(((Number) before.get("active")).intValue() + 1), metric("Active"));
            assertEquals(String.valueOf(((Number) before.get("inactive")).intValue() - 1), metric("Inactive"));
        } finally {
            ApiSupport.request("PATCH", "/api/admin/users/" + id + "/deactivate",
                    ApiSupport.adminToken(), null, null);
        }
    }

    private void staleUserActionsShowErrors() {
        String username = TestConfig.targetUsername();
        Map<String, Object> user = findUser(username);
        long id = ((Number) user.get("id")).longValue();
        WebDriver secondBrowser = newDriver();
        try {
            driver.get(TestConfig.baseUrl() + "/admin/users");
            searchForUser(driver, username);
            loginAsAdmin(secondBrowser);
            secondBrowser.get(TestConfig.baseUrl() + "/admin/users");
            searchForUser(secondBrowser, username);

            clickUserButton(driver, username, "Deactivate");
            handleConfirmationIfPresent(driver, true);
            wait.until(d -> findUser(username).get("status").equals("INACTIVE"));

            clickUserButton(secondBrowser, username, "Deactivate");
            handleConfirmationIfPresent(secondBrowser, true);
            waitForBody(secondBrowser, "User is already inactive");

            driver.get(TestConfig.baseUrl() + "/admin/users");
            searchForUser(driver, username);
            clickUserButton(driver, username, "Activate");
            wait.until(d -> findUser(username).get("status").equals("ACTIVE"));
            clickUserButton(secondBrowser, username, "Activate");
            waitForBody(secondBrowser, "User is already active");
        } finally {
            ApiSupport.request("PATCH", "/api/admin/users/" + id + "/activate",
                    ApiSupport.adminToken(), null, null);
            secondBrowser.quit();
        }
    }

    private void clientDeactivationAndReactivation() {
        requireClientCredentials();
        String username = TestConfig.clientUsername();
        String password = TestConfig.clientPassword();
        Map<String, Object> user = findUser(username);
        long id = ((Number) user.get("id")).longValue();
        String adminToken = ApiSupport.adminToken();
        WebDriver clientBrowser = newDriver();
        try {
            String clientToken = ApiSupport.clientToken(username, password);
            List<Map<String, Object>> purchasesBefore = ApiSupport.request("GET", "/api/client/purchases",
                    clientToken, null, null).jsonPath().getList("data.content");
            assertFalse(purchasesBefore.isEmpty(), "Test Client needs a purchase before this scenario");
            clientBrowser.get(TestConfig.baseUrl() + "/client/login");
            clientBrowser.findElement(By.id("username")).sendKeys(username);
            clientBrowser.findElement(By.id("password")).sendKeys(password);
            clientBrowser.findElement(By.xpath("//button[normalize-space(.)='Login']")).click();
            new WebDriverWait(clientBrowser, Duration.ofSeconds(10))
                    .until(d -> d.getCurrentUrl().contains("/client/")
                            && !d.getCurrentUrl().contains("/client/login"));
            clientBrowser.get(TestConfig.baseUrl() + "/client/purchases");
            waitForBody(clientBrowser, "Purchases");

            ApiSupport.request("PATCH", "/api/admin/users/" + id + "/deactivate", adminToken, null, null);
            clientBrowser.navigate().refresh();
            new WebDriverWait(clientBrowser, Duration.ofSeconds(10))
                    .until(d -> d.getCurrentUrl().contains("/client/login"));
            assertTrue(clientBrowser.findElement(By.tagName("body")).getText()
                    .contains("Your account is inactive. Please contact support."));

            clientBrowser.findElement(By.id("username")).sendKeys(username);
            clientBrowser.findElement(By.id("password")).sendKeys(password);
            clientBrowser.findElement(By.xpath("//button[normalize-space(.)='Login']")).click();
            new WebDriverWait(clientBrowser, Duration.ofSeconds(10))
                    .until(d -> d.findElement(By.tagName("body")).getText()
                            .contains("Your account is inactive. Please contact support."));
            clientBrowser.findElement(By.id("username")).clear();
            clientBrowser.findElement(By.id("password")).clear();
            clientBrowser.findElement(By.id("username")).sendKeys(username);
            clientBrowser.findElement(By.id("password")).sendKeys("WrongPasswordForTest!");
            clientBrowser.findElement(By.xpath("//button[normalize-space(.)='Login']")).click();
            new WebDriverWait(clientBrowser, Duration.ofSeconds(10))
                    .until(d -> d.findElement(By.tagName("body")).getText()
                            .contains("Invalid username or password."));
            clientBrowser.get(TestConfig.baseUrl() + "/client/plants");
            assertTrue(clientBrowser.getCurrentUrl().endsWith("/client/plants"),
                    "Guest should still browse the public plant catalog");

            ApiSupport.request("PATCH", "/api/admin/users/" + id + "/activate", adminToken, null, null);
            clientBrowser.get(TestConfig.baseUrl() + "/client/login");
            clientBrowser.findElement(By.id("username")).clear();
            clientBrowser.findElement(By.id("password")).clear();
            clientBrowser.findElement(By.id("username")).sendKeys(username);
            clientBrowser.findElement(By.id("password")).sendKeys(password);
            clientBrowser.findElement(By.xpath("//button[normalize-space(.)='Login']")).click();
            new WebDriverWait(clientBrowser, Duration.ofSeconds(10))
                    .until(d -> d.getCurrentUrl().contains("/client/")
                            && !d.getCurrentUrl().contains("/client/login"));
            assertEquals(401, ApiSupport.request("GET", "/api/client/purchases",
                    clientToken, null, null).statusCode());
            String renewedToken = ApiSupport.clientToken(username, password);
            assertEquals(purchasesBefore.size(), ApiSupport.request("GET", "/api/client/purchases",
                    renewedToken, null, null).jsonPath().getList("data.content").size(),
                    "Purchase history must remain after reactivation");
            clientBrowser.get(TestConfig.baseUrl() + "/client/purchases");
            waitForBody(clientBrowser, "Purchases");
        } finally {
            ApiSupport.request("PATCH", "/api/admin/users/" + id + "/activate", adminToken, null, null);
            clientBrowser.quit();
        }
    }

    private void loginAsAdmin(WebDriver browser) {
        new AdminLoginPage(browser).loginAsAdmin();
    }

    private WebDriver newDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1440,1000");
        options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
        if (Boolean.parseBoolean(System.getProperty("qa.chrome.noSandbox", "false"))) {
            options.addArguments("--no-sandbox");
        }
        return new ChromeDriver(options);
    }

    private String bodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    private void waitForBody(String text) {
        waitForBody(driver, text);
    }

    private void waitForBody(WebDriver browser, String text) {
        try {
            new WebDriverWait(browser, Duration.ofSeconds(10))
                    .until(d -> d.findElement(By.tagName("body")).getText().contains(text));
        } catch (TimeoutException e) {
            // a missing text is a failed check of the page, not a crash of the test
            throw new AssertionError("The page did not show \"" + text + "\" within 10 seconds", e);
        }
    }

    private void searchForUser(WebDriver browser, String username) {
        browser.findElement(By.id("search")).clear();
        browser.findElement(By.id("search")).sendKeys(username);
        browser.findElement(By.xpath("//button[normalize-space(.)='Search']")).click();
        // wait for the search result itself: the unsearched list can already show the user and then redraw
        new WebDriverWait(browser, Duration.ofSeconds(10)).until(d -> {
            try {
                if (!d.getCurrentUrl().toLowerCase().contains(username.toLowerCase())) {
                    return false;
                }
                List<WebElement> rows = d.findElements(By.cssSelector("tbody tr"));
                return !rows.isEmpty()
                        && rows.stream().allMatch(row -> row.getText().toLowerCase().contains(username.toLowerCase()))
                        && !d.findElements(By.xpath("//tr[.//*[normalize-space()='" + username + "']]")).isEmpty();
            } catch (StaleElementReferenceException ignored) {
                return false;
            }
        });
    }

    /** Clicks a button in the user's row; the list can redraw under the click, so find the row again if it does. */
    private void clickUserButton(WebDriver browser, String username, String label) {
        By button = By.xpath("//tr[.//*[normalize-space()='" + username + "']]//button[contains(.,'" + label + "')]");
        for (int attempt = 1; ; attempt++) {
            try {
                new WebDriverWait(browser, Duration.ofSeconds(10))
                        .until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(button)).click();
                return;
            } catch (StaleElementReferenceException stale) {
                if (attempt == 3) {
                    throw stale;
                }
            }
        }
    }

    private void assertAllSearchPagesMatchEmail(String emailPart, List<String> expectedUsers) {
        List<String> matchingUsers = new ArrayList<>();
        while (true) {
            List<String> pageUsers = wait.until(d -> usernamesMatchingEmail(d, emailPart));
            assertFalse(pageUsers.isEmpty(), "Email search should return matching users");
            matchingUsers.addAll(pageUsers);
            List<WebElement> nextButtons = driver.findElements(
                    By.xpath("//nav[@aria-label='User pages']//button[normalize-space(.)='Next']"));
            if (nextButtons.isEmpty() || !nextButtons.get(0).isEnabled()) {
                break;
            }
            String firstUsername = pageUsers.get(0);
            wait.until(d -> {
                try {
                    List<WebElement> buttons = d.findElements(
                            By.xpath("//nav[@aria-label='User pages']//button[normalize-space(.)='Next']"));
                    if (buttons.isEmpty() || !buttons.get(0).isEnabled()) {
                        return false;
                    }
                    buttons.get(0).click();
                    return true;
                } catch (StaleElementReferenceException ignored) {
                    return false;
                }
            });
            wait.until(d -> {
                List<String> currentUsers = usernamesMatchingEmail(d, emailPart);
                return currentUsers != null && !currentUsers.isEmpty()
                        && !firstUsername.equals(currentUsers.get(0));
            });
        }
        assertTrue(matchingUsers.containsAll(expectedUsers),
                "Email search should find both matching test users across all pages");
    }

    private List<String> usernamesMatchingEmail(WebDriver browser, String emailPart) {
        try {
            List<WebElement> rows = browser.findElements(By.cssSelector("tbody tr"));
            if (rows.isEmpty()) {
                return null;
            }
            List<String> usernames = new ArrayList<>();
            for (WebElement row : rows) {
                String email = row.findElement(By.xpath("./td[3]")).getText();
                if (!email.toLowerCase().contains(emailPart.toLowerCase())) {
                    return null;
                }
                usernames.add(row.findElement(By.xpath("./td[1]")).getText());
            }
            return usernames;
        } catch (StaleElementReferenceException ignored) {
            return null;
        }
    }

    private void waitForSearchRowContaining(String text) {
        wait.until(d -> {
            try {
                return d.findElements(By.cssSelector("tbody tr")).stream()
                        .anyMatch(row -> row.getText().toLowerCase().contains(text.toLowerCase()));
            } catch (StaleElementReferenceException ignored) {
                return false;
            }
        });
    }

    private String metric(String label) {
        return driver.findElement(By.xpath("//dt[normalize-space()='" + label
                + "']/following-sibling::dd[1]")).getText().trim();
    }

    private boolean visibleRowsHaveStatus(String status) {
        return visibleRowsMatchStatusAndText(status, null);
    }

    private boolean visibleRowsMatchStatusAndText(String status, String expectedText) {
        try {
            List<WebElement> rows = driver.findElements(By.cssSelector("tbody tr"));
            return !rows.isEmpty() && rows.stream()
                    .allMatch(row -> status.equalsIgnoreCase(row.findElement(By.xpath("./td[5]")).getText())
                            && (expectedText == null || row.getText().contains(expectedText)));
        } catch (StaleElementReferenceException ignored) {
            return false;
        }
    }

    private void assertActiveAdminNav(String expectedPath) {
        List<WebElement> active = driver.findElements(By.cssSelector("nav a[aria-current='page']"));
        assertEquals(1, active.size(), "Exactly one Admin menu item should be active");
        assertTrue(active.get(0).getAttribute("href").endsWith(expectedPath));
        assertTrue(active.get(0).getAttribute("class").contains("active"));
    }

    private String findPlantRow(String name) {
        return driver.findElements(By.cssSelector("tbody tr")).stream()
                .filter(row -> row.getText().contains(name))
                .map(WebElement::getText)
                .findFirst().orElseThrow(() -> new AssertionError("Plant row not found: " + name));
    }

    private void updatePlantQuantity(Map<String, Object> plant, int quantity) {
        long id = ((Number) plant.get("id")).longValue();
        Map<String, Object> body = Map.of(
                "name", plant.get("name"),
                "categoryId", plant.get("categoryId"),
                "price", plant.get("price"),
                "quantity", quantity);
        var response = ApiSupport.request("PUT", "/api/admin/plants/" + id,
                ApiSupport.adminToken(), null, body);
        assertEquals(200, response.statusCode(), response.asString());
    }

    private io.restassured.response.Response adminGet(String path) {
        return adminGet(path, Map.of());
    }

    private io.restassured.response.Response adminGet(String path, Map<String, ?> query) {
        return ApiSupport.request("GET", path, ApiSupport.adminToken(), query, null);
    }

    private Map<String, Object> castMap(Object value) {
        if (!(value instanceof Map<?, ?> raw)) {
            throw new AssertionError("Expected an object in the API response");
        }
        Map<String, Object> result = new java.util.HashMap<>();
        raw.forEach((key, entry) -> {
            if (!(key instanceof String)) {
                throw new AssertionError("Expected string keys in the API response");
            }
            result.put((String) key, entry);
        });
        return result;
    }

    private void assertSortedUsers(String sortBy, String direction) {
        List<Map<String, Object>> expectedRows = adminGet("/api/admin/users",
                Map.of("page", 1, "size", 100, "sortBy", sortBy, "sortDir", direction))
                .jsonPath().getList("data.content");
        List<String> expected = expectedRows.stream().limit(10)
                .map(row -> String.valueOf(row.get("username"))).toList();
        List<String> values = driver.findElements(By.cssSelector("tbody tr")).stream()
                .map(row -> row.findElement(By.xpath("./td[1]")).getText()).toList();
        assertEquals(expected, values, sortBy + " " + direction + " sorting is wrong");
    }

    private Map<String, Object> findUser(String username) {
        String token = ApiSupport.adminToken();
        var response = ApiSupport.request("GET", "/api/admin/users",
                token, Map.of("search", username, "size", 100), null);
        List<Map<String, Object>> rows = response.jsonPath().getList("data.content");
        return rows.stream().filter(row -> username.equalsIgnoreCase(String.valueOf(row.get("username"))))
                .findFirst().orElseThrow(() -> new AssertionError("Test user not found: " + username));
    }

    /** Registers a Client account that only this test uses. */
    private String createOwnClient(String emailDomain) {
        String username = "m05_" + randomLetters(8);
        Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("fullName", "M05 Tester");
        body.put("email", username + emailDomain);
        body.put("username", username);
        body.put("password", "Abcd1234");
        body.put("confirmPassword", "Abcd1234");
        // send the header the Client App sends, so the register bug (BUG-M01-001) does not change the account
        var response = io.restassured.RestAssured.given()
                .header("X-Requested-With", "XMLHttpRequest")
                .contentType(io.restassured.http.ContentType.JSON).body(body)
                .post(TestConfig.baseUrl() + "/api/client/public/auth/register");
        assertEquals(201, response.statusCode(), "Could not register the test user: " + response.asString());
        return username;
    }

    private long createCategory(String token, String name, Long parentId) {
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        var response = ApiSupport.request("POST", "/api/admin/categories", token, null, body);
        assertEquals(201, response.statusCode(), "Could not create category " + name + ": " + response.asString());
        return ((Number) response.jsonPath().get("data.id")).longValue();
    }

    private long createPlant(String token, String name, long categoryId) {
        var response = ApiSupport.request("POST", "/api/admin/plants", token, null,
                Map.of("name", name, "categoryId", categoryId, "price", 10.00, "quantity", 10));
        assertEquals(201, response.statusCode(), "Could not create plant " + name + ": " + response.asString());
        return ((Number) response.jsonPath().get("data.id")).longValue();
    }

    private void deleteQuietly(String token, String path, long id) {
        if (id > 0) {
            ApiSupport.request("DELETE", path + id, token, null, null);
        }
    }

    private String randomLetters(int length) {
        StringBuilder letters = new StringBuilder();
        for (int i = 0; i < length; i++) {
            letters.append((char) ('a' + java.util.concurrent.ThreadLocalRandom.current().nextInt(26)));
        }
        return letters.toString();
    }

    private void requireClientCredentials() {
        assumeTrue(!TestConfig.clientUsername().isBlank() && !TestConfig.clientPassword().isBlank(),
                "Set QA_CLIENT_USERNAME and QA_CLIENT_PASSWORD for Client UI test cases");
    }

    private void handleConfirmationIfPresent(WebDriver browser, boolean confirm) {
        List<WebElement> dialogs = waitForConfirmationDialog(browser);
        if (dialogs.isEmpty()) {
            if (confirm) {
                browser.switchTo().alert().accept();
            } else {
                browser.switchTo().alert().dismiss();
            }
        } else {
            dialogs.get(0).findElement(By.xpath(".//button[normalize-space(.)='"
                    + (confirm ? "Deactivate" : "Cancel") + "']")).click();
        }
    }

    private List<WebElement> waitForConfirmationDialog(WebDriver browser) {
        new WebDriverWait(browser, Duration.ofSeconds(10)).until(d ->
                isAlertPresent(d) || !d.findElements(By.cssSelector("[role='dialog']")).isEmpty());
        return isAlertPresent(browser) ? List.of()
                : browser.findElements(By.cssSelector("[role='dialog']"));
    }

    private boolean isAlertPresent(WebDriver browser) {
        try {
            browser.switchTo().alert();
            return true;
        } catch (NoAlertPresentException ignored) {
            return false;
        }
    }

    private void cdp(String command, Map<String, Object> parameters) {
        ((ChromeDriver) driver).executeCdpCommand(command, parameters);
    }

}
