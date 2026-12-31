# Plant names and categories get a short prefix for this scenario.
# The scenario deletes only the rows it created.
@m03 @api
Feature: Plant management API

  @PM-API-01
  Scenario: Verify an Admin can create a plant when all fields are valid and the price is saved with two decimals
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin creates a plant named "Boston Fern" in "Ferns" with price "12.5" and quantity "20"
    Then the response status is 201
    And the message is "Plant created successfully"
    And the saved price is "12.50"
    And the plant can be read back with price "12.50" and quantity 20

  @PM-API-02
  Scenario: Verify an Admin can create a plant when the name length is exactly 3 and exactly 25 characters
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin creates a plant with a name of 3 characters in "Ferns" with price "5" and quantity "1"
    Then the response status is 201
    And the message is "Plant created successfully"
    And the saved name is the name just sent
    When the admin creates a plant with a name of 25 characters in "Ferns" with price "5" and quantity "1"
    Then the response status is 201
    And the message is "Plant created successfully"
    And the saved name is the name just sent

  @PM-API-03
  Scenario: Verify plant creation is rejected when the name is empty, 2 characters or 26 characters
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin creates a plant with an empty name in "Ferns" with price "5" and quantity "1"
    Then the response status is 400
    And the message is "Validation failed"
    And the error on "name" is "Plant name is required"
    When the admin creates a plant with a name of 2 characters in "Ferns" with price "5" and quantity "1"
    Then the response status is 400
    And the message is "Validation failed"
    And the error on "name" is "Plant name must be between 3 and 25 characters"
    When the admin creates a plant with a name of 26 characters in "Ferns" with price "5" and quantity "1"
    Then the response status is 400
    And the message is "Validation failed"
    And the error on "name" is "Plant name must be between 3 and 25 characters"

  @PM-API-04
  Scenario: Verify plant creation is rejected when the name already exists in a different letter case, and the name is trimmed
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Boston Fern" in "Ferns" with price "10" and quantity 5
    When the admin creates a plant named "Boston Fern" in a different letter case in "Ferns" with price "10" and quantity "5"
    Then the response status is 409
    And the error on "name" is "Plant name already exists"
    When the admin creates a plant named "Boston Fern" with surrounding spaces in "Ferns" with price "10" and quantity "5"
    Then the response status is 409
    And the error on "name" is "Plant name already exists"
    When the admin creates a plant named "Palm Leaf" with surrounding spaces in "Ferns" with price "10" and quantity "5"
    Then the response status is 201
    And the message is "Plant created successfully"
    And the saved name has no extra spaces
    And the plant can be read back with price "10.00" and quantity 5

  @PM-API-05
  Scenario: Verify an Admin can create a plant when the price is at the boundary values or has trailing zeros
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin creates a plant named "Cent Plant" in "Ferns" with price "0.01" and quantity "1"
    Then the response status is 201
    And the saved price is "0.01"
    And the plant can be read back with price "0.01" and quantity 1
    When the admin creates a plant named "Max Plant" in "Ferns" with price "10000" and quantity "1"
    Then the response status is 201
    And the saved price is "10000.00"
    When the admin creates a plant named "Max Again" in "Ferns" with price "10000.00" and quantity "1"
    Then the response status is 201
    And the saved price is "10000.00"
    When the admin creates a plant named "Trailing Plant" in "Ferns" with price "10.500" and quantity "1"
    Then the response status is 201
    And the saved price is "10.50"
    When the admin creates a plant named "Text Price" in "Ferns" with the price sent as text "7.00" and quantity "1"
    Then the response status is 201
    And the saved price is "7.00"
    When the admin creates a plant named "Plain Price" in "Ferns" with price "12.5" and quantity "1"
    Then the response status is 201
    And the saved price is "12.50"

  @PM-API-06 @known @BUG-001
  Scenario: Verify plant creation is rejected when the price is missing, not a number, 0, negative, above 10000.00 or has more than 2 decimals
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin creates a plant named "No Price" in "Ferns" with no price and quantity "1"
    Then the response status is 400
    And the message is "Validation failed"
    And the error on "price" is "Price is required"
    When the admin creates a plant named "Bad Price" in "Ferns" with price "abc" and quantity "1"
    Then the response status is 400
    And the error on "price" is "Price must be a number"
    When the admin creates a plant named "Zero Price" in "Ferns" with price "0" and quantity "1"
    Then the response status is 400
    And the message is "Validation failed"
    And the error on "price" is "Price must be greater than 0"
    When the admin creates a plant named "Minus Price" in "Ferns" with price "-1" and quantity "1"
    Then the response status is 400
    And the error on "price" is "Price must be greater than 0"
    When the admin creates a plant named "Over Price" in "Ferns" with price "10000.01" and quantity "1"
    Then the response status is 400
    And the error on "price" is "Price cannot exceed 10000.00"
    When the admin creates a plant named "Long Price" in "Ferns" with price "10.555" and quantity "1"
    Then the response status is 400
    And the error on "price" is "Price can have at most 2 decimal places"

  @PM-API-07
  Scenario: Verify quantity 0 is accepted and quantity is rejected when missing, negative, decimal or text
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin creates a plant named "Zero Qty" in "Ferns" with price "5" and quantity "0"
    Then the response status is 201
    And the message is "Plant created successfully"
    When the admin creates a plant named "No Qty" in "Ferns" with price "5" and no quantity
    Then the response status is 400
    And the message is "Validation failed"
    And the error on "quantity" is "Quantity is required"
    When the admin creates a plant named "Minus Qty" in "Ferns" with price "5" and quantity "-1"
    Then the response status is 400
    And the error on "quantity" is "Quantity cannot be negative"
    When the admin creates a plant named "Decimal Qty" in "Ferns" with price "5" and quantity "2.5"
    Then the response status is 400
    And the error on "quantity" is "Quantity must be a whole number"
    When the admin creates a plant named "Text Qty" in "Ferns" with price "5" and quantity "abc"
    Then the response status is 400
    And the error on "quantity" is "Quantity must be a whole number"
    When the admin creates a plant named "Text Number" in "Ferns" with price "5" and the quantity sent as text "3"
    Then the response status is 201
    And the message is "Plant created successfully"

  @PM-API-08
  Scenario: Verify plant creation is rejected when the category is missing, not a valid ID, does not exist or is a main category
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin creates a plant named "No Category" with no category, price "5" and quantity "1"
    Then the response status is 400
    And the message is "Validation failed"
    And the error on "categoryId" is "Category is required"
    When the admin creates a plant named "Bad Category" with category id "abc", price "5" and quantity "1"
    Then the response status is 400
    And the error on "categoryId" is "Category must be a valid category ID"
    When the admin creates a plant named "Missing Category" with category id "99999", price "5" and quantity "1"
    Then the response status is 400
    And the error on "categoryId" is "Category not found"
    When the admin creates a plant named "Main Category" in the main category "Indoor" with price "5" and quantity "1"
    Then the response status is 400
    And the error on "categoryId" is "Category must be a sub-category"

  @PM-API-09
  Scenario: Verify the plant list returns the first page sorted by name ascending with prices at two decimals when no parameters are sent
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And 12 plants exist, including "Boston Fern" priced at "12.5" with quantity 20
    When the admin lists plants
    Then the response status is 200
    And the message is "Plants retrieved successfully"
    And the list page has 10 plants
    And the list is sorted by name ascending
    And the list prices have two decimal places
    And each listed plant has a name, category, price and quantity

  @PM-API-10
  Scenario: Verify the plant list can be searched by name and filtered by sub-category and by main category
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Boston Fern" in "Ferns" with price "12.5" and quantity 20
    And a plant "Areca Palm" in "Palms" with price "20" and quantity 5
    And a plant "Cactus" in "Desert" with price "8" and quantity 3
    When the admin lists plants with search "FERN"
    Then the response status is 200
    And the list contains "Boston Fern"
    When the admin lists plants in category "Ferns"
    Then the response status is 200
    And the list contains only "Boston Fern"
    And every listed plant is in "Ferns"
    When the admin lists plants in category "Indoor"
    Then the response status is 200
    And the list contains "Boston Fern"
    And the list contains "Areca Palm"
    And every listed plant is under "Indoor"
    When the admin lists plants with search "zzz"
    Then the response status is 200
    And the list is empty

  @PM-API-11
  Scenario: Verify the plant list can be sorted by name, price and quantity, and invalid list parameters are rejected
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And 5 plants with different names, prices and quantities exist
    When the admin lists plants sorted by "price" "desc"
    Then the response status is 200
    And the list is sorted by "price" "desc"
    When the admin lists plants sorted by "quantity" "asc"
    Then the response status is 200
    And the list is sorted by "quantity" "asc"
    When the admin lists plants sorted by "name" "desc"
    Then the response status is 200
    And the list is sorted by "name" "desc"
    When the admin requests the plant list with query "sortBy=abc"
    Then the response status is 400
    And the message is "Invalid sortBy value. Allowed: name, price, quantity"
    When the admin requests the plant list with query "sortDir=up"
    Then the response status is 400
    And the message is "Invalid sortDir value. Allowed: asc, desc"
    When the admin requests the plant list with query "page=0"
    Then the response status is 400
    And the message is "Page must be 1 or greater"
    When the admin requests the plant list with query "size=101"
    Then the response status is 400
    And the message is "Size must be between 1 and 100"
    When the admin requests the plant list with query "page=999"
    Then the response status is 200
    And the list is empty

  @PM-API-12
  Scenario: Verify an Admin can view one plant by ID, and a non-existent ID returns 404
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Boston Fern" in "Ferns" with price "12.5" and quantity 20
    When the admin reads the plant "Boston Fern"
    Then the response status is 200
    And the plant record has a name, category, price and quantity
    And the saved price is "12.50"
    When the admin reads plant id 99999
    Then the response status is 404
    And the message is "Plant not found"

  @PM-API-13
  Scenario: Verify an Admin can update a plant when valid data is sent, and keep its own name
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Boston Fern" in "Ferns" with price "12.5" and quantity 20
    And a plant "Areca Palm" in "Palms" with price "20" and quantity 5
    When the admin updates "Boston Fern" to name "Boston Fern" price "15.25" quantity "8" in "Ferns"
    Then the response status is 200
    And the message is "Plant updated successfully"
    And the saved price is "15.25"
    When the admin updates "Boston Fern" to name "Fern King" price "15.25" quantity "8" in "Ferns"
    Then the response status is 200
    And the message is "Plant updated successfully"
    And the saved price is "15.25"
    When the admin updates plant id 99999 with name "Nobody" price "5" quantity "1" in "Ferns"
    Then the response status is 404
    And the message is "Plant not found"

  @PM-API-14
  Scenario: Verify an update is rejected when the name duplicates another plant or a field breaks a rule
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Boston Fern" in "Ferns" with price "12.5" and quantity 20
    And a plant "Areca Palm" in "Palms" with price "20" and quantity 5
    And the original values of "Boston Fern" are remembered
    When the admin updates "Boston Fern" using the lower-case name of "Areca Palm" with price "12.5" quantity "20" in "Ferns"
    Then the response status is 409
    And the error on "name" is "Plant name already exists"
    And the plant "Boston Fern" is unchanged
    When the admin updates "Boston Fern" to name "Boston Fern" price "10000.01" quantity "20" in "Ferns"
    Then the response status is 400
    And the error on "price" is "Price cannot exceed 10000.00"
    And the plant "Boston Fern" is unchanged
    When the admin updates "Boston Fern" to name "Boston Fern" price "12.5" quantity "-1" in "Ferns"
    Then the response status is 400
    And the error on "quantity" is "Quantity cannot be negative"
    And the plant "Boston Fern" is unchanged
    When the admin updates "Boston Fern" with price "12.5" quantity "20" in the main category "Indoor"
    Then the response status is 400
    And the error on "categoryId" is "Category must be a sub-category"
    And the plant "Boston Fern" is unchanged

  @PM-API-15
  Scenario: Verify a plant can be deleted when it has no sales, and deletion is rejected when it has sales records
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Temp Plant" in "Ferns" with price "5" and quantity 1
    And a plant "Sold Plant" in "Ferns" with price "5" and quantity 4
    And the plant "Sold Plant" has a sale
    When the admin deletes the plant "Temp Plant"
    Then the response status is 200
    And the message is "Plant deleted successfully"
    When the admin deletes the plant "Sold Plant"
    Then the response status is 409
    And the message is "Plant cannot be deleted because it has sales records."
    When the admin reads the plant "Sold Plant"
    Then the response status is 200
    When the admin deletes the plant "Temp Plant"
    Then the response status is 404
    And the message is "Plant not found"
