@api
Feature: Plant management API
  API checks for the admin plant endpoints. Each scenario matches one test case.

  Scenario: Get the plant list
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin requests the plant list
    Then the response status is 200
    And the response message is "Plants retrieved successfully"
    And the plant names in order are:
      | Aloe Vera |
      | Mint      |
      | Oak       |

  Scenario: Sort plants by price
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin requests the plant list sorted by price descending
    Then the response status is 200
    And the plant names in order are:
      | Oak       |
      | Aloe Vera |
      | Mint      |

  Scenario: Search plants by name
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin searches plants for "oak"
    Then the response status is 200
    And the plant names in order are:
      | Oak |

  Scenario: Filter plants by a sub-category
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin filters plants by the category "Herbs"
    Then the response status is 200
    And the plant names in order are:
      | Mint |

  Scenario: Add a plant at the price and quantity limits
    Given an admin token
    And no plant named "Fern" exists
    When the admin adds a plant named "Fern" in "Succulents" at price "10000.00" with quantity "0"
    Then the response status is 201
    And the response message is "Plant created successfully"
    And the saved plant is low stock with price "10000.00" and quantity 0

  Scenario: Add a plant with the shortest allowed name
    Given an admin token
    And no plant named "Ivy" exists
    When the admin adds a plant named "Ivy" in "Succulents" at price "6.00" with quantity "8"
    Then the response status is 201
    And the response message is "Plant created successfully"
    And the saved plant name is "Ivy"

  Scenario: Reject a plant name that is too long
    Given an admin token
    When the admin adds a plant named "ABCDEFGHIJKLMNOPQRSTUVWXYZ" in "Succulents" at price "6.00" with quantity "8"
    Then the response status is 400
    And the field "name" has the error "Plant name must be between 3 and 25 characters"

  Scenario: Reject a price above 10000.00
    Given an admin token
    When the admin adds a plant named "Orchid" in "Succulents" at price "10000.01" with quantity "2"
    Then the response status is 400
    And the field "price" has the error "Price cannot exceed 10000.00"

  Scenario: Reject a price with more than two decimal places
    Given an admin token
    When the admin adds a plant named "Orchid" in "Succulents" at price "10.555" with quantity "2"
    Then the response status is 400
    And the field "price" has the error "Price can have at most 2 decimal places"

  Scenario: Reject a negative quantity
    Given an admin token
    When the admin adds a plant named "Orchid" in "Succulents" at price "10.00" with quantity "-1"
    Then the response status is 400
    And the field "quantity" has the error "Quantity cannot be negative"

  Scenario: Reject a quantity that is not a whole number
    Given an admin token
    When the admin adds a plant named "Orchid" in "Succulents" at price "10.00" with quantity "1.5"
    Then the response status is 400
    And the field "quantity" has the error "Quantity must be a whole number"

  Scenario: Reject a main category on a plant
    Given an admin token
    When the admin adds a plant named "Orchid" in "Indoor" at price "10.00" with quantity "2"
    Then the response status is 400
    And the field "categoryId" has the error "Category must be a sub-category"

  Scenario: Update a plant
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin updates "Aloe Vera" to quantity 2
    Then the response status is 200
    And the response message is "Plant updated successfully"
    And the saved plant is low stock with price "12.50" and quantity 2

  Scenario: Delete a plant with no sales
    Given an admin token
    And a plant named "Fern" exists in "Succulents" with price "9.00" and quantity 3
    When the admin deletes "Fern"
    Then the response status is 200
    And the response message is "Plant deleted successfully"

  Scenario: Get a plant that does not exist
    Given an admin token
    When the admin requests plant id 99999
    Then the response status is 404
    And the response message is "Plant not found"
