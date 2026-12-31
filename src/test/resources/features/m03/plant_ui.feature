# Plant names and categories get a short prefix for this scenario.
# The scenario deletes only the rows it created.
@m03 @ui
Feature: Plant management pages

  @PM-UI-01
  Scenario: Verify the Admin sees the plant list with 10 plants per page, default Name ascending order, price at two decimals and Edit, Delete and Add Plant actions
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And 12 plants exist, including "Boston Fern" priced at "12.5" with quantity 20
    When the admin opens the plant list
    Then the plant table has the columns Name, Category, Price, Quantity and Actions
    And the plant list shows 10 rows
    And the visible plant names are in ascending order
    And the summary shows page 1
    And the page has an Add Plant button
    When the admin opens page "2"
    Then the summary shows page 2
    And the row for "Boston Fern" shows price "12.50" and quantity "20"
    And the category cell for "Boston Fern" shows "Ferns" and "Indoor"
    And the row for "Boston Fern" has Edit and Delete

  @PM-UI-02
  Scenario: Verify the Admin can search plants by partial name in any letter case and sees a message when none match
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Boston Fern" in "Ferns" with price "12.5" and quantity 20
    And a plant "Areca Palm" in "Palms" with price "20" and quantity 5
    When the admin opens the plant list
    And the admin searches for "FERN" and presses Search
    Then the plant list shows "Boston Fern"
    When the admin searches for "palm" and presses Enter
    Then the plant list shows "Areca Palm"
    When the admin searches for "zzz" and presses Search
    Then the list page shows "No plants found"
    When the admin resets the plant list
    Then the search box is empty
    And the summary starts at the first plant

  @PM-UI-03
  Scenario: Verify the Admin can filter plants by a sub-category and by a main category that includes its sub-categories
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Boston Fern" in "Ferns" with price "12.5" and quantity 20
    And a plant "Areca Palm" in "Palms" with price "20" and quantity 5
    And a plant "Cactus" in "Desert" with price "8" and quantity 3
    When the admin opens the plant list
    Then the category filter includes All, then All Indoor, Ferns, Palms, All Outdoor and Desert
    When the admin filters the plant list by "Ferns"
    Then the plant list shows only "Boston Fern"
    When the admin filters the plant list by "All Indoor"
    Then the plant list shows "Boston Fern"
    And the plant list shows "Areca Palm"
    When the admin filters the plant list by "All Outdoor"
    Then the plant list shows only "Cactus"

  @PM-UI-04
  Scenario: Verify the Admin can sort plants by Name, Price and Quantity in both directions
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And 5 plants with different names, prices and quantities exist
    When the admin opens the plant list
    Then the visible plant names are in ascending order
    When the admin sorts by the "Name" column
    Then the visible plant names are in ascending order
    And the Name column shows an ascending arrow
    When the admin sorts by the "Name" column
    Then the visible plant names are in descending order
    And the Name column shows a descending arrow
    When the admin sorts by the "Price" column
    Then the visible prices are in ascending order
    And the Price column shows an ascending arrow
    When the admin sorts by the "Price" column
    Then the visible prices are in descending order
    When the admin sorts by the "Quantity" column
    Then the visible quantities are in ascending order
    When the admin sorts by the "Quantity" column
    Then the visible quantities are in descending order
    When the admin clicks the "Category" column
    And the admin clicks the "Actions" column
    Then the Quantity column shows a descending arrow
    When the admin resets the plant list
    Then the visible plant names are in ascending order
    And the summary starts at the first plant

  @PM-UI-05
  Scenario: Verify the Low badge is shown when the quantity is below 5 and not shown at 5 or more
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Zero Qty" in "Ferns" with price "5" and quantity 0
    And a plant "Four Qty" in "Ferns" with price "5" and quantity 4
    And a plant "Five Qty" in "Ferns" with price "5" and quantity 5
    And a plant "Six Qty" in "Ferns" with price "5" and quantity 6
    When the admin opens the plant list
    Then the row for "Zero Qty" shows a Low badge
    And the row for "Four Qty" shows a Low badge
    And the row for "Five Qty" does not show a Low badge
    And the row for "Six Qty" does not show a Low badge

  @PM-UI-06
  Scenario: Verify the Admin can add a plant when all fields are valid
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin opens the plant list
    And the admin opens the add plant page
    And the admin saves a new plant named "Boston Fern" in "Ferns" with price "12.5" and quantity "20"
    Then the page shows "Plant created successfully"
    And the address contains "/admin/plants"
    And the row for "Boston Fern" shows price "12.50" and quantity "20"

  @PM-UI-07
  Scenario: Verify the plant name shows errors when empty, 2 or 26 characters, and is accepted at 3 and 25 characters
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin opens the plant list
    And the admin opens the add plant page
    And the admin saves a new plant with an empty name in "Ferns" with price "5" and quantity "1"
    Then the page shows "Plant name is required"
    When the admin saves a new plant with a name of 2 characters in "Ferns" with price "5" and quantity "1"
    Then the page shows "Plant name must be between 3 and 25 characters"
    When the admin saves a new plant with a name of 26 characters in "Ferns" with price "5" and quantity "1"
    Then the page shows "Plant name must be between 3 and 25 characters"
    When the admin saves a new plant with a name of 3 characters in "Ferns" with price "5" and quantity "1"
    Then the page shows "Plant created successfully"
    When the admin opens the add plant page
    And the admin saves a new plant with a name of 25 characters in "Ferns" with price "5" and quantity "1"
    Then the page shows "Plant created successfully"

  @PM-UI-08
  Scenario: Verify the plant cannot be saved when the name already exists in a different letter case
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Boston Fern" in "Ferns" with price "10" and quantity 5
    When the admin opens the plant list
    And the admin opens the add plant page
    And the admin saves a new plant named "Boston Fern" in a different letter case in "Ferns" with price "10" and quantity "5"
    Then the page shows "Plant name already exists"
    And the plant "Boston Fern" was not added again

  @PM-UI-09 @known @BUG-001
  Scenario: Verify the price is accepted at boundary values and trailing zeros and rejected above the maximum or with more than 2 decimals
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin opens the plant list
    And the admin opens the add plant page
    And the admin saves a new plant named "Zero Price" in "Ferns" with price "0" and quantity "1"
    Then the page shows "Price must be greater than 0"
    When the admin saves a new plant named "Over Price" in "Ferns" with price "10000.01" and quantity "1"
    Then the page shows "Price cannot exceed 10000.00"
    When the admin saves a new plant named "Long Price" in "Ferns" with price "10.555" and quantity "1"
    Then the page shows "Price can have at most 2 decimal places"
    When the admin saves a new plant named "Cent Price" in "Ferns" with price "0.01" and quantity "1"
    Then the page shows "Plant created successfully"
    And the row for "Cent Price" shows price "0.01" and quantity "1"
    When the admin opens the add plant page
    And the admin saves a new plant named "Max Price" in "Ferns" with price "10000" and quantity "1"
    Then the page shows "Plant created successfully"
    And the row for "Max Price" shows price "10,000.00" and quantity "1"
    When the admin opens the add plant page
    And the admin saves a new plant named "Trailing Price" in "Ferns" with price "10.500" and quantity "1"
    Then the page shows "Plant created successfully"
    And the row for "Trailing Price" shows price "10.50" and quantity "1"

  @PM-UI-10
  Scenario: Verify the price shows errors when empty or not a number
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin opens the plant list
    And the admin opens the add plant page
    And the admin saves a new plant named "Empty Price" in "Ferns" with price "" and quantity "1"
    Then the page shows "Price is required"
    When the admin saves a new plant named "Word Price" in "Ferns" with price "abc" and quantity "1"
    Then the page shows "Price must be a number"

  @PM-UI-11
  Scenario: Verify the quantity is accepted at 0 and shows errors when empty, negative or a decimal
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin opens the plant list
    And the admin opens the add plant page
    And the admin saves a new plant named "Empty Qty" in "Ferns" with price "5" and quantity ""
    Then the page shows "Quantity is required"
    When the admin saves a new plant named "Minus Qty" in "Ferns" with price "5" and quantity "-1"
    Then the page shows "Quantity cannot be negative"
    When the admin saves a new plant named "Decimal Qty" in "Ferns" with price "5" and quantity "2.5"
    Then the page shows "Quantity must be a whole number"
    When the admin saves a new plant named "Zero Qty" in "Ferns" with price "5" and quantity "0"
    Then the page shows "Plant created successfully"
    And the row for "Zero Qty" shows a Low badge

  @PM-UI-12
  Scenario: Verify the Plant Category dropdown lists only sub-categories and a category is required
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin opens the plant list
    And the admin opens the add plant page
    Then the category dropdown starts with "Select a category"
    And the category dropdown lists Ferns, Palms and Desert under Indoor and Outdoor
    When the admin saves a new plant named "No Category" in "" with price "5" and quantity "1"
    Then the page shows "Category is required"

  @PM-UI-13
  Scenario: Verify the Admin can edit a plant, and the edit page shows "Plant not found" for an unknown ID
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Boston Fern" in "Ferns" with price "12.5" and quantity 20
    When the admin opens the plant list
    And the admin opens the edit page for "Boston Fern"
    Then the price field shows two decimals for "12.50"
    When the admin changes the price to "15.25" and the quantity to "8"
    And the admin saves the plant form
    Then the page shows "Plant updated successfully"
    And the row for "Boston Fern" shows price "15.25" and quantity "8"
    When the admin opens the edit address "99999"
    Then the page shows "Plant not found"
    When the admin opens the edit page for "Boston Fern"
    And the admin cancels the plant form
    Then the address contains "/admin/plants"
    And the row for "Boston Fern" shows price "15.25" and quantity "8"

  @PM-UI-14
  Scenario: Verify the Admin can delete a plant after confirming, and nothing is deleted when the confirmation is cancelled
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Temp Plant" in "Ferns" with price "5" and quantity 1
    When the admin opens the plant list
    And the admin starts deleting "Temp Plant"
    Then the delete dialog asks to delete "Temp Plant" and offers Cancel and Delete
    When the admin cancels the delete dialog
    Then the plant list shows "Temp Plant"
    When the admin starts deleting "Temp Plant"
    And the admin confirms the delete dialog
    Then the list page shows "Plant deleted successfully"
    And the list page shows "No plants found"

  @PM-UI-15
  Scenario: Verify a plant that has sales records cannot be deleted
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Sold Plant" in "Ferns" with price "5" and quantity 4
    And the plant "Sold Plant" has a sale
    When the admin opens the plant list
    And the admin starts deleting "Sold Plant"
    Then the delete dialog asks to delete "Sold Plant" and offers Cancel and Delete
    When the admin confirms the delete dialog
    Then the list page shows "Plant cannot be deleted because it has sales records."
    And the plant list shows "Sold Plant"

  @PM-UI-16
  Scenario: Verify the Add Plant page shows the title, breadcrumb, the fields in order with mandatory markers and the Select a category option
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin opens the plant list
    And the admin opens the add plant page
    Then the add plant heading is "Add Plant"
    And the fields are Plant Name, Category, Price and Quantity and each is mandatory
    And Price and Quantity are plain text fields
    And the category dropdown starts with "Select a category"
    And the category dropdown lists Ferns, Palms and Desert under Indoor and Outdoor
    When the admin clicks the Plants breadcrumb
    Then the address contains "/admin/plants"
    When the admin opens the add plant page
    And the admin cancels the plant form
    Then the address contains "/admin/plants"

  @PM-UI-17
  Scenario: Verify the Category field shows a message with a link to Categories when no sub-category exists
    Given an admin token
    And only the main categories Indoor and Outdoor exist for this scenario
    When the admin opens the plant list
    And the admin opens the add plant page
    Then the page shows "No sub-categories yet. Create one in Categories first."
    When the admin clicks the Categories link
    Then the address contains "/admin/categories"

  @PM-UI-18
  Scenario: Verify the edit page shows "Plant not found" with a Back to Plants button for an unknown or non-numeric ID
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    When the admin opens the plant list
    And the admin opens the edit address "99999"
    Then the page shows "Plant not found"
    And the edit form is not shown
    When the admin clicks Back to Plants
    Then the address contains "/admin/plants"
    When the admin opens the edit address "abc"
    Then the page shows "Plant not found"
    And the edit form is not shown

  @PM-UI-19
  Scenario: Verify prices and quantities in the plant list are shown with thousands separators and prices with two decimals
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And a plant "Big Fern" in "Ferns" with price "1250.5" and quantity 1234
    And a plant "Max Price Fern" in "Ferns" with price "10000" and quantity 6
    When the admin opens the plant list
    Then the row for "Big Fern" shows price "1,250.50" and quantity "1,234"
    And the row for "Max Price Fern" shows price "10,000.00" and quantity "6"
    When the admin opens the edit page for "Big Fern"
    Then the price field shows two decimals for "1250.50"

  @PM-UI-20
  Scenario: Verify the plant list keeps the search, filter, sort and page in the address after refresh and Back, and Reset clears them
    Given an admin token
    And the plant categories Indoor, Ferns, Palms, Outdoor and Desert exist
    And 25 plants exist, including "Boston Fern" priced at "12.5" with quantity 20
    When the admin opens the plant list
    And the admin sorts by the "Price" column
    And the admin sorts by the "Price" column
    And the admin opens page "2"
    Then the address keeps the price sort and page 2
    And the Price column shows a descending arrow
    When the admin refreshes the page
    Then the address keeps the price sort and page 2
    And the summary shows page 2
    When the admin goes back
    And the admin goes forward
    Then the address keeps the price sort and page 2
    When the admin filters the plant list by "Ferns"
    And the admin searches for "FERN" and presses Search
    And the admin resets the plant list
    Then the search box is empty
    And the category filter is All
    And the visible plant names are in ascending order
    And the summary shows page 1
