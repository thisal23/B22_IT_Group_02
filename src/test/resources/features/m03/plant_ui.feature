@m03 @ui

Feature: Plant management pages

  @M03-UI-01
  @known @BUG-M03-003 @issue-24
  Scenario: PM-UI-01 Verify the Admin sees the plant list with 10 plants per page, default Name ascending order, price at two decimals and Edit, Delete and Add Plant actions
    When I execute UI case "PM-UI-01"

  @M03-UI-02
  Scenario: PM-UI-02 Verify the Admin can search plants by partial name in any letter case and sees a message when none match
    When I execute UI case "PM-UI-02"

  @M03-UI-03
  Scenario: PM-UI-03 Verify the Admin can filter plants by a sub-category and by a main category that includes its sub-categories
    When I execute UI case "PM-UI-03"

  @M03-UI-04
  Scenario: PM-UI-04 Verify the Admin can sort plants by Name, Price and Quantity in both directions
    When I execute UI case "PM-UI-04"

  @M03-UI-05
  @known @BUG-M03-002 @issue-23
  Scenario: PM-UI-05 Verify the Low badge is shown when the quantity is below 5 and not shown at 5 or more
    When I execute UI case "PM-UI-05"

  @M03-UI-06
  Scenario: PM-UI-06 Verify the Admin can add a plant when all fields are valid
    When I execute UI case "PM-UI-06"

  @M03-UI-07
  Scenario: PM-UI-07 Verify the plant name shows errors when empty, 2 or 26 characters, and is accepted at 3 and 25 characters
    When I execute UI case "PM-UI-07"

  @M03-UI-08
  Scenario: PM-UI-08 Verify the plant cannot be saved when the name already exists in a different letter case
    When I execute UI case "PM-UI-08"

  @M03-UI-09
  @known @BUG-M03-001 @issue-20
  Scenario: PM-UI-09 Verify the price is accepted at boundary values and trailing zeros and rejected above the maximum or with more than 2 decimals
    When I execute UI case "PM-UI-09"

  @M03-UI-10
  Scenario: PM-UI-10 Verify the price shows errors when empty or not a number
    When I execute UI case "PM-UI-10"

  @M03-UI-11
  Scenario: PM-UI-11 Verify the quantity is accepted at 0 and shows errors when empty, negative or a decimal
    When I execute UI case "PM-UI-11"

  @M03-UI-12
  Scenario: PM-UI-12 Verify the Plant Category dropdown lists only sub-categories and a category is required
    When I execute UI case "PM-UI-12"

  @M03-UI-13
  Scenario: PM-UI-13 Verify the Admin can edit a plant, and the edit page shows "Plant not found" for an unknown ID
    When I execute UI case "PM-UI-13"

  @M03-UI-14
  Scenario: PM-UI-14 Verify the Admin can delete a plant after confirming, and nothing is deleted when the confirmation is cancelled
    When I execute UI case "PM-UI-14"

  @M03-UI-15
  Scenario: PM-UI-15 Verify a plant that has sales records cannot be deleted
    When I execute UI case "PM-UI-15"

  @M03-UI-16
  Scenario: PM-UI-16 Verify the Add Plant page shows the title, breadcrumb, the fields in order with mandatory markers and the Select a category option
    When I execute UI case "PM-UI-16"

  @M03-UI-17
  Scenario: PM-UI-17 Verify the Category field shows a message with a link to Categories when no sub-category exists
    When I execute UI case "PM-UI-17"

  @M03-UI-18
  Scenario: PM-UI-18 Verify the edit page shows "Plant not found" with a Back to Plants button for an unknown or non-numeric ID
    When I execute UI case "PM-UI-18"

  @M03-UI-19
  Scenario: PM-UI-19 Verify prices and quantities in the plant list are shown with thousands separators and prices with two decimals
    When I execute UI case "PM-UI-19"

  @M03-UI-20
  Scenario: PM-UI-20 Verify the plant list keeps the search, filter, sort and page in the address after refresh and Back, and Reset clears them
    When I execute UI case "PM-UI-20"
