@m01 @api
Feature: Client registration API validation

  @API-M01-06
  Scenario Outline: Registration is rejected when <field> breaks a rule
    When a Guest registers through the API with valid details except "<field>" is set to "<value>"
    Then the API responds with status 400
    And the response is a failure with the message "Validation failed"
    And the errors contain only the field "<field>"
    And the error for "<field>" is "<message>"
    And no account is created for that username

    Examples:
      | field    | value                 | message                                                    |
      | fullName | A                     | Full name must be between 2 and 50 characters              |
      | fullName | {A*51}                | Full name must be between 2 and 50 characters              |
      | username | abc                   | Username must be between 4 and 20 characters               |
      | username | user_name_12345678901 | Username must be between 4 and 20 characters               |
      | username | john-doe!             | Username can only contain letters, numbers and underscores |
      | username | john doe              | Username can only contain letters, numbers and underscores |

  @API-M01-07
  Scenario Outline: Registration is rejected when the password rules or the confirmation fail
    When a Guest registers through the API with password "<password>" and confirmPassword "<confirm>"
    Then the API responds with status 400
    And the response is a failure with the message "Validation failed"
    And the errors contain only the field "<field>"
    And the error for "<field>" is "<message>"
    And no account is created for that username

    Examples:
      | password              | confirm               | field           | message                                                                                  |
      | Abcd123               | Abcd123               | password        | Password must be between 8 and 20 characters                                             |
      | Abcdefghij12345678901 | Abcdefghij12345678901 | password        | Password must be between 8 and 20 characters                                             |
      | abcdefg1              | abcdefg1              | password        | Password must contain at least one uppercase letter, one lowercase letter and one number |
      | ABCDEFG1              | ABCDEFG1              | password        | Password must contain at least one uppercase letter, one lowercase letter and one number |
      | Abcdefgh              | Abcdefgh              | password        | Password must contain at least one uppercase letter, one lowercase letter and one number |
      | abc                   | abc                   | password        | Password must be between 8 and 20 characters                                             |
      | Abcd1234              | Abcd1235              | confirmPassword | Passwords do not match                                                                   |
      | Abcd1234              | {omit}                | confirmPassword | Please confirm your password                                                             |

  @API-M01-08
  Scenario Outline: Registration is rejected when the email is invalid or too long
    When a Guest registers through the API with valid details except "email" is set to "<email>"
    Then the API responds with status 400
    And the response is a failure with the message "Validation failed"
    And the errors contain only the field "email"
    And the error for "email" is "<message>"
    And no account is created for that username

    Examples:
      | email             | message                                |
      | thisal.test.com   | Please enter a valid email address     |
      | thisal@           | Please enter a valid email address     |
      | thisal@test.c     | Please enter a valid email address     |
      | {a*92}@test.com   | Email must not exceed 100 characters   |

  @API-M01-08 @known @issue-15
  Scenario: An email of exactly 100 characters is accepted
    When a Guest registers through the API with an email of 100 characters that has 91 characters before the @
    Then the API responds with status 201

  @API-M01-09
  Scenario: The username is unique regardless of letter case
    Given a Client account exists in the API
    When a Guest registers through the API with the existing username in upper case and a new email
    Then the API responds with status 409
    And the error for "username" is "Username is already taken"

  @API-M01-09
  Scenario: The email is unique regardless of letter case
    Given a Client account exists in the API
    When a Guest registers through the API with the existing email in upper case and a new username
    Then the API responds with status 409
    And the error for "email" is "Email is already registered"

  @API-M01-09
  Scenario: An Admin username is reserved
    When a Guest registers through the API with the reserved username "ADMIN" and a new email
    Then the API responds with status 409
    And the error for "username" is "Username is already taken"

  @API-M01-09
  Scenario: Validation errors take priority over uniqueness
    Given a Client account exists in the API
    When a Guest registers through the API with the existing username and the email "bad-email"
    Then the API responds with status 400
    And the errors contain only the field "email"
    And the error for "email" is "Please enter a valid email address"

  @API-M01-10
  Scenario: A malformed JSON body is rejected
    When a Guest sends a registration request with malformed JSON
    Then the API responds with status 400
    And the response is a failure

  @API-M01-10
  Scenario: A body that is not sent as JSON is rejected
    When a Guest sends valid registration JSON as text with Content-Type "text/plain"
    Then the API responds with status 415
    And the response message is "Content-Type must be application/json"
    And no account is created for that username