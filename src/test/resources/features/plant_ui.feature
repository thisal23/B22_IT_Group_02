@ui
Feature: Plant management screens
  UI checks for the admin plant pages. Selenium drives the browser.
  The data is prepared through the API so each scenario starts from a known list.
  # The jar in this assignment serves the API only. These scenarios are ready for the Admin App pages.

  Scenario: View the plant list
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin logs in to the Admin App
    And the admin opens the plant list
    Then the prices are shown with two decimals
    And the list shows the plants in this order:
      | Aloe Vera |
      | Mint      |
      | Oak       |

  Scenario: No plants in the list
    Given an admin token
    And there are no plants
    When the admin logs in to the Admin App
    And the admin opens the plant list
    Then the page shows "No plants found"

  Scenario: Search plants by name on the list
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin logs in to the Admin App
    And the admin opens the plant list
    And the admin searches the list for "alo"
    Then the list includes "Aloe Vera"
    And the list does not include "Mint"

  Scenario: Filter the list by a sub-category
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin logs in to the Admin App
    And the admin opens the plant list
    And the admin filters the list by "Succulents"
    Then the list includes "Aloe Vera"
    And the list does not include "Mint"

  Scenario: Filter the list by a main category
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin logs in to the Admin App
    And the admin opens the plant list
    And the admin filters the list by "Indoor"
    Then the list includes "Aloe Vera"
    And the list includes "Mint"
    And the list does not include "Oak"

  Scenario: Low stock badge
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin logs in to the Admin App
    And the admin opens the plant list
    Then "Mint" shows a Low badge
    And "Oak" does not show a Low badge

  Scenario: Add a plant
    Given an admin token
    And no plant named "Spider Plant" exists
    When the admin logs in to the Admin App
    And the admin opens the add plant page
    And the admin saves a plant named "  Spider Plant  " in "Succulents" at price "12.5" with quantity "10"
    Then the page shows "Plant created successfully"
    And the page shows "Spider Plant"
    And the page shows "12.50"

  Scenario: Required plant fields
    Given an admin token
    When the admin logs in to the Admin App
    And the admin opens the add plant page
    And the admin saves the add form without entering anything
    Then the page shows "Plant name is required"
    And the page shows "Category is required"
    And the page shows "Price is required"
    And the page shows "Quantity is required"

  Scenario: Plant name too short
    Given an admin token
    When the admin logs in to the Admin App
    And the admin opens the add plant page
    And the admin saves a plant named "Ab" in "Succulents" at price "10" with quantity "5"
    Then the page shows "Plant name must be between 3 and 25 characters"

  Scenario: Duplicate plant name
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin logs in to the Admin App
    And the admin opens the add plant page
    And the admin saves a plant named "aloe vera" in "Succulents" at price "8" with quantity "2"
    Then the page shows "Plant name already exists"

  Scenario: Price must be greater than 0
    Given an admin token
    When the admin logs in to the Admin App
    And the admin opens the add plant page
    And the admin saves a plant named "Basil" in "Succulents" at price "0" with quantity "3"
    Then the page shows "Price must be greater than 0"

  Scenario: Category dropdown lists sub-categories only
    Given an admin token
    When the admin logs in to the Admin App
    And the admin opens the add plant page
    Then the category dropdown lists sub-categories only

  Scenario: Edit a plant
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    When the admin logs in to the Admin App
    And the admin opens the plant list
    And the admin changes the price of "Aloe Vera" to "15"
    Then the page shows "Plant updated successfully"
    And the page shows "15.00"

  Scenario: Delete a plant
    Given an admin token
    And a plant named "Basil" exists in "Succulents" with price "4.00" and quantity 2
    When the admin logs in to the Admin App
    And the admin opens the plant list
    And the admin deletes "Basil" from the list
    Then the page shows "Plant deleted successfully"
    And the list does not include "Basil"

  Scenario: Cannot delete a plant that has sales
    Given an admin token
    And the sample plants are in place:
      | name      | category   | price | quantity |
      | Aloe Vera | Succulents | 12.50 | 10       |
      | Mint      | Herbs      | 5.00  | 4        |
      | Oak       | Trees      | 20.00 | 5        |
    And the plant "Aloe Vera" has a sale
    When the admin logs in to the Admin App
    And the admin opens the plant list
    And the admin deletes "Aloe Vera" from the list
    Then the page shows "Plant cannot be deleted because it has sales records."
    And the list includes "Aloe Vera"
