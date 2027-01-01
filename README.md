# IS4600 Group 02: QA Training App test automation

Automated tests for the QA Training App (SRS v2.2): Admin App, Client App and the shared REST API.
All six members use the same stack: Java 21, Maven, JUnit 5, Cucumber 7 (BDD), Selenium 4 (UI) and RestAssured 5 (API).
The group's rules for branches, commits, tags, test data and pull requests are in the agreed group standard.

## Before you run

1. Start the app as in the Deployment Guide (jar + MySQL). It should answer at `http://localhost:8080/api/health`.
2. Check `src/test/resources/config.properties`. Any value can be changed for one run with `-D`, for example
   `mvn test -Dbase.url=http://localhost:9090`.
3. UI tests need Google Chrome. Selenium Manager downloads the matching driver by itself.
   They run headless at 1280x800. Add `-Dheadless=false` to watch the browser.

## Project layout

```
src/test/java/group02/common/     shared code (Config)
src/test/java/group02/m06/        Member 06 code: api/, pages/, steps/, hooks/, support/, RunM06Test
src/test/resources/features/m06/  Member 06 feature files
src/test/resources/config.properties
```

Each member has their own package and feature folder, so nobody overwrites anyone.

## Member 06 (224137E): Plant Catalog, Plant Details and Buy Plant

Covers SRS v2.2 sections 7.3, 7.4 and 7.5, plus the API rules in section 4 for these endpoints.
There are 35 test cases from our sheet (M06-API-01 to 15, M06-UI-01 to 20) and 1 extra data-driven
test for bug BUG-M06-003 (M06-EXTRA-01).

| Command | What it runs |
|---|---|
| `mvn test -Dtest=RunM06Test` | all M06 tests |
| `mvn test -Dtest=RunM06Test -Dcucumber.filter.tags="@m06 and @api"` | M06 API tests only |
| `mvn test -Dtest=RunM06Test -Dcucumber.filter.tags="@M06-UI-11"` | one test case |
| `mvn test -Dtest=RunM06Test -Dcucumber.filter.tags="@m06 and not @known"` | everything except the known bugs (should be all green) |

Report: `target/m06/cucumber-report.html`. A failed UI scenario has a screenshot attached.

How it is built:
- **Layers (Week 11).** Feature files say what is tested. Step classes say how. Page objects (`pages/`) and API
  clients (`api/`) talk to the app. Locators are private, page methods are user actions, and waits live inside
  the pages. There are no assertions in pages or clients.
- **Own test data (Week 10).** There is no reset endpoint, so each scenario creates its own categories and plants
  through the Admin API. Their names end in a random code of letter, digit, letter, like `Boston Fern k7q`. The digit stops the code matching part of a normal word. A scenario that needs
  "exactly 14 plants" searches for its own code first. Nothing created by other members is ever deleted.
- **Shared state.** Each scenario gets one `M06Context` from PicoContainer. There are no static fields.
- **Data-driven tests.** Scenario Outlines cover search, filter, sort, paging, quantity rules and the BUG-M06-003 totals.
- **Known failures (Weeks 9-10).** A test that fails because of a bug we reported keeps failing on purpose.
  It is tagged `@known @BUG-M06-00X` and is never disabled or inverted. When the bug is fixed, the test goes green.

| Bug | Severity | Tests that fail because of it |
|---|---|---|
| BUG-M06-001 Client purchase does not reduce stock | Critical | M06-API-11, 12, 15, M06-UI-09, 10, 19 |
| BUG-M06-002 Stock 0 plant shows "In Stock" and Buy enabled in the catalog | Major | M06-UI-05 |
| BUG-M06-003 Buy page total uses quantity minus 1 when quantity is 10 or more | Major | M06-EXTRA-01 (10, 12, 25) |
| BUG-M06-004 Quantity 0 shows "Quantity must be at least 1" on the Buy page | Minor | M06-UI-11 (quantity 0) |

Where the automated test differs from the written test case:
- "Exactly 14 plants exist" (API-01, UI-01, UI-17, UI-18): the store is shared, so the test searches for its own code.
  UI-17 checks Reset against the real total of all plants.
- Second browser for the Admin (UI-13, UI-20): the Admin sale is made through the Admin API in the middle of the scenario.
- Two Clients at the same moment (API-15): two threads send the purchase together, held by a `CountDownLatch`.
