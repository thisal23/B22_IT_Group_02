@m01 @ui
  Feature: Client App entry and registration

    @UI-M01-03
    Scenario: Guest opening /client is redirected to the Plant Catalog
      When a Guest opens the Client page "/client"
      Then the Plant Catalog is displayed

    @UI-M01-03
    Scenario: Logged-in Client opening /client is redirected to the Plant Catalog
      Given the Client "user" is logged in with password "User@123"
      When the Client opens the page "/client"
      Then the Plant Catalog is displayed

    @UI-M01-04
    Scenario: Guest registers with valid details and is sent to the login page
      Given a Guest opens the registration page
      When the Guest registers a new account with valid details
      Then the Client login page is displayed
      And the login card shows the message "Registration successful. Please log in."
      And the header shows "Login"

    @UI-M01-05
    Scenario: Registration shows a required-field error below each field when submitted empty
      Given a Guest opens the registration page
      When the Guest submits the registration form with all fields empty
      Then these messages are shown below the fields:
        | field            | message                      |
        | Full Name        | Full name is required        |
        | Email            | Email is required            |
        | Username         | Username is required         |
        | Password         | Password is required         |
        | Confirm Password | Please confirm your password |
      And the Guest stays on the registration page

    @UI-M01-05
    Scenario: Registration page shows a link to the login page
      Given a Guest opens the registration page
      Then the link "Already have an account? Log in" is displayed

    @UI-M01-06
    Scenario Outline: Registration rejects an invalid Full Name or Username
      Given a Guest opens the registration page
      When the Guest registers with the "<field>" set to "<value>"
      Then the message "<message>" is shown below "<field>"
      And the Guest stays on the registration page

      Examples:
        | field     | value                                                | message                                                |
        | Full Name | A                                                    | Full name must be between 2 and 50 characters          |
        | Full Name | AbcdefghijAbcdefghijAbcdefghijAbcdefghijAbcdefghijk  | Full name must be between 2 and 50 characters          |
        | Full Name | {sp}{sp}{sp} | Full name is required |
        | Username  | abc                                                  | Username must be between 4 and 20 characters           |
        | Username  | abcdefghij12345678901                                | Username must be between 4 and 20 characters           |
        | Username  | user name                                            | Username can only contain letters, numbers and underscores |
        | Username  | user@name                                            | Username can only contain letters, numbers and underscores |
        | Username  | user-name                                            | Username can only contain letters, numbers and underscores |

    @UI-M01-06
    Scenario Outline: Registration accepts Full Name and Username values at the limits
        Given a Guest opens the registration page
        When the Guest registers with the "<field>" set to "<value>"
        Then the registration is accepted

        Examples:
          | field     | value                                               |
          | Full Name | Ab                                                  |
          | Full Name | AbcdefghijAbcdefghijAbcdefghijAbcdefghijAbcdefghij  |

    @UI-M01-06
    Scenario Outline: Registration accepts a Username of the minimum and maximum length
      Given a Guest opens the registration page
      When the Guest registers with a unique "Username" of <length> characters
      Then the registration is accepted

      Examples:
        | length |
        | 4      |
        | 20     |

    @UI-M01-07
    Scenario Outline: Registration rejects an invalid Password
      Given a Guest opens the registration page
      When the Guest registers with the "Password" set to "<value>"
      Then the message "<message>" is shown below "Password"

      Examples:
        | value                  | message                                                                     |
        | Abcd123                | Password must be between 8 and 20 characters                                |
        | Abcdefghij12345678901  | Password must be between 8 and 20 characters                                |
        | abcd1234               | Password must contain at least one uppercase letter, one lowercase letter and one number |
        | ABCD1234               | Password must contain at least one uppercase letter, one lowercase letter and one number |
        | Abcdefgh               | Password must contain at least one uppercase letter, one lowercase letter and one number |

    @UI-M01-07
    Scenario Outline: Registration accepts a Password of 8 and 20 characters
      Given a Guest opens the registration page
      When the Guest registers with the "Password" set to "<value>"
      Then the registration is accepted

      Examples:
        | value                |
        | Abcd1234             |
        | Abcdefghij1234567890 |


    @UI-M01-08
    Scenario Outline: Password fields mask their input
      Given a Guest opens the registration page
      Then the "<field>" field masks its input

      Examples:
        | field            |
        | Password         |
        | Confirm Password |

    @UI-M01-08
    Scenario Outline: A different Confirm Password is reported and spaces are not trimmed
      Given a Guest opens the registration page
      When the Guest registers with Password "<password>" and Confirm Password "<confirm>"
      Then the message "Passwords do not match" is shown below "Confirm Password"
      And the Guest stays on the registration page

      Examples:
        | password     | confirm   |
        | Abcd1234     | Abcd12345 |
        | Abcd1234     | abcd1234  |
        | Abcd123{sp}  | Abcd123   |
        | {sp}Abcd1234 | Abcd1234  |

    @UI-M01-08
    Scenario: A password with a trailing space is saved exactly as typed
      Given a Guest opens the registration page
      When the Guest registers with Password "Abcd1234{sp}" and Confirm Password "Abcd1234{sp}"
      Then the registration is accepted
      When the Guest logs in with the new username and password "Abcd1234"
      Then the login is rejected with "Invalid username or password."
      When the Guest logs in with the new username and password "Abcd1234{sp}"
      Then the Guest is logged in


    @UI-M01-09
    Scenario Outline: Registration rejects an Email with an invalid format
      Given a Guest opens the registration page
      When the Guest registers with the "Email" set to "<value>"
      Then the message "Please enter a valid email address" is shown below "Email"

      Examples:
        | value                |
        | plainaddress         |
        | user@domain          |
        | user@domain.c        |
        | @domain.com          |
        | user@@domain.com     |
        | user name@domain.com |

    @UI-M01-09
    Scenario: Registration rejects an Email longer than 100 characters
      Given a Guest opens the registration page
      When the Guest registers with an Email of 101 characters
      Then the message "Email must not exceed 100 characters" is shown below "Email"

    @UI-M01-09 @known @issue-15
    Scenario: Registration accepts an Email of exactly 100 characters
      Given a Guest opens the registration page
      When the Guest registers with an Email of 100 characters
      Then the registration is accepted

    @UI-M01-10
    Scenario: Username must be unique regardless of letter case
      Given a Client account exists with a unique username and email
      And a Guest opens the registration page
      When the Guest registers with the same username in upper case
      Then the message "Username is already taken" is shown below "Username"

    @UI-M01-10
    Scenario: Email must be unique regardless of letter case
      Given a Client account exists with a unique username and email
      And a Guest opens the registration page
      When the Guest registers with the same email in upper case
      Then the message "Email is already registered" is shown below "Email"

    @UI-M01-10
    Scenario Outline: A username used by an Admin account cannot be registered
      Given a Guest opens the registration page
      When the Guest registers with the "Username" set to "<value>"
      Then the message "Username is already taken" is shown below "Username"

      Examples:
        | value |
        | admin |
        | ADMIN |
        | Admin |

    @UI-M01-11
    Scenario: Spaces around Full Name, Email and Username are trimmed and the account is saved without them
      Given a Guest opens the registration page
      When the Guest registers with spaces around the Full Name, Email and Username
      Then the registration is accepted
      When the Guest logs in with the new username and password "Abcd1234"
      Then the Guest is logged in

    @UI-M01-11
    Scenario Outline: Trimming happens before the length rules are checked
      Given a Guest opens the registration page
      When the Guest registers with the "<field>" set to "<value>"
      Then the message "<message>" is shown below "<field>"

      Examples:
        | field     | value             | message                                       |
        | Full Name | {sp}{sp}A{sp}{sp} | Full name must be between 2 and 50 characters |
        | Username  | {sp}abc{sp}       | Username must be between 4 and 20 characters  |

    @UI-M01-11
    Scenario: A 20-character Username with spaces around it is accepted
      Given a Guest opens the registration page
      When the Guest registers with a unique Username of 20 characters surrounded by spaces
      Then the registration is accepted