@m02 @ui
Feature: Category Management Admin UI

  @M02-UI-01 @CM_M02_UI_01
  Scenario: Verify that the category list shows 10 records per page and pages work
    Given at least 12 categories exist
    And the admin is logged in to the Admin App
    When the category list page is opened
    Then page 1 shows 10 categories in ID order with the correct columns and summary
    And page 2 shows the next records with the correct summary

  @M02-UI-02 @CM_M02_UI_02
  Scenario: Verify that search matches partial names regardless of case
    Given a main category flower exists
    And the admin is logged in to the Admin App
    When the category list page is opened
    Then searching part of the name of flower in lower case with the button finds it
    And searching it in upper case with Enter finds it

  @M02-UI-03 @CM_M02_UI_03
  Scenario: Verify that the parent filter shows only that parent's sub-categories
    Given a main category indoor exists
    And a sub-category fern exists under indoor
    And a main category outdoor exists
    And a sub-category rose exists under outdoor
    And the admin is logged in to the Admin App
    When the category list page is opened
    Then the parent filter offers All and main categories only
    When the parent filter is set to indoor
    Then only fern is listed under indoor
    When the parent filter is set to outdoor
    Then only rose is listed under outdoor
    And choosing All shows every category again

  @M02-UI-04 @CM_M02_UI_04
  Scenario: Verify that categories can be sorted by ID, Name and Parent
    Given a main category indoor exists
    And a sub-category fern exists under indoor
    And the admin is logged in to the Admin App
    When the category list page is opened
    Then the default order is ID ascending
    And clicking the ID heading sorts descending and then ascending
    And clicking the Name heading sorts ascending and then descending
    And clicking the Parent heading sorts ascending and then descending
    And the Actions heading cannot be used for sorting

  @M02-UI-05 @CM_M02_UI_05
  Scenario: Verify the empty-state message when no category records are listed
    Given the admin is logged in to the Admin App
    When the category list page is opened
    And a search that matches nothing is run
    Then the message "No category found" is shown

  @M02-UI-06 @CM_M02_UI_06
  Scenario: Verify the Add Category page fields and controls
    Given a main category indoor exists
    And a sub-category fern exists under indoor
    And the admin is logged in to the Admin App
    When the Add Category page is opened
    Then the Add Category page has the required fields and controls

  @M02-UI-07 @CM_M02_UI_07
  Scenario: Verify that an Admin can create a main category
    Given the admin is logged in to the Admin App
    When the Add Category page is opened
    And a new category name is entered
    And the category is saved
    Then the category is created successfully
    And the saved category has parent none

  @M02-UI-08 @CM_M02_UI_08
  Scenario: Verify that an Admin can create a sub-category
    Given a main category indoor exists
    And the admin is logged in to the Admin App
    When the Add Category page is opened
    And a new category name is entered
    And indoor is chosen as the parent
    And the category is saved
    Then the category is created successfully
    And the saved category has parent indoor

  @M02-UI-09 @CM_M02_UI_09
  Scenario: Verify the validation message for an empty category name
    Given the admin is logged in to the Admin App
    When the Add Category page is opened
    And the category is saved
    Then the message "Category name is required" is shown

  @M02-UI-10 @CM_M02_UI_10
  Scenario Outline: Verify that names outside 3 to 10 characters are rejected
    Given the admin is logged in to the Admin App
    When the Add Category page is opened
    And a new name of <length> characters is entered
    And the category is saved
    Then the message "Category name must be between 3 and 10 characters" is shown
    
    Examples:
      | length |
      | 2      |
      | 11     |

  @M02-UI-10 @CM_M02_UI_10
  Scenario Outline: Verify that names of 3 and 10 characters are accepted
    Given the admin is logged in to the Admin App
    When the Add Category page is opened
    And a new name of <length> characters is entered
    And the category is saved
    Then the category is created successfully
    
    Examples:
      | length |
      | 3      |
      | 10     |

  @M02-UI-11 @CM_M02_UI_11
  Scenario: Verify that leading and trailing spaces are trimmed
    Given the admin is logged in to the Admin App
    When the Add Category page is opened
    And a new name with spaces around it is entered
    And the category is saved
    Then the category is created successfully
    And the saved category has parent none

  @M02-UI-12 @CM_M02_UI_12
  Scenario: Verify that a duplicate name under the same parent is rejected
    Given a main category indoor exists
    And a sub-category flower exists under indoor
    And the admin is logged in to the Admin App
    When the Add Category page is opened
    And the name of flower is entered in upper case
    And indoor is chosen as the parent
    And the category is saved
    Then the message "Category name already exists" is shown

  @M02-UI-13 @CM_M02_UI_13
  Scenario: Verify that the same name is allowed under different parents
    Given a main category indoor exists
    And a sub-category tulip exists under indoor
    And a main category outdoor exists
    And the admin is logged in to the Admin App
    When the Add Category page is opened
    And the name of tulip is entered
    And outdoor is chosen as the parent
    And the category is saved
    Then the category is created successfully
    And the saved category has parent outdoor

  @M02-UI-14 @CM_M02_UI_14
  Scenario: Verify that an Admin can edit a category and invalid parent changes are blocked
    Given a main category indoor exists
    And a sub-category bamboo exists under indoor
    And a main category trees exists
    And a sub-category palm exists under trees
    And a sub-category potted exists under indoor
    And 1 plant exists in potted
    And the admin is logged in to the Admin App
    When the Edit page of bamboo is opened
    Then bamboo is not offered as its own parent
    And renaming it under indoor updates it successfully
    When the Edit page of trees is opened
    And indoor is chosen as the parent
    And the category is saved
    Then the message "A category with sub-categories cannot be moved under another category" is shown
    When the Edit page of potted is opened
    And the empty parent option is chosen
    And the category is saved
    Then the message "A category with plants must stay a sub-category" is shown
    And Cancel returns from the Edit page to the list

  @M02-UI-15 @CM_M02_UI_15
  Scenario: Verify that only unused categories can be deleted after confirmation
    Given a main category temp exists
    And a main category trees exists
    And a sub-category palm exists under trees
    And a sub-category potted exists under trees
    And a main category single exists
    And a sub-category child exists under single
    And 2 plants exist in potted
    And the admin is logged in to the Admin App
    When Delete is clicked for temp
    Then the dialog asks to confirm deleting temp
    When the dialog is answered with Cancel
    Then temp is still listed
    When Delete is clicked for temp
    And the dialog is answered with Delete
    Then the message "Category deleted successfully" is shown
    And temp no longer exists
    When Delete is clicked for single
    And the dialog is answered with Delete
    Then the message "Category cannot be deleted because it has 1 sub-category." is shown
    When Delete is clicked for potted
    And the dialog is answered with Delete
    Then the message "Category cannot be deleted because it has 2 plants." is shown

  @M02-UI-16 @CM_M02_UI_16 @known @BUG-M02-001 @issue-10
  Scenario: Verify that Reset clears the search box, filter and sort
    Given a main category indoor exists
    And a sub-category child exists under indoor
    And the admin is logged in to the Admin App
    When the list is searched and filtered by indoor and then refreshed
    And the Name heading is clicked twice
    Then Reset clears the search box, filter and sort and shows page 1

  @M02-UI-16 @CM_M02_UI_16 
  Scenario: Verify that sort and page are kept after Back and refresh
    Given at least 25 categories exist
    And the admin is logged in to the Admin App
    When the category list page is opened
    And the list is sorted by name descending and moved to page 2
    Then coming back from the Dashboard keeps the sort and page

  @M02-UI-17 @CM_M02_UI_17
  Scenario: Verify that invalid values in the address fall back to the defaults
    Given at least 12 categories exist
    And the admin is logged in to the Admin App
    When the category list page is opened
    Then page 999 in the address shows the last page
    And page abc in the address falls back to page 1
    And an invalid sort value in the address falls back to ID ascending

  @M02-UI-18 @CM_M02_UI_18
  Scenario: Verify that the previous page is shown after deleting the only record on the last page
    Given at least 10 categories exist
    And the last page holds only one newly created category
    And the admin is logged in to the Admin App
    Then deleting it from the last page shows the previous page

  @M02-UI-19 @CM_M02_UI_19
  Scenario: Verify Category not found for an unknown or non-numeric ID
    Given the admin is logged in to the Admin App
    Then the Edit address with ID 99999 shows Category not found and a way back
    And the Edit address with ID abc shows Category not found and a way back
