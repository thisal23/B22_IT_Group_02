Feature: Admin UI test cases

  @m05 @ui @m05-ui-01 @known @bug-004 @issue-25
  Scenario: M05-UI-01 Dashboard layout and summary cards show expected values
    When I execute UI case "M05-UI-01"

  @m05 @ui @m05-ui-02
  Scenario: M05-UI-02 Dashboard values match the list pages
    When I execute UI case "M05-UI-02"

  @m05 @ui @m05-ui-03
  Scenario: M05-UI-03 Plant list filters by category
    When I execute UI case "M05-UI-03"

  @m05 @ui @m05-ui-04
  Scenario: M05-UI-04 Sales total and revenue display two decimals and separators
    When I execute UI case "M05-UI-04"

  @m05 @ui @m05-ui-05 @bug-001
  Scenario: M05-UI-05 Dashboard list links open the matching page
    When I execute UI case "M05-UI-05"

  @m05 @ui @m05-ui-06
  Scenario: M05-UI-06 Dashboard shows loading and error states
    When I execute UI case "M05-UI-06"

  @m05 @ui @m05-ui-07
  Scenario: M05-UI-07 Users page columns badges ordering paging and actions are correct
    When I execute UI case "M05-UI-07"

  @m05 @ui @m05-ui-08
  Scenario: M05-UI-08 User search waits for submit and searches username or email
    When I execute UI case "M05-UI-08"

  @m05 @ui @m05-ui-09
  Scenario: M05-UI-09 Status filter works together with search
    When I execute UI case "M05-UI-09"

  @m05 @ui @m05-ui-10
  Scenario: M05-UI-10 Username and registered date sorting work both ways
    When I execute UI case "M05-UI-10"

  @m05 @ui @m05-ui-11 @bug-003
  Scenario: M05-UI-11 Reload after logout in another tab shows the expired-session message
    When I execute UI case "M05-UI-11"

  @m05 @ui @m05-ui-12 @bug-002
  Scenario: M05-UI-12 Cancel in the deactivate dialog makes no change
    When I execute UI case "M05-UI-12"

  @m05 @ui @m05-ui-13
  Scenario: M05-UI-13 Activating an inactive user updates the user list and dashboard
    When I execute UI case "M05-UI-13"

  @m05 @ui @m05-ui-14
  Scenario: M05-UI-14 Stale user actions are rejected with an error
    When I execute UI case "M05-UI-14"

  @m05 @ui @m05-ui-15
  Scenario: M05-UI-15 Deactivated Client session is stopped and purchases remain after reactivation
    When I execute UI case "M05-UI-15"
