@m01 @ui
Feature: Client purchases and access rules

  @UI-M01-12
  Scenario: Logged-in Client opening the registration page is redirected to the Plant Catalog
    Given the Client "user" is logged in with password "User@123"
    When the Client opens the page "/client/register"
    Then the Plant Catalog is displayed
    And the registration form is not displayed

  @UI-M01-13 @known @issue-17
  Scenario: A Client sees only their own purchases with the correct columns and two-decimal prices
    Given two Clients have made purchases
    And that Client is logged in
    When the Client opens the page "/client/purchases"
    Then the purchases table has the columns "Plant, Quantity, Unit Price, Total Price, Purchase Date"
    And the table shows only 2 purchases
    And the row of that Client's plant 1 shows quantity 2, unit price "12.50" and total price "25.00"
    And the row of that Client's plant 2 shows quantity 3, unit price "1,250.50" and total price "3,751.50"
    And the other Client's plant is not listed
    And the Purchase Date of every row is shown like "26 Nov 2026, 09:42"

  @UI-M01-14 @known @issue-17
  Scenario: Purchases are shown newest first by default and are paged 10 per page
    Given the Client has made 12 purchases one after another
    And that Client is logged in
    When the Client opens the page "/client/purchases"
    Then the summary line shows "Showing 1–10 of 12 purchases"
    And the page lists the purchases ordered by date descending
    When the Client goes to the next page
    Then the summary line shows "Showing 11–12 of 12 purchases"
    And the page lists the purchases ordered by date descending

  @UI-M01-14 @known @issue-17
  Scenario Outline: Purchases can be sorted by clicking a column header
    Given the Client has made 12 purchases
    And that Client is logged in
    When the Client opens the page "/client/purchases"
    And the Client clicks the "<header>" column header <times> times
    Then the page lists the purchases ordered by <field> <direction>

    Examples:
      | header      | times | field    | direction  |
      | Plant       | 1     | plant    | ascending  |
      | Plant       | 2     | plant    | descending |
      | Quantity    | 1     | quantity | ascending  |
      | Quantity    | 2     | quantity | descending |
      | Total Price | 1     | total    | ascending  |
      | Total Price | 2     | total    | descending |

  @UI-M01-15 @known @issue-17
  Scenario: The empty message is shown when a Client has no purchases
    Given a new Client with no purchases exists
    And that Client is logged in
    When the Client opens the page "/client/purchases"
    Then the empty message "You have not made any purchases yet." is shown
    And a "Browse plants" button is shown

  @UI-M01-15 @known @issue-17
  Scenario: The Browse plants button opens the Plant Catalog
    Given a new Client with no purchases exists
    And that Client is logged in
    When the Client opens the page "/client/purchases"
    And the Client clicks the "Browse plants" button
    Then the Plant Catalog is displayed