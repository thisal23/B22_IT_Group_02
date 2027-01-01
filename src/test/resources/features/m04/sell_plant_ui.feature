@m04 @ui
Feature: Selling a plant on the Sell Plant page

  Background:
    Given the plant "Boston Fern" costs 12.50 and has 10 in stock
    And the admin is logged in

  @M04-UI-01 @UI_SALES_ADMIN_01
  Scenario: Verify Admin can sell a plant successfully on the Sell Plant page when a valid plant and quantity are entered
    When the admin sells 3 "Boston Fern" on the Sell Plant page
    Then the Sales page shows the message "Sale completed successfully"
    And the first sale in the list shows:
      | column      | value       |
      | Plant       | Boston Fern |
      | Quantity    | 3           |
      | Total price | 37.50       |
      | Customer    | Admin       |
    And the first sale has an Admin badge and the current Sri Lanka time
    And the Plants page shows 7 "Boston Fern"

  @M04-UI-02 @UI_SALES_ADMIN_02
  Scenario: Verify Admin can sell a plant when the quantity is 1 and when the quantity equals the remaining stock (one item)
    Given the plant "Areca Palm" costs 20.00 and has 5 in stock
    When the admin sells 1 "Areca Palm" on the Sell Plant page
    Then the Sales page shows the message "Sale completed successfully"
    And the first sale in the list shows:
      | column      | value      |
      | Plant       | Areca Palm |
      | Total price | 20.00      |
    And the Sell Plant page offers "Areca Palm (Stock: 4)"

  @M04-UI-02 @UI_SALES_ADMIN_02
  Scenario: Verify Admin can sell a plant when the quantity is 1 and when the quantity equals the remaining stock (all remaining stock)
    Given the plant "Areca Palm" costs 20.00 and has 4 in stock
    When the admin sells 4 "Areca Palm" on the Sell Plant page
    Then the Sales page shows the message "Sale completed successfully"
    And the first sale in the list shows:
      | column      | value      |
      | Plant       | Areca Palm |
      | Total price | 80.00      |
    And the Sell Plant page does not offer "Areca Palm"
    And the Plants page shows 0 "Areca Palm" with a Low badge

  @M04-UI-03 @UI_SALES_ADMIN_03
  Scenario Outline: Verify Admin sees the correct quantity error when the quantity entered is 0, negative, a decimal or above the available stock (quantity <quantity>)
    Given "Boston Fern" has 5 in stock
    When the admin sells <quantity> "Boston Fern" on the Sell Plant page
    Then the Quantity error is "<message>"
    And the admin stays on the Sell Plant page
    And "Boston Fern" has 0 sales
    And the Plants page shows 5 "Boston Fern"

    Examples:
      | quantity | message                         |
      | 0        | Quantity must be greater than 0 |
      | -2       | Quantity must be greater than 0 |
      | 2.5      | Quantity must be a whole number |
      | 6        | Only 5 items available in stock |

  @M04-UI-04 @UI_SALES_ADMIN_04
  Scenario: Verify Admin sees "Plant is required" when submitting without a plant and no sale is saved when Cancel is clicked (default option)
    When the admin opens the Sell Plant page
    Then the selected plant is "Select a plant"

  @M04-UI-04 @UI_SALES_ADMIN_04
  Scenario: Verify Admin sees "Plant is required" when submitting without a plant and no sale is saved when Cancel is clicked (no plant selected)
    Given the number of sales is known
    When the admin submits a sale without a plant
    Then the Plant error is "Plant is required"
    And no sale is added

  @M04-UI-04 @UI_SALES_ADMIN_04
  Scenario: Verify Admin sees "Plant is required" when submitting without a plant and no sale is saved when Cancel is clicked (cancelled sale)
    Given the number of sales is known
    When the admin cancels a sale of 2 "Boston Fern"
    Then the Sales page opens
    And no sale is added
    And the Plants page shows 10 "Boston Fern"

  @M04-UI-05 @UI_SALES_ADMIN_05
  Scenario: Verify Admin sees "This plant is out of stock" when submitting a sale after the plant sold out in another session and the Plant dropdown reloads (error message)
    Given the plant "Last One" costs 12.50 and has 1 in stock
    And the admin has filled in a sale of 1 "Last One"
    But "Last One" sells out in another session
    When the admin submits the sale
    Then the Sell Plant page shows the error "This plant is out of stock"
    And "Last One" is removed from the Plant dropdown

  @M04-UI-05 @UI_SALES_ADMIN_05
  Scenario: Verify Admin sees "This plant is out of stock" when submitting a sale after the plant sold out in another session and the Plant dropdown reloads (stock and number of sales)
    Given the plant "Last One" costs 12.50 and has 1 in stock
    And the admin has filled in a sale of 1 "Last One"
    But "Last One" sells out in another session
    When the admin submits the sale
    Then "Last One" has 1 sale
    And the Plants page shows 0 "Last One"

  @M04-UI-06 @UI_SALES_ADMIN_06
  Scenario: Verify Admin sees only in-stock plants, sorted by name as "{Plant name} (Stock: {X})", when opening the Plant dropdown
    Given the store also has these plants:
      | plant       | price | stock |
      | Zinnia      | 5.00  | 3     |
      | Aloe Vera   | 5.00  | 1     |
      | Empty Plant | 5.00  | 0     |
    When the admin opens the Sell Plant page
    Then the Plant dropdown shows:
      | option                  |
      | Select a plant          |
      | Aloe Vera (Stock: 1)    |
      | Boston Fern (Stock: 10) |
      | Zinnia (Stock: 3)       |
