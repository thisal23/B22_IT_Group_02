@m04 @api
Feature: Selling a plant through the Admin API

  Background:
    Given the admin has a valid token
    And the plant "Boston Fern" costs 12.50 and has 10 in stock

  @M04-API-01 @API_SALES_ADMIN_01
  Scenario: Verify Admin receives 201 and the stock is reduced when creating a sale with a valid plant ID and quantity
    When the admin sells 3 "Boston Fern"
    Then the response is 201 "Sale completed successfully"
    And the sale shows:
      | field      | value       |
      | plantName  | Boston Fern |
      | quantity   | 3           |
      | unitPrice  | 12.50       |
      | totalPrice | 37.50       |
      | customer   | Admin       |
    And the sold date is in UTC
    And the stock of "Boston Fern" is 7
    And the sale is the first one in the sales list

  @M04-API-02 @API_SALES_ADMIN_02
  Scenario Outline: Verify Admin receives 201 when creating sales with boundary quantity and price values (<quantity> of <plant>)
    Given the plant "<plant>" costs <price> and has 5 in stock
    When the admin sells <quantity> "<plant>"
    Then the response is 201 "Sale completed successfully"
    And the sale shows:
      | field      | value   |
      | unitPrice  | <price> |
      | totalPrice | <total> |
    And the stock of "<plant>" is <stock left>

    Examples:
      | plant          | price    | quantity | total    | stock left |
      | Areca Palm     | 20.00    | 1        | 20.00    | 4          |
      | Max Price Fern | 10000.00 | 5        | 50000.00 | 0          |

  @M04-API-02 @API_SALES_ADMIN_02
  Scenario: Verify Admin receives 201 when creating sales with boundary quantity and price values (all remaining stock)
    Given the plant "Areca Palm" costs 20.00 and has 5 in stock
    And the admin has sold 1 "Areca Palm"
    When the admin sells 4 "Areca Palm"
    Then the response is 201 "Sale completed successfully"
    And the sale shows:
      | field      | value |
      | totalPrice | 80.00 |
    And the stock of "Areca Palm" is 0

  @M04-API-02 @API_SALES_ADMIN_02
  Scenario: Verify Admin receives 201 when creating sales with boundary quantity and price values (quantity sent as text)
    Given the plant "Calathea" costs 8.00 and has 10 in stock
    When the admin sells 3 "Calathea" with the quantity as text
    Then the response is 201 "Sale completed successfully"
    And the sale shows:
      | field      | value |
      | quantity   | 3     |
      | totalPrice | 24.00 |
    And the stock of "Calathea" is 7

  @M04-API-03 @API_SALES_ADMIN_03
  Scenario Outline: Verify Admin receives 400 with the correct quantity error when the quantity is 0, negative, a decimal or above the stock (quantity <quantity>)
    Given "Boston Fern" has 5 in stock
    When the admin tries to sell <quantity> "Boston Fern"
    Then the response is 400 "Validation failed"
    And the only error is "<message>" for "quantity"
    And the stock of "Boston Fern" is 5

    Examples:
      | quantity | message                         |
      | 0        | Quantity must be greater than 0 |
      | -1       | Quantity must be greater than 0 |
      | 2.5      | Quantity must be a whole number |
      | 6        | Only 5 items available in stock |

  @M04-API-04 @API_SALES_ADMIN_04
  Scenario: Verify Admin receives 400 with the correct field errors when the plant ID is missing, not a number or does not exist (empty body)
    Given the number of sales is known
    When the admin sends a sale without any details
    Then the response is 400 "Validation failed"
    And the errors are:
      | field    | message              |
      | plantId  | Plant is required    |
      | quantity | Quantity is required |
    And no sale is added

  @M04-API-04 @API_SALES_ADMIN_04
  Scenario Outline: Verify Admin receives 400 with the correct field errors when the plant ID is missing, not a number or does not exist (plant ID "<plant id>")
    Given the number of sales is known
    When the admin tries to sell the plant with ID "<plant id>"
    Then the response is 400 "Validation failed"
    And the only error is "<message>" for "plantId"
    And no sale is added

    Examples:
      | plant id | message                        |
      |          | Plant is required              |
      | abc      | Plant must be a valid plant ID |
      | 99999    | Plant not found                |

  @M04-API-05 @API_SALES_ADMIN_05
  Scenario Outline: Verify Admin receives 409 "This plant is out of stock" when creating a sale for a plant with stock 0 (quantity <quantity>)
    Given the plant "Zero Stock Fern" costs 12.50 and has 0 in stock
    When the admin tries to sell <quantity> "Zero Stock Fern"
    Then the response is 409 "This plant is out of stock"
    And the stock of "Zero Stock Fern" is 0
    And "Zero Stock Fern" has 0 sales

    Examples:
      | quantity |
      | 1        |
      | 5        |

  @M04-API-06 @API_SALES_ADMIN_06
  Scenario: Verify Admin gets only one successful sale and stock never goes negative when five sales of the last unit are sent at once
    Given the plant "Last One" costs 12.50 and has 1 in stock
    When 5 sales of "Last One" are sent at the same time
    Then only 1 sale is accepted
    But the other 4 are refused with 409 "This plant is out of stock"
    And the stock of "Last One" is 0
    And "Last One" has 1 sale

  @M04-API-07 @API_SALES_ADMIN_07
  Scenario: Verify Admin receives only in-stock plants sorted by name when requesting the in-stock plant list (plants with stock)
    Given the store also has these plants:
      | plant       | price | stock |
      | Zinnia      | 5.00  | 3     |
      | Aloe Vera   | 5.00  | 1     |
      | Empty Plant | 5.00  | 0     |
    When the admin asks for the plants in stock
    Then the plants in stock are:
      | label                   |
      | Aloe Vera (Stock: 1)    |
      | Boston Fern (Stock: 10) |
      | Zinnia (Stock: 3)       |

  @M04-API-07 @API_SALES_ADMIN_07
  Scenario: Verify Admin receives only in-stock plants sorted by name when requesting the in-stock plant list (after the last item is sold)
    Given the plant "Aloe Vera" costs 5.00 and has 1 in stock
    And the admin has sold 1 "Aloe Vera"
    When the admin asks for the plants in stock
    Then the plants in stock are:
      | label                   |
      | Boston Fern (Stock: 10) |

  @M04-API-08 @API_SALES_ADMIN_08
  Scenario: Verify Admin sees the original unit price and total on an existing sale when the plant price is changed later (earlier sale)
    Given the plant "Price Fern" costs 10.00 and has 10 in stock
    And the admin has sold 2 "Price Fern"
    When the price of "Price Fern" changes to 15.00
    Then the earlier sale of "Price Fern" shows:
      | field      | value |
      | unitPrice  | 10.00 |
      | totalPrice | 20.00 |

  @M04-API-08 @API_SALES_ADMIN_08
  Scenario: Verify Admin sees the original unit price and total on an existing sale when the plant price is changed later (new sale)
    Given the plant "Price Fern" costs 10.00 and has 10 in stock
    And the price of "Price Fern" changes to 15.00
    When the admin sells 1 "Price Fern"
    Then the response is 201 "Sale completed successfully"
    And the sale shows:
      | field      | value |
      | unitPrice  | 15.00 |
      | totalPrice | 15.00 |
