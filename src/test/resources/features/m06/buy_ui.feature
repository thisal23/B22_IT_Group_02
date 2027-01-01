@m06 @ui
Feature: Buy Plant page (Client)
  Member 06 UI test cases on the Buy Plant page (SRS v2.2 section 7.5).
  Logging in is setup only. Where a test case uses a second browser for the Admin,
  the Admin sale is made through the Admin API in the middle of the scenario.

  Background:
    Given the Client "user" is logged in on the Client App

  @M06-UI-08
  Scenario: Verify Client sees the exact stock, default quantity 1 and an updated total when changing the quantity on the Buy Plant page
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
    When the Client opens the Buy Plant page of "Boston Fern"
    Then the Buy Plant page shows "Boston Fern", unit price "12.50" and available stock "10"
    And the quantity is "1" and the total price is "12.50"
    When the Client changes the quantity to "3"
    Then the total price is "37.50"

  @M06-EXTRA-01
  Scenario Outline: Verify Client sees the total price as unit price times quantity when the quantity is 10 or more
    Extra data-driven test added after Task 3 (bug BUG-M06-003). Quantity 9 is the control row.
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 25       |
    When the Client opens the Buy Plant page of "Boston Fern"
    And the Client changes the quantity to "<quantity>"
    Then the total price is "<total>"

    Examples: Below 10
      | quantity | total  |
      | 9        | 112.50 |

    @known @BUG-M06-003
    Examples: 10 and more
      | quantity | total  |
      | 10       | 125.00 |
      | 12       | 150.00 |
      | 25       | 312.50 |

  @M06-UI-09 @known @BUG-M06-001
  Scenario: Verify Client is redirected to My Purchases with a success message and stock is reduced when confirming a purchase
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
    When the Client buys 2 of "Boston Fern" on the Buy Plant page
    Then My Purchases opens with the message "Purchase completed successfully."
    And the Buy Plant page of "Boston Fern" shows available stock "8"

  @M06-UI-10 @known @BUG-M06-001
  Scenario: Verify Client purchase is accepted when buying a quantity of 1 or exactly the available stock on the Buy Plant page
    Given these plants exist:
      | name    | category       | price | quantity |
      | Plant A | Indoor > Ferns | 10.00 | 5        |
      | Plant B | Indoor > Ferns | 10.00 | 5        |
    When the Client buys 1 of "Plant A" on the Buy Plant page
    Then My Purchases opens with the message "Purchase completed successfully."
    When the Client buys 5 of "Plant B" on the Buy Plant page
    Then My Purchases opens with the message "Purchase completed successfully."
    When the Client opens the Plant Catalog with only this test's plants
    Then the cards show these stock badges:
      | name    | badge        | colour | buy      |
      | Plant A | Only 4 left  | orange | enabled  |
      | Plant B | Out of Stock | red    | disabled |

  @M06-UI-11
  Scenario Outline: Verify Client sees a quantity error message when confirming a purchase with an empty, 0, decimal or above-stock quantity
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 5        |
    When the Client opens the Buy Plant page of "Boston Fern"
    And the Client confirms the purchase with the quantity "<quantity>"
    Then the quantity error "<error>" is shown below the Quantity field
    And the total price is "<total>"
    And the Client stays on the Buy Plant page and the stock of "Boston Fern" is still 5

    Examples:
      | quantity | error                           | total |
      |          | Quantity is required            | –     |
      | 2.5      | Quantity must be a whole number | –     |
      | 6        | Only 5 items available in stock | 75.00 |

    @known @BUG-M06-004
    Examples: Zero quantity
      | quantity | error                           | total |
      | 0        | Quantity must be greater than 0 | –     |

  @M06-UI-12
  Scenario: Verify Client sees "This plant is out of stock" and a disabled Confirm Purchase button when opening the Buy page of a plant with stock 0
    Given these plants exist:
      | name        | category       | price | quantity |
      | Empty Plant | Indoor > Ferns | 10.00 | 0        |
    When the Client opens the Buy Plant page of "Empty Plant"
    Then the yellow banner "This plant is out of stock" is shown and Confirm Purchase is disabled

  @M06-UI-13
  Scenario: Verify Client sees a stock error on the same page when confirming a purchase after the stock dropped below the quantity
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 5        |
    When the Client opens the Buy Plant page of "Boston Fern"
    And the Client changes the quantity to "4"
    And the Admin sells 3 of "Boston Fern" in the meantime
    And the Client clicks Confirm Purchase
    Then the quantity error "Only 2 items available in stock" is shown below the Quantity field
    And the Buy Plant page now shows available stock "2"
    And only the Admin sale of "Boston Fern" is saved

  @M06-UI-14
  Scenario: Verify Admin sees the Client username as customer when viewing a Client purchase in the Sales list
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
    And the Client "user" has bought 2 of "Boston Fern"
    When the Admin logs in to the Admin App and searches the Sales list for "Boston Fern"
    Then the sale row shows "Boston Fern", quantity "2", total "25.00" and the Client customer "user"

  @M06-UI-15
  Scenario: Verify Client returns to Plant Details, or sees "Plant not found", when clicking Cancel or opening the Buy page for an unknown ID
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
    When the Client opens the Buy Plant page of "Boston Fern"
    And the Client clicks Cancel
    Then the Plant Details page of "Boston Fern" opens and nothing is bought
    When the Client opens the Buy Plant page for the ID "99999"
    Then the Buy page shows "Plant not found" with a Back to Catalog button
    When the Client opens the Buy Plant page for the ID "abc"
    Then the Buy page shows "Plant not found" with a Back to Catalog button

  @M06-UI-19 @known @BUG-M06-001
  Scenario: Verify a double click on Confirm Purchase creates only one purchase
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
    When the Client opens the Buy Plant page of "Boston Fern"
    And the Client double-clicks Confirm Purchase with the quantity "1"
    Then My Purchases opens with the message "Purchase completed successfully."
    And only 1 purchase of "Boston Fern" is saved
    And the Buy Plant page of "Boston Fern" shows available stock "9"

  @M06-UI-20
  Scenario: Verify the Buy Plant page shows the out-of-stock banner and disables Confirm Purchase when the plant sells out after the page was opened
    Given these plants exist:
      | name     | category       | price | quantity |
      | Last One | Indoor > Ferns | 10.00 | 1        |
    When the Client opens the Buy Plant page of "Last One"
    And the Admin sells 1 of "Last One" in the meantime
    And the Client clicks Confirm Purchase
    Then the Buy Plant page now shows available stock "0"
    And the yellow banner "This plant is out of stock" is shown and Confirm Purchase is disabled
    And only the Admin sale of "Last One" is saved
