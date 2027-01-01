@m06 @ui
Feature: Plant Details page and the Buy button for Guests
  Member 06 UI test cases on Plant Details (SRS v2.2 sections 7.3 and 7.4).
  In a search text, {code} is this scenario's code, so only this scenario's plants match.

  @M06-UI-06
  Scenario: Verify Guest sees the name, category path, price, stock badge and Back to Catalog link when opening the Plant Details page
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 3        |
    When a Guest opens the Plant Catalog
    And the Guest searches for "Fern {code}" with the Search button
    And the Guest opens the details of "Boston Fern"
    Then the Plant Details page shows "Boston Fern", "Indoor > Ferns", "12.50" and an orange "Only 3 left" badge with a Buy button
    And the browser tab title is "Boston Fern | QA Training App"
    When the Guest clicks Back to Catalog
    Then the catalog opens with the search "Fern {code}" still applied

  @M06-UI-07
  Scenario Outline: Verify Guest sees "Plant not found" when opening Plant Details for an ID that does not exist
    When a Guest opens the Plant Details page for the ID "<id>"
    Then the page shows "Plant not found" and "The plant may have been removed or the link is incorrect."

    Examples:
      | id    |
      | 99999 |
      | abc   |

  @M06-UI-16
  Scenario: Verify Guest is sent to the Client login page and returned to the Buy Plant page of the same plant after login when clicking Buy
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
    When a Guest opens the Plant Catalog with only this test's plants
    And the Guest clicks Buy on "Boston Fern"
    Then the Client login page opens
    When the Guest logs in as the Client "user"
    Then the Buy Plant page of "Boston Fern" opens
    When the Client logs out and clicks Buy on the Plant Details page of "Boston Fern"
    Then the Client login page opens
    When the Guest logs in as the Client "user"
    Then the Buy Plant page of "Boston Fern" opens
