@m04 @api
Feature: Access to the Sales API

  Background:
    Given the store has these plants:
      | plant       | price | stock |
      | Boston Fern | 12.50 | 10    |
      | Areca Palm  | 20.00 | 10    |
    And the admin has sold 1 "Areca Palm"

  @M04-API-14 @API_SALES_GUEST_01
  Scenario Outline: Verify Guest receives 401 when calling the Admin Sales APIs without a valid token (no token, <action>)
    When a guest without a token tries to <action>
    Then the response is 401 "Authentication required"
    And the response has no "data" field
    And the stock of "Boston Fern" is 10
    And "Boston Fern" has 0 sales

    Examples:
      | action         |
      | list the sales |
      | sell a plant   |

  @M04-API-14 @API_SALES_GUEST_01
  Scenario: Verify Guest receives 401 when calling the Admin Sales APIs without a valid token (invalid token)
    When a guest with an invalid token tries to list the sales
    Then the response is 401 "Invalid or expired token"
    And the response has no "data" field

  @M04-API-15 @API_SALES_CLIENT_01
  Scenario Outline: Verify Client receives 403 when calling the Admin Sales APIs with a Client token (<action>)
    When a client tries to <action>
    Then the response is 403 "You do not have permission to access this resource"
    And the stock of "Boston Fern" is 10
    And "Areca Palm" has 1 sale

    Examples:
      | action         |
      | list the sales |
      | sell a plant   |
      | delete a sale  |
      | see the stock  |

  @M04-API-16 @API_SALES_CLIENT_02 @known @BUG-M04-003
  Scenario: Verify Client receives only their own purchases when requesting My Purchases
    Given the plant "Del Fern" costs 12.50 and has 10 in stock
    And the client has bought 1 "Del Fern"
    When another client who has bought nothing lists their purchases
    Then the response is 200 "Purchases retrieved successfully"
    And the purchase list is empty
