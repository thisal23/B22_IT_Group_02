Feature: Plant management API

  @m03 @api @pm-api-01
  Scenario: PM-API-01 Verify an Admin can create a plant when all fields are valid and the price is saved with two decimals
    When I execute API case "PM-API-01"

  @m03 @api @pm-api-02
  Scenario: PM-API-02 Verify an Admin can create a plant when the name length is exactly 3 and exactly 25 characters
    When I execute API case "PM-API-02"

  @m03 @api @pm-api-03
  Scenario: PM-API-03 Verify plant creation is rejected when the name is empty, 2 characters or 26 characters
    When I execute API case "PM-API-03"

  @m03 @api @pm-api-04
  Scenario: PM-API-04 Verify plant creation is rejected when the name already exists in a different letter case, and the name is trimmed
    When I execute API case "PM-API-04"

  @m03 @api @pm-api-05
  Scenario: PM-API-05 Verify an Admin can create a plant when the price is at the boundary values or has trailing zeros
    When I execute API case "PM-API-05"

  @m03 @api @pm-api-06 @bug-001
  Scenario: PM-API-06 Verify plant creation is rejected when the price is missing, not a number, 0, negative, above 10000.00 or has more than 2 decimals
    When I execute API case "PM-API-06"

  @m03 @api @pm-api-07
  Scenario: PM-API-07 Verify quantity 0 is accepted and quantity is rejected when missing, negative, decimal or text
    When I execute API case "PM-API-07"

  @m03 @api @pm-api-08
  Scenario: PM-API-08 Verify plant creation is rejected when the category is missing, not a valid ID, does not exist or is a main category
    When I execute API case "PM-API-08"

  @m03 @api @pm-api-09
  Scenario: PM-API-09 Verify the plant list returns the first page sorted by name ascending with prices at two decimals when no parameters are sent
    When I execute API case "PM-API-09"

  @m03 @api @pm-api-10
  Scenario: PM-API-10 Verify the plant list can be searched by name and filtered by sub-category and by main category
    When I execute API case "PM-API-10"

  @m03 @api @pm-api-11
  Scenario: PM-API-11 Verify the plant list can be sorted by name, price and quantity, and invalid list parameters are rejected
    When I execute API case "PM-API-11"

  @m03 @api @pm-api-12
  Scenario: PM-API-12 Verify an Admin can view one plant by ID, and a non-existent ID returns 404
    When I execute API case "PM-API-12"

  @m03 @api @pm-api-13
  Scenario: PM-API-13 Verify an Admin can update a plant when valid data is sent, and keep its own name
    When I execute API case "PM-API-13"

  @m03 @api @pm-api-14
  Scenario: PM-API-14 Verify an update is rejected when the name duplicates another plant or a field breaks a rule
    When I execute API case "PM-API-14"

  @m03 @api @pm-api-15
  Scenario: PM-API-15 Verify a plant can be deleted when it has no sales, and deletion is rejected when it has sales records
    When I execute API case "PM-API-15"
