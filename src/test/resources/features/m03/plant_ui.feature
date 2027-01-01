Feature: Plant management pages

  @m03 @ui @pm-ui-01
  Scenario: PM-UI-01 Verify the Admin sees the plant list with 10 plants per page, default Name ascending order, price at two decimals and Edit, Delete and Add Plant actions
    When I execute UI case "PM-UI-01"

  @m03 @ui @pm-ui-02
  Scenario: PM-UI-02 Verify the Admin can search plants by partial name in any letter case and sees a message when none match
    When I execute UI case "PM-UI-02"

  @m03 @ui @pm-ui-03
  Scenario: PM-UI-03 Verify the Admin can filter plants by a sub-category and by a main category that includes its sub-categories
    When I execute UI case "PM-UI-03"

  @m03 @ui @pm-ui-04
  Scenario: PM-UI-04 Verify the Admin can sort plants by Name, Price and Quantity in both directions
    When I execute UI case "PM-UI-04"

  @m03 @ui @pm-ui-05
  Scenario: PM-UI-05 Verify the Low badge is shown when the quantity is below 5 and not shown at 5 or more
    When I execute UI case "PM-UI-05"

  @m03 @ui @pm-ui-06
  Scenario: PM-UI-06 Verify the Admin can add a plant when all fields are valid
    When I execute UI case "PM-UI-06"

  @m03 @ui @pm-ui-07
  Scenario: PM-UI-07 Verify the plant name shows errors when empty, 2 or 26 characters, and is accepted at 3 and 25 characters
    When I execute UI case "PM-UI-07"

  @m03 @ui @pm-ui-08
  Scenario: PM-UI-08 Verify the plant cannot be saved when the name already exists in a different letter case
    When I execute UI case "PM-UI-08"

  @m03 @ui @pm-ui-09 @bug-001
  Scenario: PM-UI-09 Verify the price is accepted at boundary values and trailing zeros and rejected above the maximum or with more than 2 decimals
    When I execute UI case "PM-UI-09"

  @m03 @ui @pm-ui-10
  Scenario: PM-UI-10 Verify the price shows errors when empty or not a number
    When I execute UI case "PM-UI-10"

  @m03 @ui @pm-ui-11
  Scenario: PM-UI-11 Verify the quantity is accepted at 0 and shows errors when empty, negative or a decimal
    When I execute UI case "PM-UI-11"

  @m03 @ui @pm-ui-12
  Scenario: PM-UI-12 Verify the Plant Category dropdown lists only sub-categories and a category is required
    When I execute UI case "PM-UI-12"

  @m03 @ui @pm-ui-13
  Scenario: PM-UI-13 Verify the Admin can edit a plant, and the edit page shows "Plant not found" for an unknown ID
    When I execute UI case "PM-UI-13"

  @m03 @ui @pm-ui-14
  Scenario: PM-UI-14 Verify the Admin can delete a plant after confirming, and nothing is deleted when the confirmation is cancelled
    When I execute UI case "PM-UI-14"

  @m03 @ui @pm-ui-15
  Scenario: PM-UI-15 Verify a plant that has sales records cannot be deleted
    When I execute UI case "PM-UI-15"

  @m03 @ui @pm-ui-16
  Scenario: PM-UI-16 Verify the Add Plant page shows the title, breadcrumb, the fields in order with mandatory markers and the Select a category option
    When I execute UI case "PM-UI-16"

  @m03 @ui @pm-ui-17
  Scenario: PM-UI-17 Verify the Category field shows a message with a link to Categories when no sub-category exists
    When I execute UI case "PM-UI-17"

  @m03 @ui @pm-ui-18
  Scenario: PM-UI-18 Verify the edit page shows "Plant not found" with a Back to Plants button for an unknown or non-numeric ID
    When I execute UI case "PM-UI-18"

  @m03 @ui @pm-ui-19
  Scenario: PM-UI-19 Verify prices and quantities in the plant list are shown with thousands separators and prices with two decimals
    When I execute UI case "PM-UI-19"

  @m03 @ui @pm-ui-20
  Scenario: PM-UI-20 Verify the plant list keeps the search, filter, sort and page in the address after refresh and Back, and Reset clears them
    When I execute UI case "PM-UI-20"
