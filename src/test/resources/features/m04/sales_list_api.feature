@m04 @api
Feature: Listing and deleting sales through the Admin API

  Background:
    Given the admin has a valid token
    And the store has these plants:
      | plant       | price | stock |
      | Boston Fern | 12.50 | 10    |
      | Areca Palm  | 20.00 | 10    |
      | Calathea    | 8.00  | 10    |

  @M04-API-09
  Scenario: Verify Admin receives 10 sales per page, newest first, when requesting the sales list with default parameters (page 1)
    Given "Boston Fern" has 11 sales by the admin and a newer one by the client
    When the admin lists the sales of these plants
    Then the response is 200 "Sales retrieved successfully"
    And the page shows:
      | field         | value |
      | page          | 1     |
      | size          | 10    |
      | totalElements | 12    |
      | totalPages    | 2     |
    And the page has 10 sales
    And the newest sale is first and belongs to "user"

  @M04-API-09
  Scenario: Verify Admin receives 10 sales per page, newest first, when requesting the sales list with default parameters (page 2)
    Given "Boston Fern" has 11 sales by the admin and a newer one by the client
    When the admin lists page 2 of the sales of these plants
    Then the response is 200 "Sales retrieved successfully"
    And the page shows:
      | field | value |
      | last  | true  |
    And the page has 2 sales

  @M04-API-10
  Scenario Outline: Verify Admin receives only matching sales when searching by plant name or customer and filtering by customerType (search "<text>")
    Given these sales exist:
      | customer | plant       | quantity |
      | Admin    | Boston Fern | 1        |
      | Admin    | Areca Palm  | 1        |
      | user     | Areca Palm  | 1        |
    When the admin lists the sales with search "<text>"
    Then the response is 200 "Sales retrieved successfully"
    And the sales returned are "<sales>"
    And every sale returned contains "<text>"

    Examples:
      | text   | sales                                     |
      | BOSTON | Boston Fern by Admin                      |
      | admin  | Areca Palm by Admin, Boston Fern by Admin |
      | %      |                                           |

  @M04-API-10
  Scenario Outline: Verify Admin receives only matching sales when searching by plant name or customer and filtering by customerType (customer type <type>)
    Given these sales exist:
      | customer | plant       | quantity |
      | Admin    | Boston Fern | 1        |
      | Admin    | Areca Palm  | 1        |
      | user     | Areca Palm  | 1        |
    When the admin lists the sales with customerType "<type>"
    Then the response is 200 "Sales retrieved successfully"
    And the sales returned are "<sales>"
    And every sale returned has the customer type "<type>"

    Examples:
      | type   | sales                                     |
      | CLIENT | Areca Palm by user                        |
      | ADMIN  | Areca Palm by Admin, Boston Fern by Admin |

  @M04-API-10
  Scenario: Verify Admin receives only matching sales when searching by plant name or customer and filtering by customerType (unknown customer type)
    When the admin lists the sales with customerType "XYZ"
    Then the response is 400 "Invalid value for parameter 'customerType'"
    And the success value is false

  @M04-API-11
  Scenario Outline: Verify Admin receives today's sales (Sri Lanka calendar day) when soldFrom and soldTo are both today, and 400 when the date range is invalid (from "<from>" to "<to>")
    Given these sales exist:
      | customer | plant       | quantity |
      | Admin    | Boston Fern | 1        |
      | Admin    | Areca Palm  | 1        |
    When the admin lists the sales sold from "<from>" to "<to>"
    Then the response is 200 "Sales retrieved successfully"
    And the sales returned are "<sales>"

    Examples:
      | from     | to        | sales                                     |
      | today    | today     | Areca Palm by Admin, Boston Fern by Admin |
      | tomorrow |           |                                           |
      |          | yesterday |                                           |

  @M04-API-11
  Scenario: Verify Admin receives today's sales (Sri Lanka calendar day) when soldFrom and soldTo are both today, and 400 when the date range is invalid (range ends before it starts)
    When the admin lists the sales sold from "today" to "yesterday"
    Then the response is 400 "soldFrom must be on or before soldTo"

  @M04-API-11
  Scenario: Verify Admin receives today's sales (Sri Lanka calendar day) when soldFrom and soldTo are both today, and 400 when the date range is invalid (wrong date format)
    When the admin lists the sales sold from "12-12-2026" to ""
    Then the response is 400 "Invalid value for parameter 'soldFrom'"
    And the success value is false

  @M04-API-12
  Scenario: Verify Admin receives correctly sorted sales when sorting by an allowed field, and 400 when a list parameter is invalid (sorted by total price)
    Given these sales exist:
      | customer | plant       | quantity |
      | Admin    | Areca Palm  | 1        |
      | Admin    | Boston Fern | 3        |
      | Admin    | Calathea    | 5        |
    When the admin lists the sales of these plants sorted by "totalPrice" "asc"
    Then the response is 200 "Sales retrieved successfully"
    And the total prices are "20.00, 37.50, 40.00"

  @M04-API-12
  Scenario Outline: Verify Admin receives correctly sorted sales when sorting by an allowed field, and 400 when a list parameter is invalid (<parameter> is <value>)
    When the admin lists the sales with <parameter> "<value>"
    Then the response is 400 "<message>"

    Examples:
      | parameter | value    | message                                                                  |
      | page      | 0        | Page must be 1 or greater                                                |
      | size      | 101      | Size must be between 1 and 100                                           |
      | sortBy    | customer | Invalid sortBy value. Allowed: soldDate, plantName, quantity, totalPrice |
      | sortDir   | up       | Invalid sortDir value. Allowed: asc, desc                                |

  @M04-API-12
  Scenario: Verify Admin receives correctly sorted sales when sorting by an allowed field, and 400 when a list parameter is invalid (page after the last page)
    When the admin lists the sales with page "999"
    Then the response is 200 "Sales retrieved successfully"
    And the page has 0 sales

  @M04-API-13 @known @issue-3
  Scenario: Verify Admin receives 200 and the stock is restored when deleting a sale, and 404 when deleting it again (first delete)
    Given the client has bought 2 "Boston Fern"
    When the admin deletes the sale of "Boston Fern"
    Then the response is 200 "Sale deleted successfully"
    And the response has no "data" field
    And the client no longer has the purchase of "Boston Fern"
    And the stock of "Boston Fern" is 10

  @M04-API-13
  Scenario: Verify Admin receives 200 and the stock is restored when deleting a sale, and 404 when deleting it again (repeated delete)
    Given the client has bought 2 "Boston Fern"
    And the admin has already deleted the sale of "Boston Fern"
    When the admin deletes the sale of "Boston Fern"
    Then the response is 404 "Sale not found"

  @M04-API-16 @known @BUG-M04-005
  Scenario: Verify Admin receives 404 for the repeated requests when the same sale is deleted by several requests at the same time
    Given "Boston Fern" has 10 sales by the admin
    When 5 requests to delete each sale of "Boston Fern" are sent at the same time
    Then 10 requests return 200 "Sale deleted successfully"
    But 40 requests return 404 "Sale not found"
    And the stock of "Boston Fern" is 10

  @M04-API-17 @known @BUG-M04-004
  Scenario Outline: Verify Admin receives 200 when filtering the sales list by 29 February of a leap year (from "<from>" to "<to>")
    When the admin lists the sales sold from "<from>" to "<to>"
    Then the response is 200 "Sales retrieved successfully"

    Examples:
      | from       | to         |
      | 2024-02-29 | 2024-02-29 |
      | 2028-02-29 |            |
      |            | 2024-02-29 |
