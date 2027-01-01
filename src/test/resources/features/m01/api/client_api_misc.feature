@m01 @api
Feature: Client API - unsupported methods, health, purchases and account details

  @API-M01-11
  Scenario: GET on the register endpoint is rejected with 405
    When a Guest sends a "GET" request to the register endpoint with no body
    Then the API responds with status 405
    And the response is a failure with the message "Method GET is not supported for this endpoint"

  @API-M01-11
  Scenario: PUT on the register endpoint is rejected with 405
    When a Guest sends a "PUT" request to the register endpoint with a valid body
    Then the API responds with status 405
    And the response is a failure with the message "Method PUT is not supported for this endpoint"

  @API-M01-12
  Scenario: The health endpoint reports that the application and the database are running
    When a Guest sends a health check request
    Then the API responds with status 200
    And the health report says the application and the database are running

  @API-M01-13 @known @issue-17
  Scenario: A Client retrieves only their own purchases
    Given Client A has 2 purchases and Client B has 3 purchases
    When Client A requests the purchases list
    Then the API responds with status 200
    And the response is successful and has a message
    And the list contains exactly 2 items
    And the list contains only Client A's purchases
    And each item shows the plant name, quantity, unit price and a total price equal to unit price times quantity
    And the two items show the totals "20.00" and "16.50"
    And every purchase date is in UTC and ends with Z
    And the items are ordered by purchase date with the newest first

  @API-M01-14
  Scenario Outline: The purchases list rejects the invalid list parameter "<query>"
    Given Client A has 2 purchases and Client B has 3 purchases
    When Client A requests the purchases list with the query "<query>"
    Then the API responds with status 400
    And the response message contains "<message>"

    Examples:
      | query      | message                                    |
      | page=0     | Page must be 1 or greater                  |
      | size=0     | Size must be between 1 and 100             |
      | size=101   | Size must be between 1 and 100             |
      | sortBy=abc | Invalid sortBy value. Allowed:             |
      | sortDir=up | Invalid sortDir value. Allowed: asc, desc  |

  @API-M01-14
  Scenario Outline: The purchases list handles the boundary value "<query>"
    Given Client A has 2 purchases and Client B has 3 purchases
    When Client A requests the purchases list with the query "<query>"
    Then the API responds with status 200
    And the list contains exactly <count> items

    Examples:
      | query    | count |
      | size=1   | 1     |
      | page=999 | 0     |

    @known @issue-17
    Examples: size=100
      | query    | count |
      | size=100 | 2     |

  @API-M01-15 @known @BUG-M01-001
  Scenario: A Client retrieves their own account details
    Given a Client account exists in the API
    When the new account logs in and reads its own details
    Then the account endpoint responds with status 200
    And the account role is "Client" and the status is "Active"
    And the account details show the registered full name, username and email
    And no password or password hash is returned