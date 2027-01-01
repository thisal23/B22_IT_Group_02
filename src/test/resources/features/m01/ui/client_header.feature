@m01 @ui
  Feature: Client App Header

    @UI-M01-01
    Scenario Outline: Guest sees Login and Register links in the header
      Given a Guest opens the Client page "<page>"
      Then the header shows "Login"
      And the header shows "Register"
      And the header does not show "My Purchases"
      And the header does not show "Logout"

      Examples:
        | page    |
        | /client/plants |
        | /client/register |

    @UI-M01-02
    Scenario Outline: Logged-in Client sees username, My Purchases and Logout in the header
      Given the Client "user" is logged in with password "User@123"
      When the Client opens the page "<page>"
      Then the header shows the username "user"
      And the header shows "My Purchases"
      And the header shows "Logout"
      And the header does not show "Login"
      And the header does not show "Register"

      Examples:
      | page    |
      | /client/plants  |
      | /client/purchases |

