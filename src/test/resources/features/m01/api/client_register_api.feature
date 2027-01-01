@m01 @api
Feature: Client registration API

  @API-M01-01 @known @BUG-M01-001
  Scenario: A Guest can register when all five fields are valid
    When a Guest registers through the API with valid details
    Then the API responds with status 201
    And the response is successful and has a message
    When the new account logs in and reads its own details
    Then the account role is "Client" and the status is "Active"

  @API-M01-02 @known @BUG-M01-001
  Scenario: The extra role field is ignored
    When a Guest registers through the API with valid details plus the field "role" set to "Admin"
    Then the API responds with status 201
    When the new account logs in and reads its own details
    Then the account role is "Client" and the status is "Active"

  @API-M01-03
  Scenario: Spaces around fullName, email and username are trimmed
    When a Guest registers through the API with spaces around the fullName, email and username
    Then the API responds with status 201
    And the response data has the trimmed fullName, email and username
    When a Guest registers again with the same username and a new email
    Then the API responds with status 409
    And the error for "username" is "Username is already taken"

  @API-M01-04
  Scenario Outline: A Guest can register with field lengths at the <set> limits
    When a Guest registers through the API with the "<set>" limit values
    Then the API responds with status 201
    When the new account logs in and reads its own details
    Then the account role is "Client" and the status is "Active"

    @known @BUG-M01-001
    Examples: minimum
      | set     |
      | minimum |

    @known @issue-15
    Examples: maximum
      | set     |
      | maximum |

  @API-M01-05
  Scenario Outline: Registration is rejected when all five fields are <variant>
    When a Guest registers through the API with all five fields <variant>
    Then the API responds with status 400
    And the response is a failure with the message "Validation failed"
    And the errors are:
      | field           | message                      |
      | fullName        | Full name is required        |
      | email           | Email is required            |
      | username        | Username is required         |
      | password        | Password is required         |
      | confirmPassword | Please confirm your password |

    Examples:
      | variant |
      | empty   |
      | omitted |