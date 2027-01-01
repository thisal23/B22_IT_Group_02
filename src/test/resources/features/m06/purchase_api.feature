@m06 @api
Feature: Buy Plant API (Client)
  Member 06 API test cases M06-API-10 to M06-API-15 (SRS v2.2 sections 4.6, 4.7 and 7.5).
  Logging in is setup only. Stock is read back through buy-info after every purchase,
  because the public API hides the stock unless it is 1 to 4.

  Background:
    Given the Client "user" is logged in through the API

  @M06-API-10
  Scenario: Verify Client gets the exact stock and unit price, or 404 for an unknown plant, when requesting Buy Plant info
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
    When the Client requests the Buy Plant info of "Boston Fern"
    Then the response status is 200
    And the Buy Plant info shows the name "Boston Fern", unit price "12.50" and available stock 10
    When the Client requests the Buy Plant info of plant ID 99999
    Then the response status is 404
    And the response is not successful with the message "Plant not found"

  @M06-API-11 @known @BUG-M06-001
  Scenario: Verify Client purchase reduces stock and appears in Admin sales with the Client username when buying 2 units
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
    When the Client buys 2 of "Boston Fern"
    Then the response status is 201
    And the purchase response shows unit price "12.50" and total price "25.00" with the message "Purchase completed successfully."
    And the Admin sales list has a sale of 2 "Boston Fern" to the customer "user"
    And the available stock of "Boston Fern" is 8

  @M06-API-12 @known @BUG-M06-001
  Scenario: Verify Client purchase is accepted when buying a quantity of exactly 1 or exactly the available stock
    Given these plants exist:
      | name    | category       | price | quantity |
      | Plant A | Indoor > Ferns | 10.00 | 5        |
      | Plant B | Indoor > Ferns | 10.00 | 5        |
    When the Client buys 1 of "Plant A"
    Then the response status is 201
    When the Client buys 5 of "Plant B"
    Then the response status is 201
    And the available stock of "Plant A" is 4
    And the available stock of "Plant B" is 0
    And a Guest sees "Plant B" as "Out of Stock"

  @M06-API-13
  Scenario Outline: Verify Client gets a quantity validation error when buying with a missing, 0, negative, decimal or above-stock quantity
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 5        |
    When the Client sends a purchase of "Boston Fern" with the quantity <quantity>
    Then the response status is 400
    And the response message is "Validation failed"
    And the field "quantity" has the error "<error>"
    And no purchase of "Boston Fern" is saved and its stock is still 5

    Examples:
      | quantity | error                           |
      | missing  | Quantity is required            |
      | 0        | Quantity must be greater than 0 |
      | -1       | Quantity must be greater than 0 |
      | 2.5      | Quantity must be a whole number |
      | 6        | Only 5 items available in stock |

  @M06-API-14
  Scenario: Verify Client gets an out-of-stock or plant-not-found error when buying a plant with stock 0 or an unknown ID
    Given these plants exist:
      | name        | category       | price | quantity |
      | Empty Plant | Indoor > Ferns | 10.00 | 0        |
    When the Client buys 1 of "Empty Plant"
    Then the response status is 409
    And the response message is "This plant is out of stock"
    When the Client buys 1 of plant ID 99999
    Then the response status is 400
    And the response message is "Validation failed"
    And the field "plantId" has the error "Plant not found"
    And no purchase of "Empty Plant" is saved and its stock is still 0

  @M06-API-15 @known @BUG-M06-001
  Scenario: Verify Client purchases leave stock at 0 with only one success when two Clients buy the last unit at the same moment
    Given these plants exist:
      | name     | category       | price | quantity |
      | Last One | Indoor > Ferns | 10.00 | 1        |
    And a second Client is registered and logged in
    When both Clients buy 1 of "Last One" at the same moment
    Then exactly one purchase gets 201 and the other gets 409 "This plant is out of stock"
    And the available stock of "Last One" is 0
    And only 1 purchase of "Last One" is saved
