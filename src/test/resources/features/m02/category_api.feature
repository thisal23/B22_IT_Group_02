@m02 @api
Feature: Category Management API

  @M02-API-01 @CM_M02_API_01
  Scenario: Verify that an authenticated Admin can retrieve the paginated category list
    Given a main category cat exists
    And the admin is authenticated
    When the category list is requested
    Then the response status is 200
    And the response success flag is true
    And the response message is "Categories retrieved successfully"
    And at most 10 categories are returned in ascending ID order with page information

  @M02-API-02 @CM_M02_API_02
  Scenario: Verify that an unauthenticated user cannot retrieve categories
    Given no token is used
    When the category list is requested
    Then the response status is 401
    And the response success flag is false
    And the response message is "Authentication required"

  @M02-API-03 @CM_M02_API_03
  Scenario: Verify that a Client cannot retrieve categories from the Admin API
    Given a client is authenticated
    When the category list is requested
    Then the response status is 403
    And the response success flag is false
    And the response message is "You do not have permission to access this resource"

  @M02-API-04 @CM_M02_API_04
  Scenario: Verify that an Admin can create a main category with a null parentId
    Given the admin is authenticated
    When a main category with a new name is created
    Then the response status is 201
    And the response success flag is true
    And the response message is "Category created successfully"
    And the created category has the sent name and no parent

  @M02-API-05 @CM_M02_API_05
  Scenario: Verify that an Admin can create a sub-category under a main category
    Given a main category indoor exists
    And the admin is authenticated
    When a sub-category with a new name is created under indoor
    Then the response status is 201
    And the response success flag is true
    And the response message is "Category created successfully"
    And the created category has the sent name and parent indoor

  @M02-API-06 @CM_M02_API_06
  Scenario Outline: Verify that names of exactly 3 and 10 characters are accepted
    Given the admin is authenticated
    When a category with a new <length> character name is created
    Then the response status is 201
    And the response success flag is true
    And the response message is "Category created successfully"
    
    Examples:
      | length |
      | 3      |
      | 10     |

  @M02-API-07 @CM_M02_API_07
  Scenario Outline: Verify that the API rejects empty, blank, too short and too long names
    Given the admin is authenticated
    When a category named "<name>" is created
    Then the response status is 400
    And the response success flag is false
    And the response message is "Validation failed"
    And the name error is "<error>"
    
    Examples:
      | name        | error                                           |
      | [empty]     | Category name is required                         |
      | [spaces]    | Category name is required                         |
      | AB          | Category name must be between 3 and 10 characters |
      | ABCDEFGHIJK | Category name must be between 3 and 10 characters |

  @M02-API-08 @CM_M02_API_08
  Scenario: Verify that the API trims leading and trailing spaces
    Given the admin is authenticated
    When a category with a new name surrounded by spaces is created
    Then the response status is 201
    And the response success flag is true
    And the saved name has no surrounding spaces

  @M02-API-09 @CM_M02_API_09
  Scenario: Verify that a duplicate name under the same parent is rejected regardless of case
    Given a main category parent exists
    And a sub-category flowers exists under parent
    And the admin is authenticated
    When the name of flowers is created again in different letter case under parent
    Then the response status is 409
    And the response success flag is false
    And the name error is "Category name already exists"

  @M02-API-10 @CM_M02_API_10
  Scenario Outline: Verify that an Admin can search categories by partial name
    Given a main category flowers exists
    And the admin is authenticated
    When the list is searched for part of the name of flowers in <case> case
    Then the response status is 200
    And the results include flowers and every name contains its search text
    
    Examples:
      | case  |
      | lower |
      | upper |

  @M02-API-11 @CM_M02_API_11
  Scenario: Verify that the parentId filter returns only that category's sub-categories
    Given a main category outdoor exists
    And a sub-category rose exists under outdoor
    And the admin is authenticated
    When the list is filtered by parent outdoor
    Then the response status is 200
    And only sub-categories of outdoor are returned

  @M02-API-12 @CM_M02_API_12
  Scenario: Verify that an invalid parentId cannot be used to create a sub-category
    Given a main category main exists
    And a sub-category sub exists under main
    And the admin is authenticated
    When a category is created with parent id 999999
    Then the response status is 400
    And the response reports "Parent category not found"
    When a sub-category with a new name is created under sub
    Then the response status is 400
    And the response reports "Parent category must be a main category"

  @M02-API-13 @CM_M02_API_13
  Scenario Outline: Verify that the category list can be sorted by each field in both directions
    Given a main category main exists
    And a sub-category sub exists under main
    And the admin is authenticated
    When the list is sorted by <field> <direction>
    Then the response status is 200
    And the categories are ordered by <field> <direction>
    
    Examples:
      | field  | direction |
      | id     | asc       |
      | id     | desc      |
      | name   | asc       |
      | name   | desc      |
      | parent | asc       |
      | parent | desc      |

  @M02-API-14 @CM_M02_API_14
  Scenario: Verify that an Admin can update a category and hierarchy rules are enforced
    Given a main category garden exists
    And a main category outdoor exists
    And a main category indoor exists
    And a sub-category flowers exists under outdoor
    And 1 plant exists in flowers
    And the admin is authenticated
    When garden is renamed to a new name
    Then the response status is 200
    And the response success flag is true
    And the response message is "Category updated successfully"
    When indoor is moved under indoor
    Then the response status is 400
    And the response success flag is false
    And the response reports "A category cannot be its own parent"
    When garden is moved under flowers
    Then the response status is 400
    And the response success flag is false
    And the response reports "Parent category must be a main category"
    When outdoor is moved under indoor
    Then the response status is 400
    And the response success flag is false
    And the response reports "A category with sub-categories cannot be moved under another category"
    When flowers is changed into a main category
    Then the response status is 400
    And the response success flag is false
    And the response reports "A category with plants must stay a sub-category"
    And flowers still has parent outdoor
    And outdoor still has parent none

  @M02-API-15 @CM_M02_API_15
  Scenario: Verify that only unused categories can be deleted
    Given a main category unused exists
    And a main category parent exists
    And a sub-category child exists under parent
    And a sub-category planted exists under parent
    And a main category one exists
    And a sub-category only exists under one
    And 2 plants exist in planted
    And the admin is authenticated
    When unused is deleted through the API
    Then the response status is 200
    And the response success flag is true
    And the response message is "Category deleted successfully"
    When one is deleted through the API
    Then the response status is 409
    And the response success flag is false
    And the response message is "Category cannot be deleted because it has 1 sub-category."
    When planted is deleted through the API
    Then the response status is 409
    And the response success flag is false
    And the response message is "Category cannot be deleted because it has 2 plants."
