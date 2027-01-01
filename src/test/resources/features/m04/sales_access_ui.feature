@m04 @ui
Feature: Access to the Sales pages

  @M04-UI-15 @UI_SALES_GUEST_01
  Scenario Outline: Verify Guest is redirected to the Admin login page when opening the Sales list or Sell Plant page directly (guest opens <page>)
    Given a guest who is not logged in
    When they open "<page>"
    Then the Admin login page is shown
    And no sales data is shown

    Examples:
      | page             |
      | /admin/sales     |
      | /admin/sales/new |

  @M04-UI-15 @UI_SALES_GUEST_01
  Scenario: Verify Guest is redirected to the Admin login page when opening the Sales list or Sell Plant page directly (client opens /admin/sales)
    Given a client who is logged in to the Client App only
    When they open "/admin/sales"
    Then the Admin login page is shown
    And no sales data is shown
