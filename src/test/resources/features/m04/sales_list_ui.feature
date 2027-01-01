@m04 @ui
Feature: Viewing and deleting sales on the Sales page

  Background:
    Given the store has these plants:
      | plant       | price | stock |
      | Boston Fern | 12.50 | 10    |
      | Areca Palm  | 20.00 | 10    |
      | Calathea    | 8.00  | 10    |
    And the admin is logged in

  @M04-UI-07 @UI_SALES_ADMIN_07
  Scenario: Verify Admin sees the required columns, newest sale first, 10 rows per page and the paging summary when opening the Sales list (columns and actions)
    Given these sales exist:
      | customer | plant       | quantity |
      | Admin    | Boston Fern | 1        |
      | Admin    | Areca Palm  | 1        |
      | user     | Areca Palm  | 1        |
    When the admin views the sales of these plants
    Then the columns are "Plant, Quantity, Total price, Sold date, Customer, Actions"
    And the page shows 3 sales, newest first
    And every sale has a Delete button
    And the Sell Plant button is shown

  @M04-UI-07 @UI_SALES_ADMIN_07
  Scenario: Verify Admin sees the required columns, newest sale first, 10 rows per page and the paging summary when opening the Sales list (page 1)
    Given "Boston Fern" has 11 sales by the admin and a newer one by the client
    When the admin views the sales of these plants
    Then the page shows 10 sales, newest first
    And the first sale in the list shows:
      | column   | value |
      | Customer | user  |
    And the summary is "Showing 1–10 of 12 sales"
    And the paging buttons are "Previous, 1, 2, Next"

  @M04-UI-07 @UI_SALES_ADMIN_07
  Scenario: Verify Admin sees the required columns, newest sale first, 10 rows per page and the paging summary when opening the Sales list (page 2)
    Given "Boston Fern" has 11 sales by the admin and a newer one by the client
    When the admin views page 2 of the sales of these plants
    Then the page shows 2 sales, newest first
    And the summary is "Showing 11–12 of 12 sales"

  @M04-UI-08 @UI_SALES_ADMIN_08
  Scenario: Verify Admin sees only matching sales when searching by a partial plant name or customer in any letter case (search box hint)
    When the admin opens the Sales page
    Then the search box hint is "Plant name or username"

  @M04-UI-08 @UI_SALES_ADMIN_08
  Scenario Outline: Verify Admin sees only matching sales when searching by a partial plant name or customer in any letter case (search "<text>")
    Given these sales exist:
      | customer | plant       | quantity |
      | Admin    | Boston Fern | 1        |
      | Admin    | Areca Palm  | 1        |
      | user     | Areca Palm  | 1        |
    When the admin searches for "<text>" with the <control>
    Then the Sales page lists "<sales>"
    And every sale on the page contains "<text>"

    Examples:
      | text   | control       | sales                                     |
      | BOSTON | Search button | Boston Fern by Admin                      |
      | palm   | Enter key     | Areca Palm by user, Areca Palm by Admin   |
      | admin  | Search button | Areca Palm by Admin, Boston Fern by Admin |
      | USE    | Enter key     | Areca Palm by user                        |

  @M04-UI-09 @UI_SALES_ADMIN_09
  Scenario Outline: Verify Admin sees today's sales when the From date and the To date are both set to today (<day>)
    Given these sales exist:
      | customer | plant       | quantity |
      | Admin    | Boston Fern | 1        |
      | Admin    | Areca Palm  | 1        |
    When the admin filters the sales from "<day>" to "<day>"
    Then the Sales page lists "<sales>"

    Examples:
      | day       | sales                                     |
      | today     | Areca Palm by Admin, Boston Fern by Admin |
      | yesterday |                                           |

  @M04-UI-10 @UI_SALES_ADMIN_10
  Scenario: Verify Admin can delete a sale and the stock is restored when the delete confirmation is accepted (confirmation question)
    Given the client has bought 2 "Boston Fern"
    When the admin starts to delete the sale of "Boston Fern"
    Then the question is 'Are you sure you want to delete the sale of 2 × "Boston Fern" to user? The quantity will be returned to stock.'

  @M04-UI-10 @UI_SALES_ADMIN_10
  Scenario: Verify Admin can delete a sale and the stock is restored when the delete confirmation is accepted (cancel)
    Given the client has bought 2 "Boston Fern"
    When the admin cancels deleting the sale of "Boston Fern"
    Then the Sales page lists "Boston Fern by user"

  @M04-UI-10 @UI_SALES_ADMIN_10 @known @BUG-M04-001
  Scenario: Verify Admin can delete a sale and the stock is restored when the delete confirmation is accepted (delete)
    Given the client has bought 2 "Boston Fern"
    When the admin confirms deleting the sale of "Boston Fern"
    Then the Sales page shows the message "Sale deleted successfully"
    And the Sales page lists ""
    And the client's My Purchases page does not show "Boston Fern"
    And the Plants page shows 10 "Boston Fern"

  @M04-UI-11 @UI_SALES_ADMIN_11
  Scenario: Verify Admin sees only sales of the selected customer type when filtering the Sales list by Admin or Client and the filter applies immediately (default filter)
    Given these sales exist:
      | customer  | plant       | quantity |
      | Admin     | Boston Fern | 1        |
      | user      | Boston Fern | 1        |
      | Admin_m04 | Boston Fern | 1        |
    When the admin views the sales of these plants
    Then the customer type is "All"
    And the summary is "Showing 1–3 of 3 sales"

  @M04-UI-11 @UI_SALES_ADMIN_11
  Scenario Outline: Verify Admin sees only sales of the selected customer type when filtering the Sales list by Admin or Client and the filter applies immediately (<type>)
    Given these sales exist:
      | customer  | plant       | quantity |
      | Admin     | Boston Fern | 1        |
      | user      | Boston Fern | 1        |
      | Admin_m04 | Boston Fern | 1        |
    And the sales are filtered by the customer type "<current type>"
    When the admin changes the customer type to "<type>"
    Then the Sales page lists "<sales>"

    Examples:
      | current type | type   | sales                                                               |
      | All          | Admin  | Boston Fern by Admin                                                |
      | Admin        | Client | Boston Fern by Admin_m04, Boston Fern by user                       |
      | Client       | All    | Boston Fern by Admin_m04, Boston Fern by user, Boston Fern by Admin |

  @M04-UI-12 @UI_SALES_ADMIN_12
  Scenario: Verify Admin sees the date range error when the From date is after the To date
    Given the admin has sold 1 "Boston Fern"
    When the admin tries to filter the sales from "2026-11-25" to "2026-11-20"
    Then the Sold to error is '"Sold to" must be on or after "Sold from"'
    And the Sales page lists "Boston Fern by Admin"

  @M04-UI-13 @UI_SALES_ADMIN_13
  Scenario Outline: Verify Admin sees sales in the correct order when sorting by Plant name, Quantity, Total price or Sold date and that Reset restores the default order (<column> <direction>)
    Given these sales exist:
      | customer | plant       | quantity |
      | Admin    | Areca Palm  | 1        |
      | Admin    | Boston Fern | 3        |
      | Admin    | Calathea    | 5        |
    When the admin sorts the sales by "<column>" "<direction>"
    Then the Sales page lists "<sales>"
    And the arrow is on "<column>" "<direction>"

    Examples:
      | column      | direction  | sales                                                        |
      | Plant       | ascending  | Areca Palm by Admin, Boston Fern by Admin, Calathea by Admin |
      | Plant       | descending | Calathea by Admin, Boston Fern by Admin, Areca Palm by Admin |
      | Quantity    | ascending  | Areca Palm by Admin, Boston Fern by Admin, Calathea by Admin |
      | Quantity    | descending | Calathea by Admin, Boston Fern by Admin, Areca Palm by Admin |
      | Total price | ascending  | Areca Palm by Admin, Boston Fern by Admin, Calathea by Admin |
      | Total price | descending | Calathea by Admin, Boston Fern by Admin, Areca Palm by Admin |
      | Sold date   | ascending  | Areca Palm by Admin, Boston Fern by Admin, Calathea by Admin |
      | Sold date   | descending | Calathea by Admin, Boston Fern by Admin, Areca Palm by Admin |

  @M04-UI-13 @UI_SALES_ADMIN_13
  Scenario: Verify Admin sees sales in the correct order when sorting by Plant name, Quantity, Total price or Sold date and that Reset restores the default order (reset)
    Given these sales exist:
      | customer | plant       | quantity |
      | Admin    | Areca Palm  | 1        |
      | Admin    | Boston Fern | 3        |
      | Admin    | Calathea    | 5        |
    And the sales are sorted by "Plant"
    When the admin resets the list
    Then the arrow is on "Sold date" "descending"
    And the Sales page lists "Calathea by Admin, Boston Fern by Admin, Areca Palm by Admin"

  @M04-UI-14 @UI_SALES_ADMIN_14
  Scenario: Verify Admin sees "No sales found" when no sale matches the search or the date range and Reset restores the list (search)
    When the admin searches for "zzz" with the Search button
    Then the list is empty and says "No sales found"

  @M04-UI-14 @UI_SALES_ADMIN_14
  Scenario: Verify Admin sees "No sales found" when no sale matches the search or the date range and Reset restores the list (date range)
    When the admin filters the sales from "2030-01-01" to "2030-01-31"
    Then the list is empty and says "No sales found"

  @M04-UI-14 @UI_SALES_ADMIN_14
  Scenario Outline: Verify Admin sees "No sales found" when no sale matches the search or the date range and Reset restores the list (reset after <filter>)
    Given the admin has sold 1 "Boston Fern"
    And the list is empty because of <filter>
    When the admin resets the list
    Then the search box and the dates are empty
    And all sales are listed again

    Examples:
      | filter       |
      | a search     |
      | a date range |
