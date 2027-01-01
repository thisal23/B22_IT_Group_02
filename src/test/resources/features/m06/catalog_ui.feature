@m06 @ui
Feature: Plant Catalog page (Guest)
  Member 06 UI test cases on the Client App catalog (SRS v2.2 section 7.3).
  The store is shared with other members, so a scenario that needs "exactly 14 plants"
  first searches for its own test code. That leaves only the plants the scenario created.
  In a search text, {code} is this scenario's code and {CODE} is the same code in capitals.

  @M06-UI-01
  Scenario: Verify Guest sees 12 plants per page with name, category, price, stock badge and Buy button when opening the Plant Catalog
    Given 14 plants exist for this test and one of them is priced 12.5
    When a Guest opens the Plant Catalog with only this test's plants
    Then page 1 shows 12 plant cards in A to Z name order with the summary "Showing 1–12 of 14 plants"
    And every card shows a name, a "Main > Sub" category, a price, a stock badge and a Buy button
    And the card of "Echeveria" shows the price "12.50"
    When the Guest goes to page 2
    Then page 2 shows the plants "Mint, Neem" with the summary "Showing 13–14 of 14 plants"

  @M06-UI-02
  Scenario: Verify Guest sees matching plants, or "No plants found", when searching the catalog by partial name in any letter case
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
      | Areca Palm  | Indoor > Palms | 20.00 | 10       |
    When a Guest opens the Plant Catalog
    And the Guest searches for "FERN {CODE}" with the Search button
    Then the catalog shows only "Boston Fern"
    When the Guest searches for "palm {code}" with the Enter key
    Then the catalog shows only "Areca Palm"
    When the Guest searches for "zzz" with the Search button
    Then the catalog shows "No plants found" and no plant cards
    When the Guest clicks Reset
    Then the search box is empty

  @M06-UI-03
  Scenario: Verify Guest sees plants of all sub-categories when filtering the catalog by a main category
    Given these plants exist:
      | name        | category         | price | quantity |
      | Boston Fern | Indoor > Ferns   | 12.50 | 10       |
      | Areca Palm  | Indoor > Palms   | 20.00 | 10       |
      | Cactus      | Outdoor > Desert | 8.00  | 10       |
    When a Guest opens the Plant Catalog
    Then the category filter starts with "All categories"
    And the category filter groups "Ferns, Palms" under "All Indoor" and "Desert" under "All Outdoor"
    When the Guest picks the category "Ferns" under "Indoor"
    Then the catalog shows only "Boston Fern"
    When the Guest picks the category "All Indoor" under "Indoor"
    Then the catalog shows only "Areca Palm, Boston Fern"

  @M06-UI-04
  Scenario Outline: Verify Guest sees plants in the chosen order, with Name ascending as default, when sorting the catalog by Name or Price
    Given these plants exist:
      | name   | category       | price | quantity |
      | Agave  | Indoor > Ferns | 15.00 | 10       |
      | Bamboo | Indoor > Ferns | 30.00 | 10       |
      | Cedar  | Indoor > Ferns | 45.00 | 10       |
      | Daisy  | Indoor > Ferns | 5.00  | 10       |
      | Elm    | Indoor > Ferns | 25.00 | 10       |
    When a Guest opens the Plant Catalog with only this test's plants
    Then the sort is "Name (A to Z)" and the plants are in the order "Agave, Bamboo, Cedar, Daisy, Elm"
    When the Guest sorts by "<sort>"
    Then the plants are in the order "<order>"

    Examples:
      | sort                | order                            |
      | Name (Z to A)       | Elm, Daisy, Cedar, Bamboo, Agave |
      | Price (low to high) | Daisy, Agave, Elm, Bamboo, Cedar |
      | Price (high to low) | Cedar, Bamboo, Elm, Agave, Daisy |

  @M06-UI-05 @known @BUG-M06-002
  Scenario: Verify Guest sees the stock badge and Buy button state set by the stock rules when viewing plants with stock 0, 1, 4 and 5
    Given these plants exist:
      | name    | category       | price | quantity |
      | Stock 0 | Indoor > Ferns | 10.00 | 0        |
      | Stock 1 | Indoor > Ferns | 10.00 | 1        |
      | Stock 4 | Indoor > Ferns | 10.00 | 4        |
      | Stock 5 | Indoor > Ferns | 10.00 | 5        |
    When a Guest opens the Plant Catalog with only this test's plants
    Then the cards show these stock badges:
      | name    | badge        | colour | buy      |
      | Stock 0 | Out of Stock | red    | disabled |
      | Stock 1 | Only 1 left  | orange | enabled  |
      | Stock 4 | Only 4 left  | orange | enabled  |
      | Stock 5 | In Stock     | green  | enabled  |

  @M06-UI-17
  Scenario: Verify the Reset button clears the search, category and sort on the Plant Catalog
    Given 14 plants exist for this test and one of them is priced 12.5
    When a Guest opens the Plant Catalog
    And the Guest searches for "FERN" with the Search button
    And the Guest picks the category "Ferns" under "Indoor"
    And the Guest sorts by "Price (high to low)"
    And the Guest clicks Reset
    Then the search box is empty, the category is "All categories" and the sort is "Name (A to Z)"
    And page 1 of all plants in the store is shown

  @M06-UI-18
  Scenario: Verify the Plant Catalog keeps the sort and page in the address after refresh and Back, and falls back to defaults for invalid values
    Given 14 plants exist for this test and one of them is priced 12.5
    When a Guest opens the Plant Catalog with only this test's plants
    And the Guest sorts by "Name (Z to A)" and goes to page 2
    Then the catalog shows "Name (Z to A)" page 2 after a refresh
    And the catalog shows "Name (Z to A)" page 2 after opening a plant and pressing Back
    When the Guest changes the page in the address to "999"
    Then the catalog shows page 2 of 2
    When the Guest changes the page in the address to "abc"
    Then the catalog shows page 1 of 2
